# Projeto 2 — API REST e Aplicação Web

API REST e interface web para consultar e gerenciar os ataques cibernéticos importados pelo [Projeto 1 — CSV para Banco de Dados](https://github.com/joaogabriel2104/Projeto-1-CSV-para-Banco-de-Dados). Os dois projetos usam PostgreSQL e a tabela `ataques_ciberneticos`.

## Requisitos

- Java 25
- PostgreSQL iniciado com o banco `cyber_attacks` e os dados importados pelo Projeto 1
- Maven Wrapper incluído (`mvnw.cmd`), não é necessário instalar Maven

A configuração local padrão usa `localhost:5433`, banco `cyber_attacks`, usuário `postgres` e senha `host`. Para mudar os acessos, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` no ambiente. A API usa a porta `8080`.

## Executar os projetos integrados

1. Inicie o serviço PostgreSQL que contém os dados do Projeto 1.
2. No repositório do Projeto 1, entre na pasta `projeto1csv` e execute `./mvnw spring-boot:run` no Linux/macOS ou `.\mvnw.cmd spring-boot:run` no Windows. O importador lê o CSV e persiste os registros. Depois que a importação terminar, encerre o Projeto 1 com `Ctrl+C`, pois ele também usa a porta `8080`.
3. Neste repositório, entre em `api-ataques` e execute `.\mvnw.cmd clean test` no PowerShell. Para iniciar a API e a interface, execute `.\mvnw.cmd spring-boot:run`.
4. Abra `http://localhost:8080/` para usar a interface.

O Projeto 2 não apaga nem recria a tabela de ataques: ele consulta a tabela preenchida pelo Projeto 1 e mantém suas exclusões lógicas em `api_ataques_exclusoes`.

## Testes

A partir de `api-ataques`:

```powershell
.\mvnw.cmd clean test
```

Os testes de integração usam o PostgreSQL configurado em `application.yaml` e verificam inicialização, autenticação/autorização, CRUD com exclusão lógica, filtros combinados, paginação, estatísticas, OpenAPI e relatório CSV assíncrono. Os dados criados nos testes são revertidos ao final de cada teste.

## API e documentação OpenAPI

- Interface Swagger: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

A API usa HTTP Basic. Credenciais locais padrão:

- Leitor: `leitor` / `leitura123` — consultas e interface
- Administrador: `admin` / `admin123` — criar, alterar e excluir logicamente

Os usuários podem ser substituídos por `API_READ_USERNAME`, `API_READ_PASSWORD`, `API_ADMIN_USERNAME` e `API_ADMIN_PASSWORD`.

### Endpoints principais

| Método | Caminho | Acesso | Resultado |
| --- | --- | --- | --- |
| `GET` | `/api/ataques` | Leitor ou admin | Lista paginada, aceita filtros |
| `GET` | `/api/ataques/{id}` | Leitor ou admin | Busca um registro |
| `POST` | `/api/ataques` | Admin | Cria um registro; retorna `201` |
| `PUT` | `/api/ataques/{id}` | Admin | Atualiza um registro |
| `DELETE` | `/api/ataques/{id}` | Admin | Exclusão lógica; retorna `204` |
| `GET` | `/api/ataques/estatisticas/tipos` | Leitor ou admin | Total por tipo de ataque |
| `GET` | `/api/ataques/relatorios/por-tipo` | Leitor ou admin | Gera CSV de forma assíncrona |

Filtros opcionais combináveis: `attackType`, `protocol`, `severityLevel`, `actionTaken`, `sourceIpAddress`, `destinationIpAddress`, `minAnomalyScore`, `maxAnomalyScore`, `timestampFrom`, `timestampTo`. Paginação usa `page` (inicia em 0) e `size`.

Exemplo: `GET /api/ataques?attackType=Malware&severityLevel=High&page=0&size=10`.

Para testar no PowerShell com o leitor:

```powershell
$credencial = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes('leitor:leitura123'))
Invoke-RestMethod -Uri 'http://localhost:8080/api/ataques?page=0&size=2' -Headers @{ Authorization = "Basic $credencial" }
```

## Demonstração

Siga o roteiro em [`api-ataques/docs/roteiro-demonstracao.md`](api-ataques/docs/roteiro-demonstracao.md). Ele cobre a integração entre os projetos, chamadas da API, autenticação, interface e evidências do importador do Projeto 1.


## Evidências

- [Interface com filtros e registros](api-ataques/docs/evidencias/interface-filtros.png)
- [Estatísticas da API em JSON](api-ataques/docs/evidencias/estatisticas-api.png)
- [Execução dos testes de integração](api-ataques/docs/evidencias/testes-integracao.png)
