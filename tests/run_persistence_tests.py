#!/usr/bin/env python3
"""Compile in /tmp and run each Java invocation in a fresh JVM and isolated cwd."""
from pathlib import Path
import os
import subprocess
import tempfile

project = Path(__file__).resolve().parents[1]
with tempfile.TemporaryDirectory(prefix="ems-persistence-") as temporary:
    root = Path(temporary)
    classes = root / "classes"
    classes.mkdir()
    sources = sorted((project / "src").rglob("*.java"))
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", str(classes),
                    *map(str, sources), str(project / "tests/PersistenceTest.java")], check=True)
    print(f"PASSED: compile {len(sources)} existing sources plus test driver", flush=True)

    def sandbox(name):
        folder = root / name
        folder.mkdir()
        (folder / ".persistence-test-sandbox").touch()
        return folder

    def run(folder, mode):
        subprocess.run(["java", "-cp", str(classes), "PersistenceTest", mode], cwd=folder, check=True)

    flow = sandbox("lifecycle")
    for mode in ("first", "seed", "verify", "update", "updated", "delete", "deleted", "empty", "emptied"):
        run(flow, mode)
    run(sandbox("invalid-values"), "invalid")
    run(sandbox("corrupt-files"), "corrupt")

    blocked = sandbox("data-is-file")
    (blocked / "data").write_text("do not replace")
    run(blocked, "read-error")
    assert (blocked / "data").read_text() == "do not replace"

    directories = sandbox("csv-is-directory")
    for name in ("employees", "departments"):
        (directories / "data" / (name + ".csv")).mkdir(parents=True)
    run(directories, "read-error")

    legacy = sandbox("legacy-only")
    (legacy / "data").mkdir()
    for name in ("employees", "departments"):
        (legacy / "data" / (name + ".dat")).write_bytes(b"legacy sentinel")
    run(legacy, "read-error")

    links = sandbox("broken-links")
    (links / "data").mkdir()
    for name in ("employees", "departments"):
        (links / "data" / (name + ".csv")).symlink_to("missing-" + name)
    run(links, "read-error")
    linked_folder = sandbox("linked-folder")
    (linked_folder / "data").symlink_to("missing-directory")
    run(linked_folder, "read-error")

    permissions = sandbox("permissions")
    run(permissions, "seed")
    if os.name == "posix" and os.geteuid() != 0:
        files = [permissions / "data/employees.csv", permissions / "data/departments.csv"]
        for file in files:
            file.chmod(0)
        try:
            run(permissions, "read-error")
        finally:
            for file in files:
                file.chmod(0o600)
        (permissions / "data").chmod(0o500)
        try:
            run(permissions, "write-error")
        finally:
            (permissions / "data").chmod(0o700)
        run(permissions, "verify")
    else:
        print("UNTESTED: POSIX permission failures require a non-root POSIX user", flush=True)

    leftovers = list(root.rglob("*.tmp"))
    assert not leftovers, f"Temporary files were not cleaned up: {leftovers}"
    print("PASSED: temporary-file cleanup; all tests isolated from project data", flush=True)
