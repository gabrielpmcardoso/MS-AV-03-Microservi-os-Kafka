"""Teste do fluxo completo; requer os quatro serviços e Kafka iniciados."""
import json
import time
from urllib.request import Request, urlopen
from urllib.error import HTTPError


def request(url, method="GET", body=None):
    data = None if body is None else json.dumps(body).encode()
    req = Request(url, data=data, method=method, headers={"Content-Type": "application/json"})
    with urlopen(req, timeout=10) as response:
        return response.status, json.load(response)


def wait_for(url, predicate=lambda value: True):
    deadline = time.monotonic() + 60
    while time.monotonic() < deadline:
        try:
            _, data = request(url)
            if predicate(data):
                return data
        except HTTPError as error:
            if error.code != 404:
                raise
        time.sleep(1)
    raise TimeoutError(f"Tempo esgotado: {url}")


for category, port, path, update in [
    ("TECNICO", 8082, "tecnico", {"tipoConexao": "FIBRA", "velocidadeContratada": 500,
     "velocidadeInformada": 40, "possuiSinal": True, "enderecoInstalacao": "Rua A, 100", "necessitaVisita": True}),
    ("FINANCEIRO", 8083, "financeiro", {"numeroFatura": "FAT-SMOKE", "valorFatura": 129.90,
     "dataVencimento": "2026-12-10", "dataPagamento": None, "formaPagamento": "PIX"}),
]:
    code, ticket = request("http://localhost:8081/api/chamados", "POST", {
        "nomeCliente": "Teste integrado", "email": "teste@example.com", "telefone": "11999999999",
        "categoria": category, "descricao": "Teste automatizado do fluxo"})
    assert code == 201 and ticket["status"] == "ABERTO"
    identifier = ticket["id"]
    endpoint = f"http://localhost:{port}/api/chamados/{path}/{identifier}"
    received = wait_for(endpoint)
    assert received["id"] == identifier
    assert received["nomeCliente"] == ticket["nomeCliente"]
    assert received["descricao"] == ticket["descricao"]
    assert all(received[key] is None for key in update)
    code, changed = request(endpoint, "PUT", update)
    assert code == 200 and all(changed[key] == value for key, value in update.items())
    history = wait_for(f"http://localhost:8081/api/chamados/{identifier}/historico", lambda entries: len(entries) >= 2)
    assert any(f"chamado-{path}" in entry["evento"] for entry in history)
    print(f"OK: {category}, id={identifier}, consumo, atualização e histórico")
print("Fluxo completo validado.")
