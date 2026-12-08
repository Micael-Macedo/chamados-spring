# Testes e demonstração — Trabalho 02 (persistência com PostgreSQL)

Evidências das requisições realizadas na API após a evolução para PostgreSQL. A sequência reproduzível está em [`requisicoes-jpa.http`](requisicoes-jpa.http), para a extensão **REST Client** do VS Code.

> **Importante:** execute na ordem, com o banco inicial carregado pelos scripts de `db/init/` (10 chamados, IDs 1 a 10). Os dados agora ficam no PostgreSQL, então os IDs e as contagens dependem do estado do volume do banco. Para restaurar o cenário: `docker compose down -v && docker compose up --build`.
>
> Este é um arquivo **novo**. Os evidências do Trabalho 01 permanecem em [`TESTES.md`](TESTES.md) e [`requisicoes.http`](requisicoes.http), sem alteração.

## Visão geral

| # | Teste | Requisição | Status |
|---|---|---|---|
| 1 | Listar todos os chamados | `GET /chamados` | 200 OK |
| 2 | Consultar chamado por ID | `GET /chamados/7` | 200 OK |
| 3 | Consultar chamado inexistente | `GET /chamados/99` | 404 Not Found |
| 4 | Filtrar por setor | `GET /chamados/setor?nome=FINANCEIRO` | 200 OK |
| 5 | Filtrar por setor inexistente | `GET /chamados/setor?nome=marketing` | 200 OK |
| 6 | Filtrar por prioridade | `GET /chamados/prioridade?nivel=alta` | 200 OK |
| 7 | Filtrar por prioridade inválida | `GET /chamados/prioridade?nivel=urgente` | 400 Bad Request |
| 8 | Buscar pelo título | `GET /chamados/busca?texto=impressora` | 200 OK |
| 9 | Buscar texto sem correspondência | `GET /chamados/busca?texto=teclado` | 200 OK |
| 10 | Listar chamados críticos | `GET /chamados/criticos` | 200 OK |
| 11 | Resumo por status | `GET /chamados/resumo` | 200 OK |
| 12 | Cadastrar novo chamado | `POST /chamados` | 201 Created |
| 13 | Verificar o chamado cadastrado | `GET /chamados/11` | 200 OK |
| 14 | Verificar o resumo após o cadastro | `GET /chamados/resumo` | 200 OK |
| 15 | Verificar os críticos após o cadastro | `GET /chamados/criticos` | 200 OK |
| 16 | Verificar persistência após reiniciar a app | `GET /chamados/11` | 200 OK |
| 17 | Atualizar um chamado | `PUT /chamados/11` | 200 OK |
| 18 | Verificar que a atualização não criou outro registro | `GET /chamados/resumo` | 200 OK |
| 19 | Atualizar chamado inexistente | `PUT /chamados/99` | 404 Not Found |
| 20 | Excluir um chamado | `DELETE /chamados/11` | 204 No Content |
| 21 | Consultar o chamado excluído | `GET /chamados/11` | 404 Not Found |
| 22 | Excluir chamado inexistente | `DELETE /chamados/99` | 404 Not Found |
| 23 | Verificar o resumo após a exclusão | `GET /chamados/resumo` | 200 OK |

## Cobertura dos requisitos

| Exigência | Testes |
|---|---|
| Consultas via Repository | 1, 2 |
| Filtros (setor, prioridade, título) via Repository | 4, 6, 8 |
| Situações sem correspondência | 3, 5, 9 |
| Regra combinada `/criticos` | 10, 15 |
| Resumo por status (`countByStatus`) | 11, 14 |
| Cadastro com `save` e HTTP 201 | 12 |
| ID inexistente → 404 | 3 |
| Prioridade inválida → 400 | 7 |
| Dados disponíveis após reinício | 16 |
| Atualização com `save` sobre o registro existente (200) | 17, 18 |
| Exclusão com `deleteById` (204) | 20, 21, 23 |
| ID inexistente → 404 em PUT e DELETE | 19, 22 |

## Dados iniciais (carregados por `db/init/02-data.sql`)

