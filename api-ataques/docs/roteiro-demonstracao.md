# Roteiro de demonstração — Projeto 2

## Preparação

1. Inicie o PostgreSQL com o banco `cyber_attacks` e confirme que a tabela `ataques_ciberneticos` contém os registros importados pelo Projeto 1. O README e as capturas de tela do primeiro projeto estão no [repositório do Projeto 1](https://github.com/joaogabriel2104/Projeto-1-CSV-para-Banco-de-Dados).
2. Inicie a aplicação do Projeto 2 na pasta `api-ataques` com `.\mvnw.cmd spring-boot:run`.
3. Abra `http://localhost:8080/`. Entre como `leitor` / `leitura123` e mostre a listagem que vem do banco.

## Demonstração funcional

1. Filtre a listagem por tipo de ataque e severidade; explique que os filtros podem ser combinados e a tabela é paginada.
2. Abra `http://localhost:8080/swagger-ui.html`, expanda `GET /api/ataques/{id}` e `GET /api/ataques/estatisticas/tipos`; use **Authorize** com `leitor` / `leitura123` e execute a consulta.
3. Mostre que uma chamada sem login recebe `401` e que o perfil leitor não pode criar registro (resposta `403`).
4. Na interface, entre como `admin` / `admin123`, crie um registro usando os campos do formulário, localize-o e edite-o. Clique para excluir: a exclusão lógica o remove da listagem sem apagar a linha original de ataques.
5. Solicite o relatório CSV e mostre que a resposta é baixada pela interface/API.
6. Execute `.\mvnw.cmd clean test` e mostre `BUILD SUCCESS` e os resultados dos testes JUnit.

## Exemplos de requisição

O arquivo [`ataque-exemplo.json`](ataque-exemplo.json) contém um corpo de exemplo para `POST /api/ataques` ou `PUT /api/ataques/{id}`. Use o usuário administrador.

```powershell
$credencial = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes('admin:admin123'))
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/ataques' -Headers @{ Authorization = "Basic $credencial" } -ContentType 'application/json' -InFile '.\docs\ataque-exemplo.json'
```

## Códigos HTTP demonstráveis

- `200`: consulta ou atualização concluída.
- `201`: registro criado.
- `204`: exclusão lógica concluída.
- `400`: corpo ou parâmetros inválidos.
- `401`: autenticação ausente ou inválida.
- `403`: usuário autenticado sem permissão de administrador.
- `404`: registro inexistente ou excluído logicamente.

## Evidências salvas

- [Interface com filtros e registros](evidencias/interface-filtros.png)
- [Estatísticas da API em JSON](evidencias/estatisticas-api.png)
- [Execução dos testes de integração](evidencias/testes-integracao.png)
