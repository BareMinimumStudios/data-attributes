import json, os, pathlib, re, secrets, socket, struct, subprocess, sys, tempfile, time
root = pathlib.Path(__file__).resolve().parents[2]
test = pathlib.Path(__file__).resolve().parent
if len(sys.argv) != 4 or sys.argv[1] not in {"fabric", "neoforge"} or sys.argv[2] not in {"1.21.1", "26.3", "upgrade"} or sys.argv[3] != "--accept-eula":
    raise SystemExit("Usage: python tests/server/smoke.py fabric|neoforge 1.21.1|26.3|upgrade --accept-eula")
loader, mode = sys.argv[1:3]
target = "1.21.1" if mode == "upgrade" else mode
world = pathlib.Path(tempfile.mkdtemp(prefix=f"data-attributes-{target}-{loader}-"))
print(f"Test world and logs: {world}", flush=True)
packver = 121 if target == '26.3' else 48
attribute = 'minecraft:max_health' if target == '26.3' else 'minecraft:generic.max_health'
pack = world / 'world/datapacks/smoke'
jsonfile = pack / 'data/smoke/data_attributes/entity_types/base.json'
jsonfile.parent.mkdir(parents=True, exist_ok=True)
(pack / 'pack.mcmeta').write_text(json.dumps({'pack':{'description':'Data Attributes smoke test','min_format':packver,'max_format':packver,'pack_format':packver}}))
pack_attribute = attribute
def configure(base):
    jsonfile.write_text(json.dumps({'entries':{'minecraft:pig':{pack_attribute:{'value':base}}}}))
armor = attribute.replace("max_health", "armor")
functions = jsonfile.parent.parent / "functions" / "derived.json"
functions.parent.mkdir()
functions.write_text(json.dumps({"entries": {pack_attribute: {armor: {"value": 0.1}}}}))

def free_port():
    with socket.socket() as sock:
        sock.bind(('127.0.0.1',0))
        return sock.getsockname()[1]
port = free_port()
password = secrets.token_hex(16)
(world / 'eula.txt').write_text('eula=true\n')
(world / 'server.properties').write_text(f'server-ip=127.0.0.1\nserver-port={free_port()}\nenable-rcon=true\nrcon.port={port}\nrcon.password={password}\nuse-native-transport=false\nview-distance=3\nsimulation-distance=3\nlevel-type=minecraft:normal\nonline-mode=true\n')
def packet(s, id, kind, command):
    payload = struct.pack('<ii', id, kind) + command.encode() + b'\0\0'
    s.sendall(struct.pack('<i',len(payload)) + payload)
def receive(f):
    size = struct.unpack('<i',f.read(4))[0]
    data = f.read(size)
    return struct.unpack('<ii',data[:8]), data[8:-2].decode()
def run(phase, commands):
    log = world / f'phase-{phase}.log'
    env = os.environ | {"DA_TEST_WORLD": str(world)}
    jdk = env.get("JDK25" if target == "26.3" else "JDK21")
    if jdk:
        env["JAVA_HOME"] = jdk
    wrapper = ["cmd.exe", "/d", "/c", "gradlew.bat"] if os.name == "nt" else ["sh", "./gradlew"]
    with log.open('w') as output:
        proc = subprocess.Popen([*wrapper,f'-PminecraftTarget={target}','--init-script',str(test/'isolate.gradle'),'run'+loader.capitalize()+'Server','--console=plain'], cwd=root, env=env, stdout=output,stderr=subprocess.STDOUT)
        try:
            for _ in range(120):
                if proc.poll() is not None:
                    raise RuntimeError(log.read_text(errors='replace')[-6000:])
                try:
                    sock = socket.create_connection(('127.0.0.1',port),timeout=2)
                    break
                except OSError:
                    time.sleep(1)
            else:
                raise RuntimeError('Server did not start: '+str(log))
            with sock, sock.makefile('rb') as f:
                packet(sock,1,3,password)
                assert receive(f)[0][0]==1
                def send(command):
                    packet(sock,2,2,command)
                    response=receive(f)[1]
                    print(command,'=>',response,flush=True)
                    return response
                try:
                    commands(send)
                finally:
                    send('stop')
            assert proc.wait(timeout=40)==0
        finally:
            if proc.poll() is None:
                if os.name == "nt":
                    subprocess.run(["taskkill", "/pid", str(proc.pid), "/t", "/f"], capture_output=True)
                else:
                    proc.terminate()
                proc.wait(timeout=10)
def check(send, tag, value, attribute_id=None, query="base get"):
    for _ in range(20):
        result=send(f'attribute @e[tag={tag},limit=1] {attribute_id or attribute} {query}')
        match = re.search(r'(-?\d+(?:\.\d+)?)\s*$', result)
        if match and float(match[1]) == value:
            return
        time.sleep(.25)
    raise AssertionError((tag,value,result))
def first(send):
    send('forceload add 0 0')
    time.sleep(2)
    send('summon minecraft:pig 0 80 0 {Tags:["da_owned"],NoAI:1b,PersistenceRequired:1b,Invulnerable:1b}')
    send('summon minecraft:pig 0 80 0 {Tags:["da_manual"],NoAI:1b,PersistenceRequired:1b,Invulnerable:1b}')
    check(send,'da_owned',30)
    check(send,'da_owned',3,armor,'get')
    send(f'attribute @e[tag=da_manual,limit=1] {attribute} base set 61')
    check(send,'da_manual',61)
    send(f'attribute @e[tag=da_manual,limit=1] {attribute} modifier add smoke:bonus 4 add_value')
    check(send,'da_manual',4,query='modifier value get smoke:bonus')
    send('save-all flush')
def second(send):
    check(send,'da_owned',40)
    check(send,'da_owned',4,armor,'get')
    check(send,'da_manual',4,query='modifier value get smoke:bonus')
    check(send,'da_manual',61)
    configure(50)
    send('reload')
    check(send,'da_owned',50)
    check(send,'da_owned',5,armor,'get')
    check(send,'da_manual',4,query='modifier value get smoke:bonus')
    check(send,'da_manual',61)
    lower = pack.with_name("priority")
    lower_json = lower / jsonfile.relative_to(pack)
    lower_json.parent.mkdir(parents=True)
    (lower / "pack.mcmeta").write_bytes((pack / "pack.mcmeta").read_bytes())
    lower_json.write_text(json.dumps({"entries": {"minecraft:pig": {attribute: {"value": 22}, armor: {"value": 2}}}}))
    send("reload")
    send('datapack disable "file/priority"')
    send('datapack enable "file/priority" first')
    check(send, "da_owned", 7, armor, "get")
    check(send, "da_owned", 50)
    send('datapack disable "file/priority"')
    send('datapack enable "file/priority" last')
    check(send, "da_owned", 22)
    check(send, "da_manual", 61)
configure(30)
run(1,first)
if mode == "upgrade":
    target = "26.3"
    attribute = "minecraft:max_health"
    armor = "minecraft:armor"
    (pack / "pack.mcmeta").write_text(json.dumps({"pack": {"description": "Upgrade fixture", "min_format": 121, "max_format": 121}}))
configure(40)
run(2,second)
print(loader,'startup, restart persistence and live reload passed',flush=True)
