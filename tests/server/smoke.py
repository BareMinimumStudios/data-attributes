from contextlib import contextmanager, ExitStack
import shutil
import json, os, pathlib, re, secrets, socket, struct, subprocess, sys, tempfile, time
root = pathlib.Path(__file__).resolve().parents[2]
test = pathlib.Path(__file__).resolve().parent
fzzy_edit = sys.argv[4:] == ["--fzzy-edit"]
client_sync = fzzy_edit or sys.argv[4:] == ["--client-sync"]
if (len(sys.argv) not in {4, 5} or (len(sys.argv) == 5 and not client_sync)
        or sys.argv[1] not in {"fabric", "forge", "neoforge"}
        or sys.argv[2] not in {"1.20.1", "1.21.1", "26.3", "upgrade"}
        or sys.argv[3] != "--accept-eula"
        or (client_sync and sys.argv[2] == "upgrade")):
    raise SystemExit("Usage: python tests/server/smoke.py fabric|forge|neoforge 1.20.1|1.21.1|26.3|upgrade --accept-eula [--client-sync|--fzzy-edit]")
loader, mode = sys.argv[1:3]
target = "1.21.1" if mode == "upgrade" else mode
legacy = target == "1.20.1"
if loader not in ("fabric", "forge" if legacy else "neoforge"):
    raise SystemExit("Unsupported loader or client fixture for this Minecraft version")
modifier = "46dbfa0e-3218-4273-b247-fa6aa5290d54" if legacy else "smoke:bonus"
modifier_args = f"{modifier} smoke 4 add" if legacy else f"{modifier} 4 add_value"
world = pathlib.Path(tempfile.mkdtemp(prefix=f"data-attributes-{target}-{loader}-"))
print(f"Test world and logs: {world}", flush=True)
packver = 121 if target == '26.3' else 15 if legacy else 48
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

server_home = os.environ.get(f"DA_{loader.upper()}_SERVER") if legacy else None

if legacy and client_sync and not server_home:
    raise SystemExit(f"Set DA_{loader.upper()}_SERVER to the packaged server for the 1.20.1 multiplayer test")
if server_home:
    if loader == "fabric":
        for jar in ("fabric-server-launch.jar", "server.jar"):
            shutil.copyfile(pathlib.Path(server_home) / jar, world / jar)
    for folder in ("libraries", "mods"):
        shutil.copytree(pathlib.Path(server_home) / folder, world / folder)

def free_port():
    with socket.socket() as sock:
        sock.bind(('127.0.0.1',0))
        return sock.getsockname()[1]
port = free_port()
server_port = free_port()
while server_port == port:
    server_port = free_port()
password = secrets.token_hex(16)
(world / 'eula.txt').write_text('eula=true\n')
(world / 'server.properties').write_text(f'server-ip=127.0.0.1\nserver-port={server_port}\nenable-rcon=true\nrcon.port={port}\nrcon.password={password}\nuse-native-transport=false\nview-distance=3\nsimulation-distance=3\nlevel-type=minecraft:normal\nonline-mode={str(not client_sync).lower()}\nenforce-secure-profile={str(not client_sync).lower()}\nwhite-list=false\nenforce-whitelist=false\npause-when-empty-seconds=-1\n')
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
    if fzzy_edit:
        wrapper.extend(["-PtestFzzyEdit=server", "--project-cache-dir", str(root / "out/fzzy-edit" / target / "server-cache")])
    with log.open('w') as output:
        task = "run" + loader.capitalize() + ("1201" if legacy else "") + "Server"
        launch = [*wrapper, f"-PminecraftTarget={target}", "--init-script", str(test / "isolate.gradle"), task, "--console=plain"]
        if server_home and loader == "fabric":
            launch = [str(pathlib.Path(env["JDK17"]) / "bin/java"), "-Djava.awt.headless=true", "-jar", "fabric-server-launch.jar", "nogui"]
        elif server_home:
            args = "win_args.txt" if os.name == "nt" else "unix_args.txt"
            argfile, = world.glob(f"libraries/net/minecraftforge/forge/1.20.1-*/{args}")
            launch = [str(pathlib.Path(env["JDK17"]) / "bin/java"), "-Djava.awt.headless=true", "@" + str(argfile), "nogui"]
        proc = subprocess.Popen(launch, cwd=world if server_home else root, env=env, stdout=output, stderr=subprocess.STDOUT)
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
            assert proc.wait(timeout=40) == 0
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
    send(f'attribute @e[tag=da_manual,limit=1] {attribute} modifier add {modifier_args}')
    check(send,'da_manual',4,query=f'modifier value get {modifier}')
    send('save-all flush')
def second(send):
    check(send,'da_owned',40)
    check(send,'da_owned',4,armor,'get')
    check(send,'da_manual',4,query=f'modifier value get {modifier}')
    check(send,'da_manual',61)
    configure(50)
    send('reload')
    check(send,'da_owned',50)
    check(send,'da_owned',5,armor,'get')
    check(send,'da_manual',4,query=f'modifier value get {modifier}')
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