| ID | Título | Solicitante | Setor | Prioridade | Status |
|---|---|---|---|---|---|
| 1 | Impressora não imprime | Rafael Rocha | Financeiro | ALTA | ABERTO |
| 2 | Erro no sistema de ponto | Micael Macedo | RH | MEDIA | RESOLVIDO |
| 3 | Erro no processo de cadastro | Jaiana Santana | TI | BAIXA | ABERTO |
| 4 | Não funciona no meu computador | Joselito Junior | Financeiro | ALTA | EM_ANDAMENTO |
| 5 | IMPRESSORA não imprime | Rafael Rocha | RH | MEDIA | RESOLVIDO |
| 6 | impressora não imprime | Micael Macedo | TI | BAIXA | ABERTO |
| 7 | Senha bloqueada no sistema | Jaiana Santana | Financeiro | ALTA | RESOLVIDO |
| 8 | Sem acesso à rede Wi-Fi | Joselito Junior | RH | MEDIA | EM_ANDAMENTO |
| 9 | Criar conta de e-mail para novo funcionário | Rafael Rocha | TI | BAIXA | ABERTO |
| 10 | Rede fora do ar no setor | Micael Macedo | Gerencia | ALTA | EM_ANDAMENTO |

---

## Teste 1 — Listar todos os chamados

**Requisição**

```http
GET http://localhost:8080/chamados
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "titulo": "Impressora não imprime", "solicitante": "Rafael Rocha", "setor": "Financeiro", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 2, "titulo": "Erro no sistema de ponto", "solicitante": "Micael Macedo", "setor": "RH", "prioridade": "MEDIA", "status": "RESOLVIDO" },
  { "id": 3, "titulo": "Erro no processo de cadastro", "solicitante": "Jaiana Santana", "setor": "TI", "prioridade": "BAIXA", "status": "ABERTO" },
  { "id": 4, "titulo": "Não funciona no meu computador", "solicitante": "Joselito Junior", "setor": "Financeiro", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 5, "titulo": "IMPRESSORA não imprime", "solicitante": "Rafael Rocha", "setor": "RH", "prioridade": "MEDIA", "status": "RESOLVIDO" },
  { "id": 6, "titulo": "impressora não imprime", "solicitante": "Micael Macedo", "setor": "TI", "prioridade": "BAIXA", "status": "ABERTO" },
  { "id": 7, "titulo": "Senha bloqueada no sistema", "solicitante": "Jaiana Santana", "setor": "Financeiro", "prioridade": "ALTA", "status": "RESOLVIDO" },
  { "id": 8, "titulo": "Sem acesso à rede Wi-Fi", "solicitante": "Joselito Junior", "setor": "RH", "prioridade": "MEDIA", "status": "EM_ANDAMENTO" },
  { "id": 9, "titulo": "Criar conta de e-mail para novo funcionário", "solicitante": "Rafael Rocha", "setor": "TI", "prioridade": "BAIXA", "status": "ABERTO" },
  { "id": 10, "titulo": "Rede fora do ar no setor", "solicitante": "Micael Macedo", "setor": "Gerencia", "prioridade": "ALTA", "status": "EM_ANDAMENTO" }
]
```

**Explicação:** o controller chama `repository.findAllByOrderByIdAsc()` e converte cada entidade em `ChamadoResponse`. Os dados vêm da tabela `chamados` do PostgreSQL, populada por `db/init/02-data.sql` na primeira inicialização do volume. A ordenação por ID mantém a mesma ordem das evidências do Trabalho 01.

---

## Teste 2 — Consultar chamado por ID

**Requisição**

```http
GET http://localhost:8080/chamados/7
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 7,
  "titulo": "Senha bloqueada no sistema",
  "solicitante": "Jaiana Santana",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "RESOLVIDO"
}
```

**Explicação:** `repository.findById(7)` retorna um `Optional` com a entidade; o controller a converte em DTO. O corpo JSON mantém exatamente as seis chaves do Trabalho 01.

---

## Teste 3 — Consultar chamado inexistente

**Requisição**

```http
GET http://localhost:8080/chamados/99
```

**Resposta**

