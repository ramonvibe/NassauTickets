# Contrato da API — nassauTickets

Base: `http://localhost:8080/api` (o Vite repassa `/api` para essa porta).
Corpo e respostas em JSON. Erros usam o corpo padrão do Spring com o campo `message` (ativado por `spring.web.error.include-message=always`).

## Tipos e estados

- Tipos de senha (`tipo`): `SP` (prioritária), `SG` (geral), `SE` (retirada de exames).
- Estados (`estado`): `EMITIDA`, `AGUARDANDO`, `CHAMADA`, `CHAMADA_NOVAMENTE`, `EM_ATENDIMENTO`, `ATENDIDA`, `NAO_COMPARECEU`, `DESCARTADA`.
  - `EMITIDA → AGUARDANDO` acontece na emissão, na mesma transação.
  - `AGUARDANDO → CHAMADA → (CHAMADA_NOVAMENTE) → EM_ATENDIMENTO → ATENDIDA`.
  - `CHAMADA_NOVAMENTE → NAO_COMPARECEU` quando o atendente chama a próxima sem iniciar o atendimento (duas chamadas sem resposta).
  - `AGUARDANDO → DESCARTADA` no fim do expediente (17h).
- Numeração: `YYMMDD-PPSQ`, ex.: `261202-SP001`. `SQ` reinicia por dia e por tipo.

## Autenticação

Cabeçalho `Authorization: Bearer <token>`. Perfis: `ATENDENTE` e `GESTOR` (o gestor também atende).

| Método | Rota | Acesso | Corpo / resposta |
|---|---|---|---|
| POST | `/auth/login` | público | `{login, senha}` → `{token, login, nome, perfil}`; 401 se inválido |
| POST | `/auth/logout` | logado | 204 |

## Totem (cliente anônimo)

| Método | Rota | Acesso | Corpo / resposta |
|---|---|---|---|
| POST | `/totem/senhas` | público | `{tipo}` → `201 {numeroSenha, tipo, estado, dataHoraEmissao}`; 409 fora do expediente |

## Painel e fila

| Método | Rota | Acesso | Resposta |
|---|---|---|---|
| GET | `/painel` | público | as 5 últimas senhas chamadas (uma linha por senha, com a chamada mais recente), da mais nova para a mais antiga: `[{idChamada, numeroSenha, tipo, numeroGuiche, numeroChamada, dataHora}]`. `numeroChamada = 2` significa "Última chamada". A próxima senha nunca aparece. |
| GET | `/fila/resumo` | público | `{SP, SG, SE, total}` (senhas `AGUARDANDO`) |
| GET | `/expediente` | público | `{aberto, inicio, fim}` (ex.: `"07:00"`, `"17:00"`) |
| GET | `/health` | público | texto |

## Atendimento (atendente logado)

O atendimento atual é a senha em `CHAMADA`, `CHAMADA_NOVAMENTE` ou `EM_ATENDIMENTO` da última chamada feita pelo atendente logado.
Resposta padrão `Atual`: `{numeroSenha, tipo, estado, numeroGuiche, numeroChamada, dataHoraEmissao, dataHoraChamada}`.

| Método | Rota | Corpo | Resposta / regras |
|---|---|---|---|
| GET | `/atendimento/atual` | — | `Atual` ou 204 |
| POST | `/atendimento/chamar-proxima` | `{numeroGuiche}` | `Atual`. 204 se a fila estiver vazia. 409 fora do expediente, se o atual estiver `CHAMADA` (chame novamente primeiro) ou `EM_ATENDIMENTO` (finalize primeiro). Se o atual estiver `CHAMADA_NOVAMENTE`, ele vira `NAO_COMPARECEU` e a próxima é chamada. |
| POST | `/atendimento/chamar-novamente` | — | `Atual` com `numeroChamada = 2`. 409 se não estiver `CHAMADA`. |
| POST | `/atendimento/iniciar` | — | `Atual` em `EM_ATENDIMENTO`. 409 se não estiver `CHAMADA`/`CHAMADA_NOVAMENTE`. |
| POST | `/atendimento/finalizar` | — | `Atual` em `ATENDIDA`. 409 se não estiver `EM_ATENDIMENTO`. |

Regra de prioridade `[SP] → [SE|SG] → [SP] → [SE|SG]`: olha o tipo da última senha chamada no dia (primeira chamada). Se foi `SP`, a ordem é `SE`, `SG`, `SP`; senão, `SP`, `SE`, `SG`. Dentro do tipo, a mais antiga primeiro.
Concorrência: a escolha usa `SELECT … FOR UPDATE SKIP LOCKED`, então dois atendentes nunca recebem a mesma senha.

## Gestor

| Método | Rota | Acesso | Corpo / resposta |
|---|---|---|---|
| GET | `/guiches` | logado | `[{numeroGuiche, descricao}]` |
| POST/PUT/DELETE | `/guiches`, `/guiches/{numero}` | gestor | cadastro de guichês |
| GET | `/atendentes` | gestor | `[{login, nome, perfil}]` (nunca devolve a senha) |
| POST/PUT/DELETE | `/atendentes`, `/atendentes/{login}` | gestor | `{login, nome, perfil, senha}`; a senha é gravada com BCrypt |
| GET | `/relatorios?periodo=dia&data=2026-12-02` ou `?periodo=mes&mes=2026-12` | gestor | ver abaixo |
| POST | `/simulacao?data=2026-12-01&quantidade=120` | gestor | gera um dia simulado com os tempos médios da especificação e cerca de 5% de não comparecimento; devolve `{geradas}` |

Resposta de `/relatorios`:

```json
{
  "periodo": "dia", "inicio": "2026-12-02", "fim": "2026-12-02",
  "emitidas": 0, "atendidas": 0,
  "emitidasPorTipo": {"SP": 0, "SG": 0, "SE": 0},
  "atendidasPorTipo": {"SP": 0, "SG": 0, "SE": 0},
  "tempoMedioMinutos": {"SP": 0.0, "SG": 0.0, "SE": 0.0, "geral": 0.0},
  "porAtendente": [{"login": "", "nome": "", "atendidas": 0, "tempoMedioMinutos": 0.0}],
  "detalhado": [{"numeroSenha": "", "tipo": "SP", "estado": "", "dataHoraEmissao": "", "dataHoraAtendimento": null, "numeroGuiche": null}],
  "auditoria": [{"atendente": "", "numeroGuiche": 0, "numeroSenha": "", "primeiraChamada": "", "segundaChamada": null, "inicioAtendimento": null, "fimAtendimento": null}]
}
```

Datas e horas no formato ISO local (`2026-12-02T08:15:00`).
