"""Runs every picture-generation script of Grafmon, so all generated image-assets can be regenerated with a single
command instead of calling each "Generate*.py"-script individually.

Every other script matching "Generate*.py" in this same folder (for example "GenerateLauncherIcon.py") is expected to
be runnable standalone and to (re-)write its own output-assets when executed. Adding a new picture-generation script
into this folder the same way is enough for it to be picked up here automatically, no registration in this script
needed.
"""

import subprocess
import sys
from pathlib import Path

_this_file = Path(__file__).resolve()
_this_folder = _this_file.parent


def _find_picture_generation_scripts() -> list[Path]:
    return sorted(script for script in _this_folder.glob("Generate*.py") if script.resolve() != _this_file)


def generate_all_pictures() -> None:
    scripts = _find_picture_generation_scripts()
    if not scripts:
        print("No picture-generation scripts found.")
        return
    for script in scripts:
        print(f"Running {script}...")
        subprocess.run([sys.executable, script.name], cwd=script.parent, check=True)


if __name__ == "__main__":
    generate_all_pictures()
