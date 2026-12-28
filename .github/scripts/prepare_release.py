"""Validate the two built JARs and prepare a release for one Minecraft version."""
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys
from zipfile import ZipFile

from release_targets import resolve


def prepare(mc):
    java, loaders = resolve(mc)
    base = Path("build") if mc == "1.21.1" else Path("out") / mc
    stage = Path("build/release") / mc
    stage.mkdir(parents=True, exist_ok=True)
    notes = stage / "CHANGELOG.md"
    version = subprocess.check_output(
        [sys.executable, ".github/scripts/release_notes.py", "--output", notes], text=True
    ).strip()
    files = [notes]
    for loader in loaders:
        suffix = "-1.20.1" if mc == "1.20.1" else ""
        jar = base / "libs" / f"Data Attributes-{version}-{loader}{suffix}.jar"
        metadata = {"fabric": "fabric.mod.json", "forge": "META-INF/mods.toml",
                    "neoforge": "META-INF/neoforge.mods.toml"}[loader]
        with ZipFile(jar) as archive:
            info = archive.read(metadata).decode()
            if not all(token in info for token in ("data_attributes", mc, version, "fzzy_config")):
                raise ValueError(f"Incorrect metadata in {jar}")
            archive.getinfo("assets/data_attributes/icon.png")
            mixins = json.loads(archive.read("data_attributes.mixins.json"))
            for name in mixins["mixins"]:
                path = (mixins["package"] + "." + name).replace(".", "/") + ".class"
                if int.from_bytes(archive.read(path)[6:8], "big") != java + 44:
                    raise ValueError(f"Expected Java {java} for {path}")
            if loader == "forge" and b"MixinConfigs: data_attributes.mixins.json" not in archive.read("META-INF/MANIFEST.MF"):
                raise ValueError("Missing Forge mixin registration")
        files.append(Path(shutil.copyfile(jar, stage / f"DataAttributes-{version}-{loader}-{mc}.jar")))
    stale = set(stage.glob("*.jar")) - set(files)
    if stale:
        raise ValueError(f"Stale artifacts in {stage}: {stale}. Run Gradle clean before rebuilding.")
    checksums = [f"{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}" for p in files]
    (stage / "SHA256SUMS.txt").write_bytes(("\n".join(checksums) + "\n").encode())
    print(*checksums, sep="\n")


if __name__ == "__main__":
    prepare(sys.argv[1])
