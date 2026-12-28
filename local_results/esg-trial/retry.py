from pathlib import Path
import subprocess, hashlib, csv, re, json
root=Path(__file__).resolve().parent
src=root.parent/'deepseek-v4-flash-1214/PA19/sample1/route_b/diagrams'
build=root.parents[2]/'.esg-trial-build'
cp=str(build/'target/classes')+';'+str(build/'lib/*')
with (root/'inputs.csv').open(encoding='utf-8-sig') as f:
    inputs=list(csv.DictReader(f))
assert len(inputs)==5
from concurrent.futures import ThreadPoolExecutor
def run_one(i):
    item=inputs[i-1]
    p=src/item['File']
    assert hashlib.sha256(p.read_bytes()).hexdigest().upper()==item['Hash']
    out=root/p.stem[:2]/'retry-t2'
    out.mkdir(exist_ok=False)
    cmd=['java','-Xmx512m','-cp',cp,'com.github.esg4aspl.seqdiag2esg.SequenceDiagram2ESG',str(p),'-o','esg.json','-t2','-x30','-pPSEUDO','--test-sequence-output=sequences.txt']
    with (out/'run.log').open('wb', buffering=0) as log:
        log.write((subprocess.list2cmdline(cmd)+'\n').encode())
        proc=subprocess.run(cmd,cwd=out,stdout=log,stderr=subprocess.STDOUT,timeout=50)
        log.write(('\nexit='+str(proc.returncode)+'\n').encode())
    return p.name,proc.returncode
with ThreadPoolExecutor(2) as pool:
    print(list(pool.map(run_one,[1,4])))

