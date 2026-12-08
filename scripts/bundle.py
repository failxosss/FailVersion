import json, os, urllib.request, zipfile, io, pathlib
out=pathlib.Path('src/main/resources/bundled'); out.mkdir(parents=True,exist_ok=True)
for name in ('ViaVersion','ViaBackwards','ViaRewind'):
    headers={'User-Agent':'FailVersion-build','Accept':'application/vnd.github+json'}
    if os.getenv('GH_TOKEN'): headers['Authorization']='Bearer '+os.environ['GH_TOKEN']
    req=urllib.request.Request(f'https://api.github.com/repos/ViaVersion/{name}/releases/latest',headers=headers)
    with urllib.request.urlopen(req,timeout=60) as r: release=json.load(r)
    for a in release['assets']:
        n=a['name'].lower()
        if not n.startswith(name.lower()) or not n.endswith('.jar') or any(x in n for x in ('sources','javadoc','fabric','sponge','bungee')): continue
        with urllib.request.urlopen(a['browser_download_url'],timeout=120) as r: data=r.read()
        with zipfile.ZipFile(io.BytesIO(data)) as z:
            if not {'plugin.yml','velocity-plugin.json'}.issubset(z.namelist()): continue
            if z.testzip(): raise ValueError('Corrupt JAR')
        (out/(name+'.jar')).write_bytes(data)
        (out/(name+'.version')).write_text(release['tag_name'])
        print(name,release['tag_name']); break
    else: raise RuntimeError('No universal release for '+name)
# Bundle a known modeset-capable release, not an arbitrary development build.
repo='kernitus/BukkitOldCombatMechanics'
req=urllib.request.Request(f'https://api.github.com/repos/{repo}/releases/tags/v2.6.0',headers=headers)
with urllib.request.urlopen(req,timeout=60) as r: release=json.load(r)
for a in release['assets']:
    n=a['name'].lower()
    if not n.endswith('.jar') or any(x in n for x in ('sources','javadoc','dev','plain')): continue
    with urllib.request.urlopen(a['browser_download_url'],timeout=120) as r: data=r.read()
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        if not {'plugin.yml','config.yml'}.issubset(z.namelist()): continue
        if b'modesets:' not in z.read('config.yml'): continue
        if z.testzip(): raise ValueError('Corrupt OCM jar')
    (out/'OldCombatMechanics.jar').write_bytes(data)
    break
else: raise RuntimeError('No suitable OCM release asset')