```http
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "timestamp": "2026-11-29T00:00:00.000Z",
  "status": 404,
  "error": "Not Found",
  "message": "404 NOT_FOUND",
  "path": "/chamados/99"
}
```

**Explicação:** `findById(99)` devolve `Optional.empty()` e o `orElseThrow` lança `ResponseStatusException(HttpStatus.NOT_FOUND)`. A mensagem aparece porque `spring.web.error.include-message=always` continua ativo.

---

## Teste 4 — Filtrar por setor

**Requisição**

```http
GET http://localhost:8080/chamados/setor?nome=FINANCEIRO
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "titulo": "Impressora não imprime", "solicitante": "Rafael Rocha", "setor": "Financeiro", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 4, "titulo": "Não funciona no meu computador", "solicitante": "Joselito Junior", "setor": "Financeiro", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 7, "titulo": "Senha bloqueada no sistema", "solicitante": "Jaiana Santana", "setor": "Financeiro", "prioridade": "ALTA", "status": "RESOLVIDO" }
]
```

**Explicação:** a consulta derivada `findBySetorIgnoreCaseOrderByIdAsc` faz a comparação ignoring case no banco. O parâmetro em maiúsculas encontra os três chamados cadastrados como "Financeiro".

---

## Teste 5 — Filtrar por setor inexistente

**Requisição**

```http
GET http://localhost:8080/chamados/setor?nome=marketing
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[]
```

**Explicação:** a consulta é válida, mas não há registros para "Marketing". Como antes, filtros sem resultado retornam 200 com array vazio, e não 404.

---

## Teste 6 — Filtrar por prioridade

**Requisição**

```http
GET http://localhost:8080/chamados/prioridade?nivel=alta
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "titulo": "Impressora não imprime", "solicitante": "Rafael Rocha", "setor": "Financeiro", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 4, "titulo": "Não funciona no meu computador", "solicitante": "Joselito Junior", "setor": "Financeiro", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 7, "titulo": "Senha bloqueada no sistema", "solicitante": "Jaiana Santana", "setor": "Financeiro", "prioridade": "ALTA", "status": "RESOLVIDO" },
  { "id": 10, "titulo": "Rede fora do ar no setor", "solicitante": "Micael Macedo", "setor": "Gerencia", "prioridade": "ALTA", "status": "EM_ANDAMENTO" }
]
```

**Explicação:** o texto `alta` é convertido para `Prioridade.ALTA` e a consulta `findByPrioridadeOrderByIdAsc` busca no banco. O chamado 7 aparece porque está ALTA, embora resolvido (compare com o teste 10).

---

## Teste 7 — Filtrar por prioridade inválida

**Requisição**

```http
GET http://localhost:8080/chamados/prioridade?nivel=urgente
```

**Resposta**

```http
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "timestamp": "2026-11-29T00:02:10.000Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Prioridade inválida: urgente",
  "path": "/chamados/prioridade"
}
```

**Explicação:** `Prioridade.valueOf("URGENTE")` lança `IllegalArgumentException`, convertida em `ResponseStatusException(HttpStatus.BAD_REQUEST)` com a mesma mensagem do Trabalho 01.

---

## Teste 8 — Buscar pelo título

**Requisição**

```http
GET http://localhost:8080/chamados/busca?texto=impressora
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "titulo": "Impressora não imprime", "solicitante": "Rafael Rocha", "setor": "Financeiro", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 5, "titulo": "IMPRESSORA não imprime", "solicitante": "Rafael Rocha", "setor": "RH", "prioridade": "MEDIA", "status": "RESOLVIDO" },
  { "id": 6, "titulo": "impressora não imprime", "solicitante": "Micael Macedo", "setor": "TI", "prioridade": "BAIXA", "status": "ABERTO" }
]
```

**Explicação:** `findByTituloContainingIgnoreCaseOrderByIdAsc` reproduz o `contains` case-insensitive do Trabalho 01, agora executado pelo banco. Encontra "Impressora", "IMPRESSORA" e "impressora".

---

## Teste 9 — Buscar texto sem correspondência

**Requisição**

