PYTHON ?= python
BASE_URL ?= http://localhost:8080
LOGIN ?= admin.demo
SENHA ?= CaveResearch@2026

.PHONY: ajuda login cavernas expedicoes filtros permissoes demo

ajuda:
	@$(PYTHON) docs/demonstracao/curl_demo.py ajuda

login cavernas expedicoes filtros permissoes demo:
	@$(PYTHON) docs/demonstracao/curl_demo.py $@ --base-url "$(BASE_URL)" --login "$(LOGIN)" --senha "$(SENHA)"
