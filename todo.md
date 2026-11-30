1 - Luca
2 - Thatyane
3 - Mariana

# Tarefas

## Feito

- Base Spring Boot, PostgreSQL, JPA e Swagger.
- Modelo de dominio e consultas da etapa anterior preservados.
- Esqueletos de controller, service e Spring Data para as entidades concretas do dominio.
- Login com usuario persistido, BCrypt e emissao e validacao de JWT.
- Criacao inicial opcional de administrador por variaveis de ambiente.
- CRUD de cavernas com DTOs, validacao, paginacao, permissoes e documentacao basica no Swagger; verificado por HTTP com PostgreSQL temporario.
- CRUD de setores de pesquisa com associacao a caverna, validacao, paginacao e permissoes; verificado por HTTP com PostgreSQL temporario.
- CRUDs de plano de seguranca, autorizacao ambiental e relatorio final, com upload e download de PDF; verificados por HTTP com PostgreSQL temporario.

## Permissoes

- Consultas: CONSULTA, PESQUISADOR ou ADMINISTRADOR.
- Criacao, atualizacao, exclusao e upload: PESQUISADOR ou ADMINISTRADOR.
- Usuarios e perfis: ADMINISTRADOR.
- Login e documentacao: publicos.

A configuracao HTTP aplica essas regras gerais. Os endpoints futuros devem declarar `@PreAuthorize` e verificar regras especificas do recurso.

## Pendente

Os comentarios `TODO [1]`, `TODO [2]` e `TODO [3]` identificam os responsaveis. Os demais CRUDs devem ser conferidos individualmente; os cinco recursos da tarefa 1 possuem operacoes HTTP implementadas. Cada responsavel deve aplicar e testar `@PreAuthorize` em todas as operacoes dos seus recursos, incluindo consultas, alteracoes e arquivos.

### 1

- [x] Integrar e verificar com PostgreSQL os cinco CRUDs e o tratamento global de erros.
- [x] Verificar o CRUD de setor de pesquisa e suas associacoes com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de plano de seguranca com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de autorizacao ambiental com PostgreSQL.
- [x] Verificar o CRUD e os arquivos de relatorio final com PostgreSQL.
- [x] Documentar os endpoints da tarefa 1, incluindo autenticacao, erros e multipart no Swagger.
- [x] Complementar a documentacao dos recursos implementados e o roteiro de apresentacao.
- [x] Verificar com PostgreSQL as listagens de planos, autorizacoes e relatorios sem carregamento de arquivos binarios.
- [x] Verificar com PostgreSQL o bloqueio de troca da caverna de um setor ja vinculado a expedicoes ou coletas.
- [x] Verificar os CRUDs de coleta cientifica e movimentacao de equipamento com PostgreSQL, incluindo paginacao, integridade e permissoes de consulta e escrita.
- [x] Verificar operacoes de escrita, conflitos e paginacao dos CRUDs da equipe e arquivos dos recursos de expedicao; verificar concorrencia da capacidade de participacoes.
- [x] Ajustar e verificar a ordenacao solicitada na consulta Criteria e agrupar o carregamento de setores em lotes.
- [x] Verificar com PostgreSQL os CRUDs de caverna e expedicao, filtros Criteria, seguranca e listagens dos demais recursos.

### 2

- [x] CRUD de expedicao e suas associacoes. Validar que os setores pertencem a caverna da expedicao e alinhar a criacao do plano de seguranca, marcado como obrigatorio no modelo.
- [x] Definir e testar a exclusao de expedicao: o modelo usa `cascade = ALL` e `orphanRemoval` para plano, autorizacao, relatorio, participacoes e coletas; movimentacoes nao usam cascade.
- [x] CRUD de participacao em expedicao.
- [x] CRUD de pesquisador.
- [x] CRUD de guia de espeleologia.
- [x] Consulta dinamica de expedicoes com Criteria API, quatro filtros e paginacao.
- [x] Preparar carga de dados reproduzivel e colecao de requisicoes para demonstracao, incluindo usuarios de perfis distintos, associacoes e arquivos. A carga Spring esta ativada por padrao e pode ser desativada com `APP_SEED_ENABLED=false`.
- [x] Explicar no relatorio a seguranca e o SQL da consulta Criteria.

### 3

- [x] CRUD de coleta cientifica e suas associacoes.
- [x] CRUD de amostra.
- [x] Concluir e verificar o CRUD de equipamento: ja existem endpoints e DTOs, mas faltam paginacao, tratamento de conflitos, documentacao e verificacao integrada.
- [x] CRUD de movimentacao de equipamento.
- [x] Tratamento global de erros, validacao, respostas 401/403 e testes da seguranca; erros dos recursos da tarefa 1 integrados. Incluir instante, status, mensagem, caminho e erros por campo; tratar 401/403 tambem na cadeia de filtros.
- [x] Revisar e testar as permissoes em todas as operacoes e aplicar @PreAuthorize em todos os endpoints sob sua responsabilidade.
- [x] Criar gerenciamento de usuarios e perfis restrito a administradores, com senhas BCrypt e invalidacao de tokens ao alterar perfil ou status.
- [x] Verificar a criacao de token_version em banco novo; o projeto usara um banco novo, sem migracao de dados antigos.
- [x] Verificar a regra do ultimo administrador sob alteracoes simultaneas e testar revogacao de JWT, 401 e 403 com usuarios distintos.