```http
GET http://localhost:8080/chamados/busca?texto=teclado
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[]
```

**Explicação:** nenhum título contém "teclado". A busca é válida, então o resultado é 200 com array vazio.

---

## Teste 10 — Listar chamados críticos

**Requisição**

```http
GET http://localhost:8080/chamados/criticos
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "titulo": "Impressora não imprime", "solicitante": "Rafael Rocha", "setor": "Financeiro", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 4, "titulo": "Não funciona no meu computador", "solicitante": "Joselito Junior", "setor": "Financeiro", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 10, "titulo": "Rede fora do ar no setor", "solicitante": "Micael Macedo", "setor": "Gerencia", "prioridade": "ALTA", "status": "EM_ANDAMENTO" }
]
```

**Explicação:** a consulta `findByPrioridadeAndStatusNotOrderByIdAsc(ALTA, RESOLVIDO)` mantém a regra "prioridade ALTA e status diferente de RESOLVIDO". O chamado 7 é ALTA, mas está RESOLVIDO, por isso não aparece.

---

## Teste 11 — Resumo por status

**Requisição**

```http
GET http://localhost:8080/chamados/resumo
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "abertos": 4,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 10
}
```

**Explicação:** o controller usa `repository.countByStatus(...)` para cada status e `repository.count()` para o total. A chave JSON continua sendo **`total`**, igual ao comportamento real do `ChamadoResumo` no Trabalho 01.

---

## Teste 12 — Cadastrar novo chamado

**Requisição**

```http
POST http://localhost:8080/chamados
Content-Type: application/json

{
  "titulo": "Servidor de arquivos fora do ar",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "ALTA"
}
```

**Resposta**

```http
HTTP/1.1 201
Content-Type: application/json
```

```json
{
  "id": 11,
  "titulo": "Servidor de arquivos fora do ar",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Explicação:** o JSON é desserializado em `ChamadoCreate`, o controller cria a entidade (com `status` padrão `ABERTO`) e chama `repository.save()`. O `GenerationType.IDENTITY` gera o ID 11 porque `db/init/02-data.sql` ajustou a sequence após inserir os IDs 1 a 10 explicitamente. O `@ResponseStatus(HttpStatus.CREATED)` mantém o 201.

---

## Teste 13 — Verificar o chamado cadastrado

**Requisição**

```http
GET http://localhost:8080/chamados/11
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 11,
  "titulo": "Servidor de arquivos fora do ar",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Explicação:** `repository.findById(11)` encontra o registro gravado no teste 12, confirmando que o `save` persistiu no banco e não apenas em memória.

---

## Teste 14 — Verificar o resumo após o cadastro

**Requisição**

```http
GET http://localhost:8080/chamados/resumo
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "abertos": 5,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 11
}
```

**Explicação:** `abertos` e `total` aumentaram em 1 em relação ao teste 11. As contagens são feitas a cada requisição diretamente no banco.

---

## Teste 15 — Verificar os críticos após o cadastro

**Requisição**

```http
GET http://localhost:8080/chamados/criticos
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "titulo": "Impressora não imprime", "solicitante": "Rafael Rocha", "setor": "Financeiro", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 4, "titulo": "Não funciona no meu computador", "solicitante": "Joselito Junior", "setor": "Financeiro", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 10, "titulo": "Rede fora do ar no setor", "solicitante": "Micael Macedo", "setor": "Gerencia", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 11, "titulo": "Servidor de arquivos fora do ar", "solicitante": "Jaiana Santana", "setor": "TI", "prioridade": "ALTA", "status": "ABERTO" }
]
```

**Explicação:** o chamado 11 (ALTA + ABERTO) passa a fazer parte dos críticos, confirmando que a consulta ao banco considera os dados recém-cadastrados.

---

## Teste 16 — Persistência após reiniciar a aplicação

**Procedimento**

```bash
docker compose restart app
```

**Requisição**

