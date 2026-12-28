"""Para front e back: roda os testes ao fim do turno e só fala se falharem."""
import json
import os
import re
import subprocess
import sys

# Maven, Jest ou Maestro testando agora, chamados por qualquer sessão deste computador.
TESTE_RODANDO = re.compile(
    r"classworlds\.launcher\.Launcher .*\b(test|verify|package|install)\b"
    r"|\bnode\b.*\bjest\b"
    r"|maestro\.cli\.AppKt .*\btest\b")


def ha_teste_rodando():
    try:
        processos = subprocess.run(["ps", "-eo", "args"], capture_output=True, text=True).stdout
    except OSError:
        return False  # sem o comando ps (Windows): roda como antes
    return any(TESTE_RODANDO.search(linha) for linha in processos.splitlines())


if json.load(sys.stdin).get("stop_hook_active"):
    sys.exit(0)  # já avisou uma vez neste turno: evita laço

raiz = os.environ.get("CLAUDE_PROJECT_DIR", ".")
os.chdir(raiz)
mudou = subprocess.run(["git", "status", "--porcelain"], capture_output=True, text=True).stdout
if not any(linha.endswith((".java", ".ts", ".tsx", ".sql", ".xml")) for linha in mudou.splitlines()):
    sys.exit(0)
if ha_teste_rodando():
    sys.exit(0)  # dois testes na mesma pasta se atrapalham; o próximo turno testa

if os.path.exists("mvnw"):
    comando = ["./mvnw", "-q", "test"]
elif os.path.exists("gradlew"):
    comando = ["./gradlew", "-q", "test"]
elif os.path.exists("package.json"):
    comando = ["npm", "test", "--silent"]
else:
    sys.exit(0)

resultado = subprocess.run(comando, capture_output=True, text=True)
if resultado.returncode:
    fim = (resultado.stdout + resultado.stderr).strip().splitlines()[-30:]
    print("Testes falharam:\n" + "\n".join(fim), file=sys.stderr)
    sys.exit(2)
