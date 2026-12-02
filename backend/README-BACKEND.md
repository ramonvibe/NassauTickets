# Backend nassauTickets

## Requisitos
- JDK 21
- Docker (para o MySQL 8) ou um MySQL 8.0+ local

## Banco de dados
```bash
cd backend
docker compose up -d   # mysql:8.0, root/root, banco nassautickets, porta 3306
```
O schema `schema-nassautickets-atualizado.sql` é aplicado automaticamente na primeira subida do container
(volume vazio). Para recriar do zero: `docker compose down -v && docker compose up -d`.
A aplicação usa `ddl-auto=validate`: entidades e SQL precisam bater.

## Executar
```bash
./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
./mvnw test                 # testes unitários (não precisam de banco)
```
API em `http://localhost:8080/api`. Health check: `GET /api/health`.

## Variáveis de ambiente
| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/nassautickets` |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `root` |
| `EXPEDIENTE_INICIO` / `EXPEDIENTE_FIM` | `07:00` / `17:00` |

## Usuários criados na primeira execução
- `gestor` / `gestor123` (GESTOR)
- `atendente` / `atendente123` (ATENDENTE)
- Guichês 1, 2 e 3

## Endpoints
Ver o contrato em `docs/requirements/api.md`.

## Por que Java 21 + Spring Boot
- Tipagem forte: estados e tipos de senha são enums verificados pelo compilador.
- JPA e transações declarativas: a chamada da próxima senha usa `SELECT ... FOR UPDATE SKIP LOCKED`
  dentro de `@Transactional`, garantindo que dois atendentes nunca recebam a mesma senha.
- Ecossistema maduro e bem documentado (Spring Data, agendamento, BCrypt), adequado ao escopo acadêmico.

## Limitações conhecidas
- Tokens de login ficam em memória: somem ao reiniciar e não funcionam com mais de uma instância.
- O lock da emissão de senhas é local à JVM (uma instância só).
