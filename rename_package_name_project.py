#!/usr/bin/env python3
"""
================================================================================
           ANDROID MULTI-MODULE PROJECT PACKAGE NAME RENAMER
================================================================================

HOW TO USE (Please read carefully before executing):

1. Back Up Your Source Code:
   Ensure you have taken a full copy/backup of your original source code. Do
   not run this script directly on your only copy. If anything goes wrong, you
   can easily restore your project.

2. Script Location:
   This script MUST be placed in the "Project Root" directory. The root folder
   is the main/parent directory of your project where you can see folders like
   'app', 'core', 'feature', 'build-logic', and files like 'build.gradle.kts'
   or 'settings.gradle.kts'.

3. Set the Package Names:
   Update the DEFAULT_OLD_PKG and DEFAULT_NEW_PKG variables below:
   - DEFAULT_OLD_PKG: Your current project package name.
   - DEFAULT_NEW_PKG: The target package name you want to switch to.

4. Close Android Studio:
   Completely close your project and exit Android Studio to prevent indexing conflicts.

5. Open Terminal in Project Root:
   Open your system terminal/command prompt inside the project root folder.
   - On macOS: Right-click the project root folder (e.g., 'Github_source'),
     and select "New Terminal at Folder" from the menu.

6. Run the Command:
   Type the following command in the terminal and press Enter:

       python3 rename_package_name_project.py

7. Final Verification:
   Once the script finishes:
   - Close the terminal and open Android Studio.
   - Perform a "Clean Project" (Build > Clean Project).
   - Invalidate Caches and Restart (File > Invalidate Caches... > Invalidate and Restart).
   - IMPORTANT: Check your `.proto` files (Protobuf packages) and the package
     names inside your 'google-services.json' manually if you use them and META-INF.servicess in lint module.

================================================================================
"""

from __future__ import annotations

import argparse
import shutil
import subprocess
from pathlib import Path

# --- CONFIGURATION ---
# Set your package names here
DEFAULT_OLD_PKG = "com.tijani.architecture"
DEFAULT_NEW_PKG = "com.kyansoftco.instore.ordering"

# Directories to ignore
IGNORED_DIR_NAMES = {".git", ".gradle", ".idea", "build", "node_modules", ".kotlin", "out"}

# Target files for text replacement
TEXT_EXTENSIONS = {".kt", ".kts", ".java", ".xml", ".toml", ".properties", ".pro", ".cfg", ".md"}
TEXT_FILENAMES = {
    "build.gradle",
    "build.gradle.kts",
    "settings.gradle",
    "settings.gradle.kts",
    "gradle.properties",
}

# Source set directories to locate physical package structures
SOURCE_SET_NAMES = {"main", "test", "androidTest"}


def is_ignored(rel_path: Path) -> bool:
    """Checks if any part of the path is in the ignored list."""
    return any(part in IGNORED_DIR_NAMES for part in rel_path.parts)


def check_git_clean(root_dir: Path) -> None:
    """Warns if the repository has uncommitted changes."""
    try:
        result = subprocess.run(
            ["git", "status", "--porcelain"],
            cwd=root_dir,
            capture_output=True,
            text=True,
            check=True,
        )
    except (subprocess.CalledProcessError, FileNotFoundError):
        return  # Not a git repo or git is not installed

    if result.stdout.strip():
        print("⚠️  Warning: Your working directory is not clean (uncommitted changes exist).")
        print("   It is highly recommended to commit or stash changes before proceeding.\n")


def replace_text_in_files(root_dir: Path, old_pkg: str, new_pkg: str, dry_run: bool) -> int:
    print("🔄 Replacing package name references in text files...")
    changed = 0
    for path in root_dir.rglob("*"):
        if path.is_dir():
            continue
        rel = path.relative_to(root_dir)
        if is_ignored(rel):
            continue
        if path.suffix not in TEXT_EXTENSIONS and path.name not in TEXT_FILENAMES:
            continue

        try:
            content = path.read_text(encoding="utf-8", errors="ignore")
        except Exception as e:
            print(f"⚠️  Skipped file: {rel} ({e})")
            continue

        if old_pkg not in content:
            continue

        changed += 1
        if dry_run:
            print(f"   [Dry-Run] Will modify: {rel}")
        else:
            path.write_text(content.replace(old_pkg, new_pkg), encoding="utf-8")

    print(f"   ✅ {changed} files {'to be modified' if dry_run else 'successfully modified'}.\n")
    return changed


