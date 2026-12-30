"""Build once per distribution, run the packaged jars on each Minecraft release."""
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / 'build' / 'matrix'
VERSIONS = [f'1.21.{n}' for n in range(1, 12)] + ['26.1', '26.1.1', '26.1.2', '26.2']
NO_PAPER = {'1.21.2', '26.1'}  # No server release in Paper's download index.
JAVA = str(Path(os.environ['JAVA_HOME']) / 'bin/java') if 'JAVA_HOME' in os.environ else 'java'


def curl(url, *args):
    return subprocess.check_output(['curl', '-fsSL', '--retry', '3', '-A',
                                    'NoCandleCollision/1.0 (com.buape.nocandlecollision)', *args, url])


def prepare(version):
    if version in NO_PAPER:
        return None
    folder = WORK / version
    folder.mkdir(parents=True, exist_ok=True)
    metadata = folder / 'paper.json'
    if not metadata.exists():
        data = curl(f'https://fill.papermc.io/v3/projects/paper/versions/{version}/builds/latest')
        json.loads(data)['downloads']['server:default']
        metadata.write_bytes(data)
    download = json.loads(metadata.read_text())['downloads']['server:default']
    jar = folder / 'paper.jar'
    if not jar.exists():
        curl(download['url'], '-o', str(jar.with_suffix('.part')))
        jar.with_suffix('.part').replace(jar)
    if hashlib.sha256(jar.read_bytes()).hexdigest() != download['checksums']['sha256']:
        jar.unlink()
        raise ValueError(f'{version}: Paper checksum mismatch')
    print('Verified', download['name'], flush=True)
    return folder


def extract(folder, version):
    # Reuse an already downloaded vanilla server if available; Paperclip checks its hash.
    cache = Path(os.environ.get('GRADLE_USER_HOME', Path.home() / '.gradle')) / 'caches/fabric-loom'
    vanilla = cache / version / 'minecraft-server.jar'
    dest = folder / 'cache' / f'mojang_{version}.jar'
    if vanilla.exists() and not dest.exists():
        dest.parent.mkdir(exist_ok=True)
        shutil.copyfile(vanilla, dest)
    subprocess.run([JAVA, '-Dpaperclip.patchonly=true', '-jar', 'paper.jar'], cwd=folder, check=True)


def gradle(version, *tasks):
    subprocess.run(['./gradlew', '--console=plain', f'-PmcVersion={version}', *tasks], cwd=ROOT, check=True)


def main():
    versions = sys.argv[1:] or VERSIONS
    if not set(versions).issubset(VERSIONS):
        sys.exit(f'Expected releases from {VERSIONS}')
    with ThreadPoolExecutor(max_workers=3) as pool:
        papers = {v: pool.submit(prepare, v) for v in versions}
        built = set()
        failures = []
        for v in versions:
            target = {'1.21.2': '1.21.1', '26.1.1': '26.1', '26.1.2': '26.1'}.get(v, v)
            try:
                if target not in built:
                    gradle(target, 'distribution')
                    built.add(target)
                folder = papers[v].result()
                tasks = ['fabricSmoke', 'fabricServerSmoke', f'-PsmokeVersion={v}', '--continue']
                if folder:
                    extract(folder, v)
                    tasks.extend(['paperSmoke', f'-PpaperDir={folder}'])
                gradle(target, *tasks)
                if folder:
                    print(f'{v}: PASS Fabric client, Fabric server and Paper', flush=True)
                else:
                    print(f'{v}: PASS Fabric client and server; Paper not published', flush=True)
            except Exception as error:
                print(f'{v}: FAIL {error}', flush=True)
                failures.append(v)
        if failures:
            sys.exit('Failed: ' + ', '.join(failures))


if __name__ == '__main__':
    main()
