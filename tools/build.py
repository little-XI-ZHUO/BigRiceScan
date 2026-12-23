"""Build BigRiceScan.

Steps:
  1. use the dependency jars shipped under lib/
  2. compile every Java source under src/main/java (JDK 8)
  3. package application classes, resources and dependencies into one JAR
  4. assemble dist/ as a ready-to-run folder

Needs only Python 3 and a JDK 8. No network access, no downloads.

usage: python -I tools/build.py [--skip-dist]
"""
import os
import shutil
import subprocess
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC_ROOT = os.path.join(ROOT, "src", "main", "java")
RES_ROOT = os.path.join(ROOT, "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets")
LIB = os.path.join(ROOT, "lib")
DIST = os.path.join(ROOT, "dist")
BUILD = os.path.join(DIST, "build")
OUT_JAR = os.path.join(DIST, "BigRiceScan.jar")

APP_NAME = "BigRiceScan"
VERSION = "1.0.0"
MAIN_CLASS = "com.bigricescan.Launch"

MANIFEST = ("Manifest-Version: 1.0\r\n"
            "Main-Class: %s\r\n"
            "Implementation-Title: %s\r\n"
            "Implementation-Version: %s\r\n"
            "\r\n" % (MAIN_CLASS, APP_NAME, VERSION))


def say(msg=""):
    print(msg, flush=True)


def lib_jars():
    if not os.path.isdir(LIB):
        raise SystemExit("lib/ not found. It ships with the repository.")
    jars = sorted(os.path.join(LIB, f) for f in os.listdir(LIB) if f.endswith(".jar"))
    if not jars:
        raise SystemExit("no jars under lib/")
    return jars


def find_javac():
    cands = []
    if os.environ.get("JAVAC"):
        cands.append(os.environ["JAVAC"])
    if os.environ.get("JAVA_HOME"):
        cands.append(os.path.join(os.environ["JAVA_HOME"], "bin", "javac.exe" if os.name == "nt" else "javac"))
    for base in (r"C:\Program Files\Java", r"C:\Program Files (x86)\Java", "/usr/lib/jvm", "/usr/local"):
        if os.path.isdir(base):
            for name in sorted(os.listdir(base), reverse=True):
                if name.lower().startswith(("jdk1.8", "jdk-8", "jdk8")):
                    cands.append(os.path.join(base, name, "bin", "javac.exe" if os.name == "nt" else "javac"))
    which = shutil.which("javac")
    if which:
        cands.append(which)
    for c in cands:
        if os.path.isfile(c) or (which and c == which):
            return c
    raise SystemExit("javac not found. Install JDK 8 and set JAVA_HOME.")


def javac_version(javac):
    r = subprocess.run([javac, "-version"], capture_output=True)
    return (r.stdout + r.stderr).decode("gbk" if os.name == "nt" else "utf-8", "replace").strip()


def collect_sources():
    out = []
    for root, _, files in os.walk(SRC_ROOT):
        for f in sorted(files):
            if f.endswith(".java"):
                out.append(os.path.join(root, f))
    return sorted(out)


def compile_sources(javac, jars):
    classes = os.path.join(BUILD, "classes")
    if os.path.isdir(classes):
        shutil.rmtree(classes)
    os.makedirs(classes)
    sources = collect_sources()
    cp = os.pathsep.join(jars)
    cmd = [javac, "-encoding", "UTF-8", "-Xlint:-options", "-nowarn",
           "-source", "1.8", "-target", "1.8", "-cp", cp, "-d", classes] + sources
    r = subprocess.run(cmd, capture_output=True)
    out = (r.stdout + r.stderr).decode("gbk" if os.name == "nt" else "utf-8", "replace")
    if r.returncode != 0:
        say(out)
        raise SystemExit("compilation failed")
    if out.strip():
        say(out.strip())
    say("compiled %d sources" % len(sources))
    return classes


def package(classes, jars):
    out_path = os.path.join(BUILD, "app.jar")
    icons = os.path.join(ASSETS, "icons")
    with zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED) as zout:
        zout.writestr("META-INF/MANIFEST.MF", MANIFEST.encode("utf-8"))
        for root, _, files in os.walk(classes):
            for f in sorted(files):
                if f.endswith(".class"):
                    full = os.path.join(root, f)
                    zout.write(full, os.path.relpath(full, classes).replace(os.sep, "/"))
        for root, _, files in os.walk(RES_ROOT):
            for f in sorted(files):
                full = os.path.join(root, f)
                zout.write(full, os.path.relpath(full, RES_ROOT).replace(os.sep, "/"))
        for jar in jars:
            with zipfile.ZipFile(jar) as zin:
                for info in zin.infolist():
                    if info.filename.endswith("/"):
                        continue
                    zout.writestr(info.filename, zin.read(info.filename))
        for f in sorted(os.listdir(icons)):
            if f.endswith(".png"):
                zout.write(os.path.join(icons, f), "brand/" + f)
    return out_path


