from pathlib import Path
import subprocess, hashlib, csv, re, json
root=Path(__file__).resolve().parent
src=root.parent/'deepseek-v4-flash-1214/PA19/sample1/route_b/diagrams'
build=root.parents[2]/'.esg-trial-build'
cp=str(build/'target/classes')+';'+str(build/'lib/*')
with (root/'inputs.csv').open(encoding='utf-8-sig') as f:
    inputs=list(csv.DictReader(f))
assert len(inputs)==5
rows=[]
for item in inputs:
    p=src/item['File']
    assert hashlib.sha256(p.read_bytes()).hexdigest().upper()==item['Hash']
    out=root/p.stem[:2]
    out.mkdir(exist_ok=False)
    cmd=['java','-Xmx512m','-cp',cp,'com.github.esg4aspl.seqdiag2esg.SequenceDiagram2ESG',str(p),'-f','frame.json','-o','esg.json','-t2','-t3','-t4','-x10','-pPSEUDO','--test-sequence-output=sequences.txt']
    with (out/'run.log').open('wb') as log:
        log.write((subprocess.list2cmdline(cmd)+'\n').encode())
        proc=subprocess.run(cmd,cwd=out,stdout=log,stderr=subprocess.STDOUT,timeout=50)
        log.write(('\nexit='+str(proc.returncode)+'\n').encode())
    counts={}
    if (out/'sequences.txt').is_file():
        s=(out/'sequences.txt').read_text(encoding='utf-8')
        counts={a:int(b) for a,b in re.findall(r'TupleLength:(\d+) SequenceCount:(\d+)',s)}
        assert sum(counts.values())==len(re.findall('^Sequence#',s,re.M))
    row=[p.name,proc.returncode]+[bool(json.loads((out/name).read_bytes())) if (out/name).is_file() else False for name in ['frame.json','esg.json']]+[counts.get(str(n),'') for n in [2,3,4]]
    print(row)
    rows.append(row)
with (root/'counts.csv').open('w',encoding='utf-8-sig',newline='') as f:
    csv.writer(f).writerows([['file','exit','frame','esg','t2','t3','t4']]+rows)

