"""Local-only Paper startup and Minecraft status regression test (CI)."""
import hashlib,json,pathlib,shutil,socket,subprocess,time,urllib.request,struct,tempfile,re,os
ROOT=pathlib.Path(__file__).resolve().parents[1]
UA='FailVersion CI (https://github.com/'+os.getenv('GITHUB_REPOSITORY','ViaVersion/ViaVersion')+')'
def get(url):
    with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':UA}),timeout=120) as r: return r.read()
def vi(n):
    b=bytearray()
    while n>127: b.append((n&127)|128); n >>=7
    b.append(n); return bytes(b)
def readvi(f):
    n=0
    for i in range(5):
        b=f.read(1)
        if not b: raise EOFError('Closed connection')
        n|=(b[0]&127)<<(7*i)
        if not b[0]&128:return n
    raise ValueError('Invalid VarInt')
def packet(s,b): s.sendall(vi(len(b))+b)
def ping(port,protocol):
    with socket.create_connection(('127.0.0.1',port),timeout=10) as s:
        f=s.makefile('rb'); host=b'localhost'
        packet(s,b'\0'+vi(protocol)+vi(len(host))+host+struct.pack('>H',port)+b'\1'); packet(s,b'\0')
        readvi(f); assert readvi(f)==0
        n=readvi(f); response=json.loads(f.read(n)); assert 'version' in response and 'players' in response,response
        payload=struct.pack('>q',123456); packet(s,b'\1'+payload); assert readvi(f)==9 and readvi(f)==1 and f.read(8)==payload
        print('Status and pong OK, protocol',protocol,response['version'])
def modrinth(project,version):
    versions=json.loads(get('https://api.modrinth.com/v2/project/'+project+'/version'))
    candidates=[v for v in versions if v['version_number'].lstrip('v')==version and ('paper' in v['loaders'] or 'spigot' in v['loaders'] or 'bukkit' in v['loaders'])]
    if not candidates: raise RuntimeError('No matching Bukkit release: '+project+' '+version)
    files=candidates[0]['files']; asset=next((x for x in files if x['primary']),files[0]); data=get(asset['url']); assert hashlib.sha512(data).hexdigest()==asset['hashes']['sha512']; return data
with tempfile.TemporaryDirectory(prefix='fv-smoke-') as tmp:
    p=pathlib.Path(tmp); (p/'plugins').mkdir(); shutil.copy(ROOT/'target/FailVersion.jar',p/'plugins/FailVersion.jar')
    builds=json.loads(get('https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds'))
    build=next(b for b in builds if b['channel']=='STABLE'); asset=build['downloads']['server:default']; data=get(asset['url']); assert hashlib.sha256(data).hexdigest()==asset['checksums']['sha256']; (p/'paper.jar').write_bytes(data)
    if os.getenv('TEST_GRIM')=='1': (p/'plugins/GrimAC.jar').write_bytes(modrinth('grimac','2.3.73'))
    if os.getenv('TEST_OCM')=='1': (p/'plugins/OldCombatMechanics.jar').write_bytes(modrinth('oldcombatmechanics','2.6.0'))
    with socket.socket() as sock: sock.bind(('127.0.0.1',0)); port=sock.getsockname()[1]
    (p/'eula.txt').write_text('eula=true\n'); (p/'server.properties').write_text(f'server-ip=127.0.0.1\nserver-port={port}\nonline-mode=true\nview-distance=3\nsimulation-distance=3\nlevel-type=minecraft:flat\n')
    logfile=ROOT/'target'/('smoke-grim.log' if os.getenv('TEST_GRIM')=='1' else 'smoke-basic.log')
    with logfile.open('w') as log:
        proc=subprocess.Popen(['java','-Xms512M','-Xmx2G','-jar','paper.jar','nogui'],cwd=p,stdin=subprocess.PIPE,stdout=log,stderr=subprocess.STDOUT,text=True)
        try:
            deadline=time.monotonic()+240
            while time.monotonic()<deadline:
                output=logfile.read_text(errors='replace')
                if proc.poll() is not None: raise RuntimeError('Paper exited early')
                if re.search(r'Done \([^\n]+\)!',output):break
                time.sleep(2)
            else: raise TimeoutError('Paper did not start')
            for protocol in (774,47,767):ping(port,protocol)
            time.sleep(2); output=logfile.read_text(errors='replace')
            assert 'Embedded ViaVersion, ViaBackwards and ViaRewind initialized.' in output
            for error in ('ViaVersion incompatibility','zip file closed','Error occurred while enabling FailVersion','Disabling FailVersion','Disabling GrimAC','Disabling OldCombatMechanics','Failed to start PacketManager'): assert error not in output,error
            if os.getenv('TEST_GRIM')=='1': assert 'Enabling GrimAC' in output
            if os.getenv('TEST_OCM')=='1': assert 'Enabling OldCombatMechanics' in output
            assert sorted(x.name for x in (p/'plugins').glob('*.jar'))==sorted(['FailVersion.jar']+(['GrimAC.jar'] if os.getenv('TEST_GRIM')=='1' else [])+(['OldCombatMechanics.jar'] if os.getenv('TEST_OCM')=='1' else []))
        finally:
            if proc.poll() is None:
                try: proc.stdin.write('stop\n');proc.stdin.flush();proc.wait(timeout=45)
                except (OSError,subprocess.TimeoutExpired):proc.kill();proc.wait()
            print(logfile.read_text(errors='replace')[-16000:])