def verify(jar_path):
    with zipfile.ZipFile(jar_path) as z:
        names = set(z.namelist())
        bad = z.testzip()
    need = {"com/bigricescan/Launch.class",
            "com/webfinder/portscan/PortScan.class",
            "org/h2/Driver.class",
            "org/jsoup/Jsoup.class",
            "org/apache/http/client/HttpClient.class",
            "com/alibaba/fastjson/JSON.class",
            "META-INF/MANIFEST.MF",
            "FXMLDocument.fxml"}
    missing = sorted(need - names)
    if bad or missing:
        raise SystemExit("VERIFY FAILED missing=%s corrupt=%s" % (missing, bad))
    say("verified %d entries" % len(names))


LAUNCHER = """@echo off
rem %(name)s launcher. Needs Java 8 (JDK or JRE that bundles JavaFX).
setlocal
set "DIR=%%~dp0"
set "JAR=%%DIR%%%(jar)s"
if not exist "%%JAR%%" (
    echo [!] jar not found: "%%JAR%%"
    pause
    exit /b 1
)
set "JAVAW=javaw"
where javaw >nul 2>&1
if errorlevel 1 (
    if exist "%%JAVA_HOME%%\\bin\\javaw.exe" (
        set "JAVAW=%%JAVA_HOME%%\\bin\\javaw.exe"
    ) else (
        echo [!] javaw not found. Install Java 8 ^(with JavaFX^) first.
        pause
        exit /b 1
    )
)
start "" /b "%%JAVAW%%" -jar "%%JAR%%"
endlocal
"""

DICT_EXAMPLE = """# BigRiceScan 通用弱口令字典
# 用法：把这个文件改名为 BigRiceScan-dict.txt，放在 BigRiceScan.jar 同目录，重启生效。
#
# 每行一组「用户名:口令」，会替换内置的 8 组通用口令（产品专属默认口令不受影响）。
# max=N  通用字典最多试几组，默认 8。
#
# max=20
# admin:Company@2024
# test:Test@123
# root:root
"""


def assemble_dist():
    subs = {"name": APP_NAME, "jar": APP_NAME + ".jar"}
    with open(os.path.join(DIST, APP_NAME + ".bat"), "w", newline="") as fh:
        fh.write(LAUNCHER % subs)
    shutil.copy2(os.path.join(ROOT, "tools", "create-shortcut.ps1"), os.path.join(DIST, "create-shortcut.ps1"))
    with open(os.path.join(DIST, APP_NAME + "-dict.example.txt"), "w", encoding="utf-8", newline="\n") as fh:
        fh.write(DICT_EXAMPLE)
    shutil.copy2(os.path.join(ASSETS, APP_NAME + ".ico"), os.path.join(DIST, APP_NAME + ".ico"))


def install_shortcut():
    script = os.path.join(DIST, "create-shortcut.ps1")
    if not os.path.isfile(script):
        return
    try:
        r = subprocess.run(["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass",
                            "-File", script], capture_output=True)
        out = (r.stdout + r.stderr).decode("gbk" if os.name == "nt" else "utf-8", "replace").strip()
        if r.returncode == 0:
            say("desktop shortcut ready")
        else:
            say("shortcut not created: " + out)
    except Exception as e:
        say("shortcut not created: " + str(e))


def main():
    argv = sys.argv[1:]
    skip_dist = False
    i = 0
    while i < len(argv):
        if argv[i] == "--skip-dist":
            skip_dist = True
            i += 1
        else:
            raise SystemExit("unknown argument: " + argv[i])
    say("=== %s %s build ===" % (APP_NAME, VERSION))
    jars = lib_jars()
    say("libraries: %d" % len(jars))

    javac = find_javac()
    say("javac: " + javac + "  [" + javac_version(javac) + "]")
    os.makedirs(BUILD, exist_ok=True)
    classes = compile_sources(javac, jars)
    jar_path = package(classes, jars)
    if os.path.isfile(OUT_JAR):
        os.remove(OUT_JAR)
    shutil.move(jar_path, OUT_JAR)
    verify(OUT_JAR)
    say("jar %s  %.1f MB" % (OUT_JAR, os.path.getsize(OUT_JAR) / 1048576))
    shutil.rmtree(BUILD, ignore_errors=True)

    if not skip_dist:
        assemble_dist()
        install_shortcut()
        say("dist folder ready: " + DIST)
    say("=== done ===")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()