import subprocess
import threading
import queue
import time
import urllib.request
import urllib.error
import json
import re
import sys
import os

# --- CONFIGURACIÓN ---
MODELO_OLLAMA = "qwen3.5:9b"
COMANDO_JAVA = [
    "java",
    "-Dfile.encoding=UTF-8",
    "-Dsun.stdout.encoding=UTF-8",
    "-Dsun.stderr.encoding=UTF-8",
    "--enable-preview",
    "Main"
]
TIEMPO_ESPERA_INPUT = 1.6  # Segundos sin salida nueva para asumir que Java espera input

# Forzar UTF-8 en la terminal de Windows
if os.name == "nt":
    os.system("chcp 65001 > nul")
sys.stdout.reconfigure(encoding="utf-8", errors="replace")


def preguntar_a_ollama(pantalla_juego: str) -> str:
    prompt = f"""Eres un jugador experto jugando a PokeJava (combate por turnos en consola).
Analiza el estado actual (tu vida, tu energía, la vida del rival y los costes/precisión de cada movimiento) y elige la mejor opción numérica válida para ganar.

PANTALLA ACTUAL:
{pantalla_juego}

REGLAS ESTRICTAS:
- Responde ÚNICAMENTE con el número de la opción elegida (ejemplo: 1, 2, 3, 4 o 5).
- Si no tienes energía suficiente para un ataque caro, elige descansar/no hacer nada, un objeto o un ataque barato.
- NO escribas palabras, ni explicaciones, ni puntos. Solo el dígito."""

    data = json.dumps({
        "model": MODELO_OLLAMA,
        "prompt": prompt,
        "stream": False,
        "think": False,  # Evita que Qwen 3.5 gaste tokens en razonamiento interno
        "options": {
            "temperature": 0.2,
            "num_predict": 10
        }
    }).encode("utf-8")

    req = urllib.request.Request(
        "http://localhost:11434/api/generate",
        data=data,
        headers={"Content-Type": "application/json"}
    )

    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            resultado = json.loads(resp.read().decode("utf-8"))
            respuesta = resultado.get("response", "").strip()
            match = re.search(r"\b\d+\b", respuesta)
            return match.group(0) if match else "1"
    except urllib.error.HTTPError as e:
        detalle = e.read().decode("utf-8", errors="ignore")
        print(f"\n[ERROR OLLAMA HTTP {e.code}]: {detalle}\n", flush=True)
        return "1"
    except Exception as e:
        print(f"\n[ERROR CONEXIÓN OLLAMA]: {e}\n", flush=True)
        return "1"


def lector_stdout(pipe, q):
    while True:
        char = pipe.read(1)
        if not char:
            break
        q.put(char)


def ejecutar_partida(num_partida: int):
    print(f"\n{'='*50}")
    print(f" INICIANDO PARTIDA #{num_partida} (MODO INFINITO)")
    print(f"{'='*50}\n", flush=True)

    proceso = subprocess.Popen(
        COMANDO_JAVA,
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        encoding="utf-8",
        errors="replace",
        bufsize=0
    )

    cola_salida = queue.Queue()
    hilo = threading.Thread(
        target=lector_stdout,
        args=(proceso.stdout, cola_salida),
        daemon=True
    )
    hilo.start()

    buffer_pantalla = ""
    ultimo_dato = time.time()
    saltos_consecutivos = 0

    while proceso.poll() is None:
        try:
            char = cola_salida.get(timeout=0.1)
            buffer_pantalla += char
            ultimo_dato = time.time()

            # Evitar imprimir pantallas vacías de 50 saltos de línea seguidos
            if char == "\n":
                saltos_consecutivos += 1
                if saltos_consecutivos <= 2:
                    print(char, end="", flush=True)
            else:
                if char != "\r":
                    saltos_consecutivos = 0
                print(char, end="", flush=True)

        except queue.Empty:
            if buffer_pantalla.strip() and (time.time() - ultimo_dato > TIEMPO_ESPERA_INPUT):
                # Limpiar líneas vacías del historial para enviar contexto denso a la IA
                lineas_limpias = [l for l in buffer_pantalla.splitlines() if l.strip()]
                recorte = "\n".join(lineas_limpias[-30:])

                # Forzar Modo Infinito (opción 2) cuando salga el menú de modo de juego
                if "Infinito" in recorte and "Clasico" in recorte:
                    jugada = "2"
                    motivo = "Forzado Modo Infinito"
                else:
                    jugada = preguntar_a_ollama(recorte)
                    motivo = MODELO_OLLAMA

                # Asegurar que el mensaje del input se vea limpio en su propia línea
                if not buffer_pantalla.endswith("\n"):
                    print()
                print(f"\033[96m[INPUT -> '{jugada}' ({motivo})]\033[0m\n", flush=True)

                try:
                    proceso.stdin.write(jugada + "\n")
                    proceso.stdin.flush()
                except BrokenPipeError:
                    break

                buffer_pantalla = ""
                saltos_consecutivos = 0

    # Vaciar cualquier texto final tras acabar la partida (ej. Game Over / puntuación)
    while not cola_salida.empty():
        char = cola_salida.get_nowait()
        if char == "\n":
            saltos_consecutivos += 1
            if saltos_consecutivos <= 2:
                print(char, end="", flush=True)
        else:
            saltos_consecutivos = 0
            print(char, end="", flush=True)

    print(f"\n\n[PARTIDA #{num_partida} FINALIZADA] Reiniciando en 2 segundos...\n", flush=True)


def bucle_infinito():
    partida = 1
    try:
        while True:
            ejecutar_partida(partida)
            partida += 1
            time.sleep(2)
    except KeyboardInterrupt:
        print("\n\nEjecución detenida por el usuario (Ctrl+C).")


if __name__ == "__main__":
    bucle_infinito()