```http
GET http://localhost:8080/chamados/11
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 11,
  "titulo": "Servidor de arquivos fora do ar",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Explicação:** a aplicação foi reiniciada, mas o container do PostgreSQL e seu volume permaneceram. O chamado 11 continua disponível porque os dados estão no banco, e não mais em uma `ArrayList` da JVM. Opcionalmente, `GET /chamados/resumo` após o reinício continua retornando `total: 11`.

---

## Teste 17 — Atualizar um chamado

**Requisição**

```http
PUT http://localhost:8080/chamados/11
Content-Type: application/json

{
  "titulo": "Servidor de arquivos em manutenção",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 11,
  "titulo": "Servidor de arquivos em manutenção",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

**Explicação:** o controller busca o chamado com `repository.findById(11)`, altera os campos da entidade existente e chama `repository.save(...)`. Como a entidade já tem ID, o `save` faz `UPDATE` na mesma linha, sem criar outro registro. O `id` continua 11. Se `status` for omitido no corpo, o status atual é mantido.

---

## Teste 18 — Verificar que a atualização não criou outro registro

**Requisição**

```http
GET http://localhost:8080/chamados/resumo
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "abertos": 4,
  "emAndamento": 4,
  "resolvidos": 3,
  "total": 11
}
```

**Explicação:** o total continua 11, o mesmo valor do teste 14, então o `PUT` não inseriu uma nova linha. Ele alterou o registro existente. A única mudança nas contagens é que o chamado 11 saiu de `ABERTO` e passou a `EM_ANDAMENTO` (abertos 5 → 4, emAndamento 3 → 4).

---

## Teste 19 — Atualizar chamado inexistente

**Requisição**

```http
PUT http://localhost:8080/chamados/99
Content-Type: application/json

{
  "titulo": "Servidor de arquivos em manutenção",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

**Resposta**

```http
HTTP/1.1 404
Content-Type: application/json
```
```json
{
  "timestamp": "2026-12-08T15:05:50.156Z",
  "status": 404,
  "error": "Not Found",
  "message": "404 NOT_FOUND",
  "path": "/chamados/99"
}
```

**Explicação:** `repository.findById(99)` não encontra registro e o controller lança `ResponseStatusException(NOT_FOUND)`. Nada é gravado no banco.

---

## Teste 20 — Excluir um chamado

**Requisição**

```http
DELETE http://localhost:8080/chamados/11
```

**Resposta**

```http
HTTP/1.1 204
```

**Explicação:** o controller confirma a existência com `repository.existsById(11)` e remove a linha com `repository.deleteById(11)`. O 204 não tem corpo.

---

## Teste 21 — Consultar o chamado excluído

**Requisição**

```http
GET http://localhost:8080/chamados/11
```

**Resposta**

```http
HTTP/1.1 404
Content-Type: application/json
```
```json
{
  "timestamp": "2026-12-08T15:08:37.713Z",
  "status": 404,
  "error": "Not Found",
  "message": "404 NOT_FOUND",
  "path": "/chamados/11"
}
```

**Explicação:** o chamado 11 não existe mais no banco, confirmando que a exclusão removeu o registro.

---

## Teste 22 — Excluir chamado inexistente

**Requisição**

```http
DELETE http://localhost:8080/chamados/99
```

**Resposta**

```http
HTTP/1.1 404
Content-Type: application/json
```
```json
{
  "timestamp": "2026-12-08T15:09:59.283Z",
  "status": 404,
  "error": "Not Found",
  "message": "404 NOT_FOUND",
  "path": "/chamados/99"
}
```

**Explicação:** `repository.existsById(99)` retorna `false`, e o controller responde 404 sem tentar excluir.

---

## Teste 23 — Verificar o resumo após a exclusão

**Requisição**

```http
GET http://localhost:8080/chamados/resumo
```

**Resposta**

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "abertos": 4,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 10
}
```

**Explicação:** o total voltou a 10, com os 10 chamados iniciais. O chamado 11 (que após o teste 17 estava `EM_ANDAMENTO`) saiu das contagens.

---

## Como restaurar o cenário de teste

```bash
docker compose down -v
docker compose up --build
```

O volume `-v` é removido, os scripts de `db/init/` rodam novamente e os 10 chamados iniciais voltam com IDs de 1 a 10.
