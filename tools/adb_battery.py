#!/usr/bin/env python3
"""UI battery for the debug build on a real phone. Wipes ONLY the .debug copy's data.
Run from the repo root with the phone unlocked and untouched: python3 tools/adb_battery.py"""
import re, subprocess, sys, time
import xml.etree.ElementTree as ET

PKG = "io.github.d4vram369.bloqueo400.debug"
ACTIVITY = f"{PKG}/io.github.d4vram369.bloqueo400.MainActivity"
PREFS = "shared_prefs/rules.xml"
results = []

def adb(*args, data=None):
    return subprocess.run(["adb", *args], input=data, capture_output=True, text=True, timeout=60).stdout

def nodes():
    if f" {PKG}/" not in adb("shell", "dumpsys window | grep mCurrentFocus"):
        sys.exit("ABORTADO: la app de prueba no está delante. No se toca nada más.")
    for _ in range(5):  # The dump fails while something is animating.
        if "dumped" in adb("shell", "uiautomator dump /sdcard/u.xml"):
            return list(ET.fromstring(adb("exec-out", "cat /sdcard/u.xml")).iter("node"))
        time.sleep(1)
    sys.exit("ABORTADO: no se pudo leer la pantalla.")

def texts():
    return [v for n in nodes() for v in (n.get("text"), n.get("content-desc")) if v]

def seen(text):
    return any(text in t for t in texts())

def find(label):
    for n in nodes():
        if label in (n.get("text"), n.get("content-desc")):
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
            return (x1 + x2) // 2, (y1 + y2) // 2
    return None

def tap(label):
    point = find(label)
    if not point:
        raise AssertionError(f"no se ve «{label}»")
    adb("shell", f"input tap {point[0]} {point[1]}")
    time.sleep(1.2)

def type_in(label, value):
    tap(label)
    adb("shell", f"input text '{value}'")
    time.sleep(0.8)

def back():
    adb("shell", "input keyevent 4")
    time.sleep(1)

def start():
    adb("shell", f"am start --user 0 -n {ACTIVITY}")
    time.sleep(2.5)

def restart():
    adb("shell", f"am force-stop --user 0 {PKG}")
    start()

def check(name, condition):
    results.append((name, bool(condition)))
    print(("OK    " if condition else "FALLA ") + name, flush=True)

def case(fn):
    try:
        fn()
    except AssertionError as e:
        check(f"{fn.__name__}: {e}", False)
        if find("Cancelar"):
            tap("Cancelar")

def scroll(up=True):
    adb("shell", "input swipe 540 1700 540 700 300" if up else "input swipe 540 700 540 1700 300")
    time.sleep(1)

def guide():
    check("guía: sale en instalación limpia", seen("Publicidad, fuera"))
    tap("Siguiente"); check("guía: página 62023", seen("620 23 20 45"))
    tap("Siguiente"); check("guía: página 614", seen("614 02 44 58"))
    tap("Saltar"); check("guía: Saltar lleva a la pantalla principal", seen("Prefijos bloqueados"))
    check("lista: 400 de serie y permanente", seen("400 xxx xxx") and seen("Siempre"))

def add_three_days():
    tap("Añadir"); type_in("Prefijo o número", "614"); tap("3 días")
    check("hoja: muestra hasta cuándo", seen("Hasta:"))
    tap("Añadir")
    check("lista: 614 con 3 días", seen("614 xxx xxx") and seen("Quedan 3 días"))

def custom_hour():
    tap("Añadir"); type_in("Prefijo o número", "62023"); tap("Otro")
    check("hoja: campo «Cuánto» visible con el teclado abierto", find("Cuánto"))
    type_in("Cuánto", "1"); tap("Añadir")
    check("lista: 62023 con 1 hora", seen("620 23x xxx") and seen("Quedan 60 minutos"))

def duplicate():
    tap("Añadir"); type_in("Prefijo o número", "400")
    check("hoja: 400 repetido se rechaza", seen("Ya tienes esa regla"))
    back(); tap("Cancelar")

def undo():
    tap("Eliminar 614 xxx xxx")
    check("borrar: la regla desaparece", not find("614 xxx xxx"))
    tap("Deshacer")
    check("deshacer: vuelve como temporal", seen("Quedan 3 días"))

def extend():
    tap("Añadir"); type_in("Prefijo o número", "614"); tap("7 días"); tap("Añadir")
    check("alargar: 614 pasa a 7 días sin duplicarse",
          seen("Quedan 7 días") and texts().count("614 xxx xxx") == 1)

def tester():
    scroll(); type_in("Número completo", "614024458"); tap("Probar")
    check("probador: un 614 se bloquearía", seen("Se bloquearía"))
    scroll(up=False)

def expiry():
    adb("shell", f"am force-stop --user 0 {PKG}")
    adb("shell", f"run-as {PKG} sed -i 's/name=\"until:614\" value=\"[0-9]*\"/name=\"until:614\" value=\"1000\"/' {PREFS}")
    start()
    check("caducidad: 614 figura Terminado", seen("Terminado"))
    scroll(); type_in("Número completo", "614024458"); tap("Probar")
    check("caducidad: el 614 ya no se bloquearía", seen("No se bloquearía"))
    scroll(up=False); tap("Repetir")
    check("repetir: vuelve a 7 días", seen("Quedan 7 días"))

def theme():
    dark_first = find("Cambiar a tema claro") is not None
    now_label = "Cambiar a tema claro" if dark_first else "Cambiar a tema oscuro"
    other = "Cambiar a tema oscuro" if dark_first else "Cambiar a tema claro"
    tap(now_label); check("tema: el botón cambia", find(other))
    restart(); check("tema: se recuerda al reabrir", find(other))
    tap(other); check("tema: vuelve al del móvil", find(now_label))

def persistence():
    restart()
    check("persistencia: reglas siguen tras cerrar", seen("620 23x xxx") and seen("614 xxx xxx"))
    check("persistencia: la guía no vuelve a salir", not seen("Publicidad, fuera"))

def upgrade_from_v12():
    adb("shell", f"am force-stop --user 0 {PKG}")
    old = ('<?xml version="1.0" encoding="utf-8" standalone="yes" ?><map>'
           '<set name="prefixes"><string>400</string><string>62023</string></set></map>')
    adb("shell", f"run-as {PKG} sh -c 'cat > {PREFS}'", data=old)
    start()
    check("desde v1.2: sale la guía una vez", seen("Publicidad, fuera"))
    tap("Saltar")
    check("desde v1.2: las reglas quedan permanentes", seen("620 23x xxx") and not seen("Qued"))

adb("shell", f"pm clear --user 0 {PKG}")
start()
for test in (guide, add_three_days, custom_hour, duplicate, undo, extend, tester,
             expiry, theme, persistence, upgrade_from_v12):
    case(test)
failed = sum(not ok for _, ok in results)
print(f"\n{len(results) - failed}/{len(results)} comprobaciones correctas")
sys.exit(1 if failed else 0)