def find_source_roots(root_dir: Path) -> list[Path]:
    """Finds all java/kotlin folders under src/main|test|androidTest in all modules."""
    roots = []
    for path in root_dir.rglob("*"):
        if not path.is_dir():
            continue
        if is_ignored(path.relative_to(root_dir)):
            continue
        if (
            path.name in ("java", "kotlin")
            and path.parent.name in SOURCE_SET_NAMES
            and path.parent.parent.name == "src"
        ):
            roots.append(path)
    return roots


def cleanup_empty_parents(start_dir: Path, stop_at: Path) -> None:
    """Removes empty parent directories left behind after directory renaming."""
    current = start_dir
    while current != stop_at and current.exists() and not any(current.iterdir()):
        parent = current.parent
        current.rmdir()
        current = parent


def rename_directories(root_dir: Path, old_pkg: str, new_pkg: str, dry_run: bool) -> None:
    print("📂 Renaming physical package directories...")
    old_parts = old_pkg.split(".")
    new_parts = new_pkg.split(".")

    for src_root in find_source_roots(root_dir):
        old_pkg_dir = src_root.joinpath(*old_parts)
        if not old_pkg_dir.exists():
            continue

        new_pkg_dir = src_root.joinpath(*new_parts)
        print(f"   🔹 Move: {old_pkg_dir.relative_to(root_dir)}  →  {new_pkg_dir.relative_to(root_dir)}")

        if dry_run:
            continue

        new_pkg_dir.parent.mkdir(parents=True, exist_ok=True)

        if new_pkg_dir.exists():
            # Merge contents if target directory already exists
            for item in old_pkg_dir.iterdir():
                dest = new_pkg_dir / item.name
                if item.is_dir():
                    shutil.copytree(item, dest, dirs_exist_ok=True)
                else:
                    shutil.copy2(item, dest)
            shutil.rmtree(old_pkg_dir)
        else:
            shutil.move(str(old_pkg_dir), str(new_pkg_dir))

        cleanup_empty_parents(old_pkg_dir.parent, src_root)

    print("   ✅ Directory structure updated successfully.\n")


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Android multi-module package name renamer.")
    parser.add_argument("old_pkg", nargs="?", default=DEFAULT_OLD_PKG, help="Current package name")
    parser.add_argument("new_pkg", nargs="?", default=DEFAULT_NEW_PKG, help="Target package name")
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="Display changes without applying them to disk",
    )
    return parser.parse_args()


def main() -> None:
    args = parse_args()
    root_dir = Path(".").resolve()

    mode = " (DRY-RUN MODE)" if args.dry_run else ""
    print("=" * 80)
    print(f"🚀 Starting Package Renaming from '{args.old_pkg}' to '{args.new_pkg}'{mode}")
    print(f"📍 Project Root: {root_dir}")
    print("=" * 80 + "\n")

    check_git_clean(root_dir)
    replace_text_in_files(root_dir, args.old_pkg, args.new_pkg, args.dry_run)
    rename_directories(root_dir, args.old_pkg, args.new_pkg, args.dry_run)

    print("=" * 80)
    print("🎉 PROCESS FINISHED SUCCESSFULLY!")
    print("=" * 80)
    print("Next steps:")
    print("   1) Open Android Studio and Sync Gradle.")
    print("   2) Perform a 'Clean Project' followed by 'Invalidate Caches and Restart'.")
    print("   3) Run git status to verify the file changes look clean.")
    print("   4) IMPORTANT: Manually update package namespaces in '.proto' files and ")
    print("      'google-services.json' (if applicable).")
    print("=" * 80)


if __name__ == "__main__":
    main()