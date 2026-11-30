import argparse
import json
import subprocess
import sys
import uuid
from urllib.parse import urlencode

parser = argparse.ArgumentParser(description="Demonstracao da API usando curl")
parser.add_argument("comando", choices=["ajuda", "login", "cavernas", "expedicoes", "filtros", "permissoes", "demo"])
parser.add_argument("--base-url", default="http://localhost:8080")
parser.add_argument("--login", default="admin.demo")
parser.add_argument("--senha", default="CaveResearch@2026")
args = parser.parse_args()

if args.comando == "ajuda":
    print("make login | cavernas | expedicoes | filtros | permissoes | demo")
    print("Opcoes: BASE_URL=http://localhost:8080 LOGIN=admin.demo SENHA=...")
    sys.exit(0)


def requisicao(metodo, caminho, dados=None, token=None, esperado=None):
    comando = ["curl", "--silent", "--show-error", "--connect-timeout", "5", "--max-time", "30",
               "--request", metodo, "--write-out", "\n%{http_code}", args.base_url.rstrip("/") + caminho]
    if token:
        comando += ["--header", "Authorization: Bearer " + token]
    if dados is not None:
        comando += ["--header", "Content-Type: application/json", "--data-binary", "@-"]
    entrada = json.dumps(dados, ensure_ascii=True) if dados is not None else None
    resultado = subprocess.run(comando, input=entrada, text=True, encoding="utf-8", capture_output=True, check=True)
    corpo, codigo = resultado.stdout.rsplit("\n", 1)
    status = int(codigo)
    try:
        conteudo = json.loads(corpo) if corpo else None
    except json.JSONDecodeError:
        conteudo = corpo
    print(f"\n{metodo} {caminho} -> {status}")
    if conteudo is not None:
        print(json.dumps(conteudo, ensure_ascii=False, indent=2) if isinstance(conteudo, (dict, list)) else conteudo)
    if esperado is not None and status != esperado:
        raise RuntimeError(f"Esperado HTTP {esperado}, recebido {status}")
    return conteudo


def autenticar(login, senha):
    resposta = requisicao("POST", "/api/autenticacao/login", {"login": login, "senha": senha}, esperado=200)
    return resposta["accessToken"]


try:
    token = autenticar(args.login, args.senha)
    if args.comando == "cavernas":
        requisicao("GET", "/api/cavernas?page=0&size=5", token=token, esperado=200)
    elif args.comando == "expedicoes":
        requisicao("GET", "/api/expedicoes?page=0&size=5", token=token, esperado=200)
    elif args.comando == "filtros":
        requisicao("GET", "/api/expedicoes/filtro?" + urlencode({"situacao": "PLANEJADA", "page": 0, "size": 5, "sort": "titulo,asc"}), token=token, esperado=200)
    elif args.comando == "permissoes":
        requisicao("GET", "/api/cavernas", esperado=401)
        consulta = autenticar("consulta.demo", "CaveResearch@2026")
        requisicao("POST", "/api/cavernas", {}, consulta, 403)
        requisicao("POST", "/api/cavernas", {}, token, 400)
        requisicao("GET", "/api/cavernas/999999999", token=token, esperado=404)
    elif args.comando == "demo":
        sufixo = uuid.uuid4().hex[:8]
        caverna = {"nomeOficial": "Gruta demonstracao", "codigoAmbiental": "DEMO-" + sufixo,
                   "municipio": "Cabaceiras", "unidadeFederativa": "PB",
                   "localizacao": {"latitude": -7.1, "longitude": -36.1, "datumGeodesico": "SIRGAS 2000"},
                   "altitude": 10, "extensaoConhecida": 100, "acessoPermitido": True}
        cid = requisicao("POST", "/api/cavernas", caverna, token, 201)["idCaverna"]
        expedicao = {"codigo": "DEMO-" + sufixo, "titulo": "Expedicao demonstracao", "objetivo": "Demonstrar a API",
                     "inicioPrevisto": "2027-03-10T07:30:00", "terminoPrevisto": "2027-03-12T19:00:00",
                     "orcamentoAprovado": 6200, "custoRealizado": 0, "quantidadeMaximaParticipantes": 5,
                     "situacao": "PLANEJADA", "cancelamentoEmergencial": False, "idCaverna": cid, "idsSetores": [],
                     "planoSeguranca": {"procedimentosEvacuacao": "Saida principal", "pontoExternoEncontro": "Base",
                                         "tempoMaximoSemComunicacaoHoras": 3, "telefoneEmergencia": "193", "necessitaEquipeMedica": False}}
        eid = requisicao("POST", "/api/expedicoes", expedicao, token, 201)["idExpedicao"]
        for recurso, identificador in (("cavernas", cid), ("expedicoes", eid)):
            requisicao("GET", f"/api/{recurso}?page=0&size=5", token=token, esperado=200)
            requisicao("GET", f"/api/{recurso}/{identificador}", token=token, esperado=200)
        caverna["nomeOficial"] = "Gruta atualizada"
        expedicao["titulo"] = "Expedicao atualizada"
        requisicao("PUT", f"/api/cavernas/{cid}", caverna, token, 200)
        requisicao("PUT", f"/api/expedicoes/{eid}", expedicao, token, 200)
        requisicao("GET", "/api/expedicoes/filtro?" + urlencode({"idCaverna": cid, "situacao": "PLANEJADA"}), token=token, esperado=200)
        requisicao("DELETE", f"/api/expedicoes/{eid}", token=token, esperado=204)
        requisicao("DELETE", f"/api/cavernas/{cid}", token=token, esperado=204)
except (subprocess.CalledProcessError, OSError, RuntimeError, ValueError, KeyError) as erro:
    print(f"Erro na demonstracao: {erro}", file=sys.stderr)
    if isinstance(erro, subprocess.CalledProcessError) and erro.stderr:
        print(erro.stderr, file=sys.stderr)
    sys.exit(1)
