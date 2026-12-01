# Backend NassauTickets

## Requisitos
- JDK 21
- MySQL 8.0+

## Banco de dados
O arquivo `schema-nassautickets-atualizado.sql` contém o schema compatível com as entidades. Ele mantém as tabelas do dump enviado e ajusta `atendimento.id_atendimento` para AUTO_INCREMENT e `data_hora_fim` para aceitar NULL enquanto o atendimento estiver em andamento. Faça backup antes de aplicar alterações em um banco que já contenha dados.

Se o banco já existe, não execute o script inteiro sem avaliar os dados: ele usa `CREATE TABLE IF NOT EXISTS` e não altera tabelas existentes. Nesse caso, aplique manualmente:

```sql
ALTER TABLE atendimento MODIFY id_atendimento INT NOT NULL AUTO_INCREMENT;
ALTER TABLE atendimento MODIFY data_hora_fim DATETIME NULL;
```

## Configuração
Configure as variáveis de ambiente `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. Padrões locais: `jdbc:mysql://localhost:3306/nassautickets`, usuário `root` e senha vazia. Não coloque credenciais reais no Git.

## Executar
Windows PowerShell, dentro de `backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

A API inicia em `http://localhost:8080`. Health check: `GET /api/health`.

## Endpoints iniciais
- `GET/POST /api/senhas`; `GET/PUT/DELETE /api/senhas/{numero}`
- `GET/POST /api/atendentes`; `GET/PUT/DELETE /api/atendentes/{login}`
- `GET/POST /api/guiches`; `GET/PUT/DELETE /api/guiches/{numero}`
- `GET/POST /api/chamadas`; `GET/DELETE /api/chamadas/{id}`
- `GET/POST /api/atendimentos`; `GET /api/atendimentos/{id}`; `PATCH /api/atendimentos/{id}/finalizar`

Os endpoints de criação de chamada e atendimento recebem os identificadores das entidades relacionadas, e o backend valida se elas existem.

## Observações
- O enum `TipoTicket` usa os valores existentes no projeto: `SPRIORITARIA`, `SGERAL`, `SEXAMES`.
- O enum `StatusTicket` usa `AGUARDANDO`, `CHAMADO`, `EM_ATENDIMENTO`, `ATENDIDO`, `CANCELADO`.
- Este é um backend inicial para o MVP acadêmico; autenticação/autorização real, validação mais abrangente, DTOs de resposta e testes de integração ainda precisam ser adicionados antes de qualquer uso real.
