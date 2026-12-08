"""Build-time only. Merge official release classes/resources; never install nested plugins."""
import io,json,os,pathlib,re,sys,urllib.request,zipfile
ROOT=pathlib.Path(__file__).resolve().parents[1]
LIB=ROOT/'build-libs'; LIB.mkdir(exist_ok=True)
NAMES=('ViaVersion','ViaBackwards','ViaRewind')
headers={'User-Agent':'FailVersion-build','Accept':'application/vnd.github+json'}
if os.getenv('GH_TOKEN'): headers['Authorization']='Bearer '+os.environ['GH_TOKEN']
def fetch(name):
    with urllib.request.urlopen(urllib.request.Request(f'https://api.github.com/repos/ViaVersion/{name}/releases/latest',headers=headers),timeout=60) as r: release=json.load(r)
    for a in release['assets']:
        n=a['name'].lower()
        if not n.startswith(name.lower()) or not n.endswith('.jar') or any(x in n for x in ('sources','javadoc','fabric','sponge','bungee')): continue
        with urllib.request.urlopen(a['browser_download_url'],timeout=120) as r: data=r.read()
        with zipfile.ZipFile(io.BytesIO(data)) as z:
            if 'plugin.yml' not in z.namelist(): continue
            if z.testzip(): raise ValueError('Corrupt JAR')
            if name=='ViaVersion': (LIB/'upstream-plugin.yml').write_bytes(z.read('plugin.yml'))
        (LIB/(name+'.jar')).write_bytes(data)
        return {'name':name,'tag':release['tag_name'],'source':f'https://github.com/ViaVersion/{name}/tree/{release["tag_name"]}'}
    raise RuntimeError('No Bukkit release for '+name)
def merge(inputs, output, final=False):
    entries={}; services={}
    for name,path in inputs:
        with zipfile.ZipFile(path) as z:
            for i in z.infolist():
                k=i.filename
                if i.is_dir(): continue
                if k in ('plugin.yml','paper-plugin.yml','velocity-plugin.json','bungee.yml','fabric.mod.json','META-INF/MANIFEST.MF') and not (final and name=='FailVersion' and k=='plugin.yml'): continue
                if re.fullmatch(r'META-INF/[^/]+\.(SF|RSA|DSA|EC)',k,re.I) or k.endswith('module-info.class'): continue
                b=z.read(i)
                if k.startswith('META-INF/services/'):
                    services.setdefault(k,set()).update(line.strip() for line in b.decode().splitlines() if line.strip() and not line.startswith('#'));continue
                if re.search(r'(^|/)(license|licence|notice|copying)([._-]|$)',k,re.I): k='META-INF/failversion-licenses/'+name+'/'+k
                if k in entries and entries[k]!=b:
                    if k.endswith('.class'): raise RuntimeError('Conflicting class: '+k)
                    # Non-runtime metadata may overlap between upstream distributions.
                    if k.startswith('META-INF/'): continue
                    raise RuntimeError('Conflicting resource: '+k)
                entries[k]=b
    for k,v in services.items(): entries[k]=('\n'.join(sorted(v))+'\n').encode()
    with zipfile.ZipFile(output,'w',zipfile.ZIP_DEFLATED) as z:
        for k,b in entries.items(): z.writestr(k,b)
    with zipfile.ZipFile(output) as z: assert z.testzip() is None
if __name__=='__main__':
    if len(sys.argv)>1 and sys.argv[1]=='finish':
        # Bukkit aliases expose this descriptor to PacketEvents. Report the actual embedded Via version.
        upstream=(LIB/'upstream-plugin.yml').read_text()
        match=re.search(r'^version:\s*([^\r\n]+)', upstream, re.M)
        if not match: raise RuntimeError('Missing upstream plugin version')
        version=match.group(1).split('#',1)[0].strip().strip(chr(34)+chr(39))
        if not re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+(?:[A-Za-z0-9.+_-]*)',version): raise RuntimeError('Unexpected upstream version: '+version)
        jar=ROOT/'target/FailVersion.jar'
        patched=ROOT/'target/FailVersion-metadata.jar'
        with zipfile.ZipFile(jar) as src, zipfile.ZipFile(patched,'w',zipfile.ZIP_DEFLATED) as dst:
            for entry in src.infolist():
                data=src.read(entry)
                if entry.filename=='plugin.yml':
                    data=re.sub(r'^version:.*$',lambda _: 'version: '+chr(39)+version+chr(39),data.decode(),flags=re.M).encode()
                dst.writestr(entry,data)
        patched.replace(jar)
        print('Bukkit compatibility version:',version,'FailVersion release: 0.8.2')
        merge([('FailVersion',ROOT/'target/FailVersion.jar'),('ViaLibraries',LIB/'via-merged.jar')],ROOT/'target/FailVersion-single.jar',True)
        with zipfile.ZipFile(ROOT/'target/FailVersion-single.jar') as z:
            assert all(x in z.namelist() for x in ('plugin.yml','cz/failversion/PaperPlugin.class','com/viaversion/viaversion/ViaVersionPlugin.class','com/viaversion/viabackwards/api/ViaBackwardsPlatform.class','com/viaversion/viarewind/api/ViaRewindPlatform.class'))
            assert not any(x.endswith('.jar') for x in z.namelist())
        (ROOT/'target/FailVersion-single.jar').replace(ROOT/'target/FailVersion.jar')
    else:
        versions=[fetch(n) for n in NAMES]
        merge([(n,LIB/(n+'.jar')) for n in NAMES],LIB/'via-merged.jar')
        (ROOT/'src/main/resources/upstream-versions.json').write_text(json.dumps(versions,indent=2))
        print(versions)
