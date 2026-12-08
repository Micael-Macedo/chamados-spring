# API REST de Gerenciamento de Chamados — Trabalho 02

Trabalho da disciplina **Linguagens para Aplicação Comercial** (Java, Spring Boot e JSON).

Esta versão evolui o Trabalho 01: os chamados não ficam mais em coleções Java em memória, mas em um banco **PostgreSQL** acessado por **Spring Data JPA**. As oito rotas originais continuam funcionando com as mesmas estruturas JSON. A API agora também oferece `PUT /chamados/{id}` (atualizar) e `DELETE /chamados/{id}` (excluir).

## Integrantes

- Jaiana Santana
- Micael Macedo
- Rafael Rocha

## Versões

| Versão | Tag | Descrição |
|---|---|---|
| Trabalho 01 | [`trabalho-01`](https://github.com/Micael-Macedo/chamados-spring/tree/trabalho-01) | API REST com armazenamento em memória (coleções Java) |
| Trabalho 02 | [`trabalho-02`](https://github.com/Micael-Macedo/chamados-spring/tree/trabalho-02) | Persistência com PostgreSQL, Spring Data JPA, PUT/DELETE e DTOs |

Alterações entre as versões: [comparar trabalho-01...trabalho-02](https://github.com/Micael-Macedo/chamados-spring/compare/trabalho-01...trabalho-02)

## Tecnologias

- Java 25
- Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Hibernate)
- PostgreSQL 16 (via imagem Docker `postgres:16`)
- Jackson (conversão JSON, incluída no Spring Web)
- Maven (via Maven Wrapper `mvnw`)
- Docker / Docker Compose
- H2 (apenas nos testes automatizados)

## O que mudou em relação ao Trabalho 01

| Item | Trabalho 01 | Trabalho 02 |
|---|---|---|
| Armazenamento | `ArrayList<Chamado>` + `AtomicInteger` no controller | Tabela `chamados` no PostgreSQL via `ChamadoRepository` |
| Dados iniciais | 10 chamados no construtor do controller | 10 chamados em `db/init/02-data.sql`, executados na inicialização do banco |
| Acesso a dados | Streams sobre a lista | Consultas derivadas do Spring Data JPA (`findBy...`, `countByStatus`) |
| Entidade | Classe Java com campos públicos | `@Entity` com campos privados, `@Id`, `@GeneratedValue` e `@Enumerated(EnumType.STRING)` |
| Contrato da API | `Chamado` era devolvido diretamente | Controller devolve `ChamadoResponse` (DTO); `ChamadoCreate` continua como DTO de entrada |
| Geração de ID | `AtomicInteger` reiniciado a cada execução | `IDENTITY` do PostgreSQL, com a sequence ajustada para começar em 11 |
| Persistência após reinício | Não existia | Os dados permanecem no volume do PostgreSQL |
| PUT / DELETE | Não existiam | `PUT /chamados/{id}` (200) e `DELETE /chamados/{id}` (204), com 404 para ID inexistente |

## Como executar

### Opção recomendada: Docker Compose (API + PostgreSQL já populado)

Pré-requisito: Docker com o plugin Compose.

```bash
docker compose up --build
```

- Banco: `postgres:16`, banco/usuário/senha `chamados`, porta `5432`.
- API: `http://localhost:8080`.
- Na **primeira** inicialização do volume, os arquivos `db/init/01-schema.sql` e `db/init/02-data.sql` são executados automaticamente pelo entrypoint oficial do PostgreSQL. O banco já nasce com os 10 chamados de teste.
- A aplicação usa `spring.jpa.hibernate.ddl-auto=validate`: ela **não cria** tabela nem insere dados; apenas valida o schema existente.

Comandos úteis:

```bash
# Reiniciar somente a API (o banco e os dados permanecem)
docker compose restart app

# Restaurar o cenário inicial de teste (apaga o volume e roda os scripts init de novo)
docker compose down -v
docker compose up --build
```

> Os scripts em `db/init/` só são executados quando o volume do banco está vazio. por isso `down -v` é necessário para repovoar os 10 chamados iniciais.

### Opção local: API no Maven, banco no Compose

Se quiser rodar a aplicação pela IDE ou pelo Maven, suba apenas o banco:

```bash
docker compose up -d db
./mvnw spring-boot:run
```

A aplicação usa por padrão `jdbc:postgresql://localhost:5432/chamados`, usuário `chamados` e senha `chamados`. Esses valores podem ser sobrescritos pelas variáveis `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`.

Para criar o schema e os dados em um PostgreSQL instalado manualmente, execute os dois arquivos de `db/init/` na ordem.

## Endpoints

| Método | Caminho | Descrição | Respostas |
|---|---|---|---|
| GET | `/chamados` | Lista todos os chamados, ordenados por ID | 200 |
| GET | `/chamados/{id}` | Consulta um chamado pelo ID | 200, 404 |
| GET | `/chamados/setor?nome=financeiro` | Filtra por setor, ignorando maiúsculas/minúsculas | 200 (lista, possivelmente vazia) |
| GET | `/chamados/prioridade?nivel=alta` | Filtra por prioridade, ignorando maiúsculas/minúsculas | 200, 400 (prioridade inexistente) |
| GET | `/chamados/busca?texto=impressora` | Busca chamados cujo título contém o texto, ignorando maiúsculas/minúsculas | 200 |
| GET | `/chamados/criticos` | Lista chamados com prioridade ALTA e status diferente de RESOLVIDO | 200 |
| GET | `/chamados/resumo` | Quantidades por status e total | 200 |
| POST | `/chamados` | Cadastra um novo chamado | 201 |
| PUT | `/chamados/{id}` | Atualiza os dados de um chamado existente | 200, 404 |
| DELETE | `/chamados/{id}` | Exclui um chamado | 204, 404 |


Exemplo de corpo para o `POST` (o `PUT` usa o mesmo formato):

```json
{
  "titulo": "Servidor de arquivos fora do ar",
  "solicitante": "Jaiana Santana",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

O campo `status` é opcional; se omitido, o chamado é criado como `ABERTO`. O `id` é gerado pelo banco e não deve ser enviado.

Exemplo de resposta do `/resumo` (a chave do total continua sendo `total`, como no Trabalho 01):

```json
{
  "abertos": 4,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 10
}
```

## Testes e evidências

- **[`docs/TESTES-JPA.md`](docs/TESTES-JPA.md)** — 23 requisições com requisição, código HTTP, resposta JSON e explicação, incluindo a verificação após reiniciar a aplicação e a prova de que o `PUT` não cria um novo registro (teste 18).
- **[`docs/requisicoes-jpa.http`](docs/requisicoes-jpa.http)** — mesma sequência para a extensão REST Client do VS Code.
- **[`CHAMADOS-JPA.postman_collection.json`](CHAMADOS-JPA.postman_collection.json)** — coleção Postman atualizada.
- **`ChamadoControllerJpaTest`** — teste automatizado com H2 que cobre os status 200/201/404/400 e a chave `total`.

Execução dos testes automatizados:

```bash
./mvnw test
```

Os arquivos de teste do Trabalho 01 (`docs/TESTES.md`, `docs/requisicoes.http` e `CHAMADOS.postman_collection.json`) foram mantidos sem alteração.

## Análise técnica

### 1. Alterações realizadas em relação ao Trabalho 01

A principal mudança foi trocar a lista em memória por um repositório JPA. No Trabalho 01, o próprio `ChamadoController` guardava `List<Chamado>` e um `AtomicInteger`, criava os 10 chamados no construtor e filtrava com `stream()`. Agora o controller recebe `ChamadoRepository` por injeção de construtor e delega a ele listagem, buscas e contagens.

A entidade `Chamado` passou a ser mapeada com `@Entity`/`@Table`, `@Id`/`@GeneratedValue` e `@Enumerated(EnumType.STRING)`. Foram adicionados os DTOs `ChamadoCreate` (entrada) e `ChamadoResponse` (saída), de modo que a classe persistente não é mais exposta diretamente na resposta. O `pom.xml` ganhou `spring-boot-starter-data-jpa`, o driver PostgreSQL e, apenas para testes, o H2. Também foi removida a configuração do compilador que forçava Java 8, incompatível com os `records` usados no projeto.

### 2. Como o Spring Data JPA e o Repository substituíram o armazenamento em memória

O `ChamadoRepository` estende `JpaRepository<Chamado, Integer>`. Com isso, o Spring cria automaticamente a implementação do repositório e fornece `save`, `findById`, `existsById`, `deleteById` e `count`. Métodos como `findBySetorIgnoreCaseOrderByIdAsc`, `findByTituloContainingIgnoreCaseOrderByIdAsc` e `findByPrioridadeAndStatusNotOrderByIdAsc` são **consultas derivadas**: o Spring Data JPA interpreta o nome do método e gera a consulta JPQL correspondente.

Antes, cada requisição percorria a `ArrayList` na JVM. Agora, cada requisição gera uma consulta SQL enviada ao PostgreSQL pelo Hibernate. O controller continua com a mesma responsabilidade de interpretar parâmetros e escolher statuses HTTP, mas não guarda mais nenhum dado: ele apenas chama o repositório e converte entidades em DTOs.

### 3. Como funciona a persistência dos chamados no PostgreSQL

O schema e os dados iniciais são de responsabilidade dos scripts em `db/init/`, montados em `/docker-entrypoint-initdb.d`. O entrypoint da imagem `postgres` executa esses scripts somente na primeira inicialização do volume. Por isso, um `docker compose restart app` mantém os dados, enquanto `docker compose down -v` os apaga e recarrega o cenário de teste.

A tabela usa `id INTEGER GENERATED BY DEFAULT AS IDENTITY`. Como os 10 inserts iniciais informam o ID explicitamente, o script `02-data.sql` chama `setval(pg_get_serial_sequence('chamados', 'id'), MAX(id))` para ajustar a sequence. Assim, o primeiro `POST` recebe o ID 11, sem conflito com os registros inseridos pelo SQL.

A aplicação configura `spring.jpa.hibernate.ddl-auto=validate`: o Hibernate apenas confere se a tabela e as colunas esperadas pela entidade existem. Ele não cria nem altera o schema, que permanece sob controle dos scripts SQL.

### 4. Diferença entre entidade JPA e DTO

A entidade `Chamado` representa uma linha da tabela `chamados`. Ela pertence à camada de persistência, tem identificador gerado pelo banco, é gerenciada pelo `EntityManager` e pode sofrer alterações que são sincronizadas com o banco. Seus campos são privados e ela tem um construtor sem argumentos `protected`, exigido pelo JPA.

Os DTOs pertencem à camada de API:

- `ChamadoCreate` recebe o corpo do `POST` e do `PUT` e não contém `id`;
- `ChamadoResponse` devolve `id, titulo, solicitante, setor, prioridade, status` ao cliente;
- `ChamadoResumo` devolve as contagens do `/resumo`.

Separar entidade e DTO evita expor detalhes de persistência, impede que o cliente altere o identificador e permite que o contrato JSON evolua sem mexer no mapeamento do banco.

### 5. Atualização e exclusão

`PUT /chamados/{id}` faz `repository.findById(id)`, altera os campos da entidade existente e chama `repository.save(...)`; como a entidade já tem ID, o `save` atualiza a linha, sem criar outro registro. Retorna 200 com `ChamadoResponse`, ou 404 se o ID não existir. Se `status` for omitido no corpo, o status atual é mantido. O `PUT` substitui o chamado inteiro: o corpo deve trazer todos os campos (`titulo`, `solicitante`, `setor`, `prioridade`), porque um campo ausente é gravado como `null`. A prova de que nenhum registro novo é criado está no teste 18 de `docs/TESTES-JPA.md`, em que o `/resumo` continua com `total` 11 após a atualização, e no teste automatizado `atualizacaoModificaRegistroExistenteSemCriarOutro`.

`DELETE /chamados/{id}` confere `repository.existsById(id)` e remove com `repository.deleteById(id)`, retornando 204, ou 404 para ID inexistente.

### 6. Códigos HTTP e regras mantidas

- Consulta ou atualização realizada: **200**.
- Chamado cadastrado: **201**.
- Chamado excluído: **204**.
- Chamado/ID inexistente em consulta, atualização ou exclusão: **404**.
- Prioridade inválida no filtro: **400**, com a mensagem `Prioridade inválida: <valor>`.
- Filtros e buscas sem resultado: **200** com `[]`, e não 404.
- ID não numérico em `/chamados/{id}`: **400**, pela conversão automática do Spring.

`spring.web.error.include-message=always` continua ativo para que as mensagens de erro apareçam no corpo JSON.

### 7. Decisões de projeto

- **Ordenação explícita:** todas as consultas usam `OrderByIdAsc`, porque o JPA não garante ordem para `findAll()` sem `ORDER BY`. Isso mantém as evidências determinísticas.
- **Case-insensitive no banco:** os filtros de setor e título usam `IgnoreCase`, preservando o comportamento do Trabalho 01. A busca continua por "contém", não por igualdade.
- **Diferente de RESOLVIDO em `/criticos`:** `StatusNot(RESOLVIDO)` inclui `ABERTO` e `EM_ANDAMENTO`, mantendo a regra original.
- **Status padrão `ABERTO`:** evita que um chamado cadastrado sem status apareça indevidamente em `/criticos` e mantém a soma do `/resumo` consistente.
- **Enums como texto:** `@Enumerated(EnumType.STRING)` grava `ALTA`, `ABERTO`, etc., no banco, facilitando a leitura dos dados e casando com o JSON.
- **Fonte única do seed:** os 10 chamados iniciais existem apenas no SQL do Docker. A aplicação não insere dados, para que o banco realmente chegue populado aos testes.
- **Testes isolados:** o `contextLoads` e o novo teste de controller usam H2 em memória, com schema gerado pelo Hibernate (`create-drop`). Assim, `./mvnw test` funciona sem depender do container PostgreSQL.

## Estrutura principal

```
src/main/java/br/ufba/matc76/chamado/
├── ChamadoApplication.java
├── controller/ChamadoController.java
├── model/Chamado.java                  # entidade JPA
├── model/ChamadoCreate.java            # DTO de entrada
├── model/ChamadoResponse.java          # DTO de saída
├── model/ChamadoResumo.java            # DTO do /resumo
├── model/Prioridade.java
├── model/Status.java
└── repository/ChamadoRepository.java

db/init/01-schema.sql
db/init/02-data.sql
Dockerfile
docker-compose.yml
docs/TESTES-JPA.md
docs/requisicoes-jpa.http
CHAMADOS-JPA.postman_collection.json
```

## Limitações conhecidas

- **Acentos:** os filtros e a busca ignoram maiúsculas/minúsculas, mas não acentos; `?texto=funcionario` não encontra "funcionário".
- **Enums no `POST`:** `prioridade` e `status` devem ser enviados em maiúsculas (`"ALTA"`, `"ABERTO"`). No filtro de prioridade, o texto é convertido para maiúsculas pelo controller.
- **Validação de campos:** o `status` ausente recebe `ABERTO`; os demais campos seguem sem validação de Bean Validation, como no Trabalho 01.
- **Seed apenas no Docker:** se a aplicação for executada contra um PostgreSQL vazio sem aplicar `db/init/`, as rotas retornarão listas vazias até que dados sejam inseridos.
- **PUT sem atualização parcial:** campos omitidos no corpo do `PUT` são gravados como `null` (exceto `status`, que mantém o valor atual). Para atualizar só alguns campos, envie o objeto completo.
