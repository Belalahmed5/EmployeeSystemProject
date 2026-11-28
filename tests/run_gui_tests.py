#!/usr/bin/env python3
"""Swing integration tests on DISPLAY. Temporary data only; no project CSV writes."""
from pathlib import Path
import subprocess, tempfile, hashlib, os
project=Path(__file__).resolve().parents[1]
evidence=project/'docs/gui-test-results'
evidence.mkdir(exist_ok=True)
original={p:hashlib.sha256(p.read_bytes()).hexdigest() for p in (project/'data').glob('*') if p.is_file()}
logs=[]
failed_runs=0
with tempfile.TemporaryDirectory(prefix='ems-gui-') as temp:
    root=Path(temp);classes=root/'classes';classes.mkdir()
    subprocess.run(['javac','-encoding','UTF-8','-d',str(classes),*map(str,(project/'src').rglob('*.java')),str(project/'tests/GuiAcceptanceTest.java')],check=True)
    def sandbox(name):
        path=root/name;path.mkdir();(path/'.gui-test-sandbox').touch();return path
    def run(path,mode):
        global failed_runs
        result=subprocess.run(['java','-cp',str(classes),'GuiAcceptanceTest',mode,str(evidence)],cwd=path,text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=90)
        if result.returncode != 0: failed_runs += 1
        if mode == 'exit':
            assert result.returncode == 0 and 'EXIT_BUTTON_INVOKED' in result.stdout
            result.stdout += 'PASSED: login Exit button terminates process normally\n'
        output=f'\n=== {path.name}: {mode} (exit {result.returncode}) ===\n'+result.stdout
        print(output,flush=True);logs.append(output)
    flow=sandbox('lifecycle')
    run(flow,'core');run(flow,'restart');run(flow,'empty')
    for mode in ['write-error','rename-error','corrupt-during-save','extra','layout','main-entry','exit']:
        path=sandbox(mode)
        run(path,mode)
        if mode == 'extra': run(path,'part-restart')
    for name in ['employees','departments']:
        path=sandbox('corrupt-'+name);(path/'data').mkdir();(path/'data'/f'{name}.csv').write_text('bad header\n')
        run(path,'startup-error')
    path=sandbox('unreadable');(path/'data').mkdir();file=path/'data/employees.csv';file.write_text('id,fullName,age,department,position,type,basicSalary,bonus,hourlyRate,hoursWorked\n');file.chmod(0)
    try:run(path,'startup-error')
    finally:file.chmod(0o600)
assert all(hashlib.sha256(p.read_bytes()).hexdigest()==value for p,value in original.items()),'Real data changed!'
logs.append('\nPASSED: project data file hashes unchanged\n')
(evidence/'results.txt').write_text(''.join(logs))
print('Report:',evidence/'results.txt')

raise SystemExit(1 if failed_runs else 0)