@contextmanager
def connected_client(role):
    log = world / f"{role}.log"
    game_dir = world / role
    game_dir.mkdir()
    (game_dir / "options.txt").write_text(
        "onboardAccessibility:false\nskipMultiplayerWarning:true\nrenderDistance:3\nmasterVolume:0.0\n"
    )
    if loader in ("forge", "neoforge"):
        config_dir = game_dir / "config"
        config_dir.mkdir()
        section = "[client]\n" if loader == "forge" else ""
        (config_dir / f"{loader}-client.toml").write_text(section + "showLoadWarnings = false\n")
    env = os.environ | {
        "DA_CLIENT_WORLD": str(game_dir),
        "ALSOFT_DRIVERS": "null",
        "DA_TEST_ADDRESS": f"127.0.0.1:{server_port}",
    }
    jdk = env.get("JDK25" if target == "26.3" else "JDK21")
    if jdk:
        env["JAVA_HOME"] = jdk
    wrapper = ["cmd.exe", "/d", "/c", "gradlew.bat"] if os.name == "nt" else ["sh", "./gradlew"]
    if fzzy_edit:
        wrapper.extend([f"-PtestFzzyEdit={role}", "--project-cache-dir", str(root / "out/fzzy-edit" / target / f"{role}-cache")])
        if legacy:
            env["DA_TEST_PLAYER"] = "DAEditor" if role == "client" else "DAObserver"
    if legacy:
        wrapper.append("--no-daemon")
    flags = subprocess.CREATE_NO_WINDOW if os.name == "nt" else 0
    with log.open("w") as output:
        client = subprocess.Popen(
            [*wrapper, f"-PminecraftTarget={target}", "--init-script", str(test / "isolate.gradle"),
             f"run{loader.capitalize()}{'1201' if legacy else ''}Client", "--console=plain"],
            cwd=root, env=env, stdout=output, stderr=subprocess.STDOUT, creationflags=flags,
        )

        def expect(message):
            for _ in range(180):
                if message in log.read_text(errors="replace"):
                    print(role, message, flush=True)
                    return
                if client.poll() is not None:
                    break
                time.sleep(1)
            raise AssertionError(f"Client did not apply the expected snapshot. See {log}\n{log.read_text(errors='replace')[-2500:]}")

        try:
            yield expect
        finally:
            if client.poll() is None:
                if os.name == "nt":
                    subprocess.run(["taskkill", "/pid", str(client.pid), "/t", "/f"], capture_output=True)
                else:
                    client.terminate()
                client.wait(timeout=10)


def snapshot(effective, datapack):
    return f"Applied Data Attributes sync: {effective} entity entries, {datapack} datapack entries, preview=true"


def check_client_sync(send):
    with ExitStack() as stack:
        editor = stack.enter_context(connected_client("client"))
        editor(snapshot(2, 1))
        if fzzy_edit:
            game_dir = world / "client"
            online = send("list").strip().rsplit(": ", 1)[-1]
            if not re.fullmatch(r"[A-Za-z0-9_]{1,16}", online):
                raise AssertionError(f"Expected one local test player, got {online!r}")
            send(f"op {online}")
            clients = [editor]
            if legacy:
                observer = stack.enter_context(connected_client("observer"))
                observer(snapshot(2, 1))
                clients.append(observer)
                for expect in clients:
                    expect("Fixture cow health=unset, datapack cow=false")
            send('forceload add 0 0')
            time.sleep(1)
            send('summon minecraft:cow 0 80 0 {Tags:["fzzy_edit"],NoAI:1b}')
            check(send, "fzzy_edit", 10)
            edit = game_dir / "fzzy-edit.tmp"
            edit.write_text(
                f'"data_attributes.config.serverConfig.entities" = {{ '
                f'"minecraft:chicken" = {{ data = {{ "{attribute}" = {{ value = 12.0 }} }} }}, '
                f'"minecraft:cow" = {{ data = {{ "{attribute}" = {{ value = 23.0 }} }} }} }}\n'
            )
            edit.replace(game_dir / "fzzy-edit.toml")
            for expect in clients:
                expect(snapshot(3, 1))
                if legacy:
                    expect("Fixture cow health=23.0, datapack cow=false")
            check(send, "fzzy_edit", 23)
            return
        jsonfile.write_text(json.dumps({"entries": {
            "minecraft:pig": {attribute: {"value": 50}},
            "minecraft:cow": {attribute: {"value": 23}},
        }}))
        send("reload")
        editor(snapshot(3, 2))


if client_sync:
    configure(30)
    config = world / "config/data_attributes/config.json5"
    config.parent.mkdir(parents=True)
    config.write_text(json.dumps({"version": 3, "serverConfig": {"overrides": {}, "functions": {}, "entities": {
        "minecraft:chicken": {"data": {attribute: {"value": 12}}},
    }}}))
    run(1, check_client_sync)
    update = "live Fzzy edit" if fzzy_edit else "datapack reload"
    print(f"{loader} {target} client startup, join sync and {update} sync passed", flush=True)
    raise SystemExit(0)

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
