# Requisitos do nassauTickets

## Requisitos funcionais

| ID | Requisito |
|---|---|
| RF01 | O sistema deve permitir que o cliente anônimo emita no totem uma senha SP, SG ou SE durante o expediente. |
| RF02 | O sistema deve gerar número no formato `YYMMDD-PPSQ`, com sequência por tipo reiniciada diariamente. |
| RF03 | O sistema deve exibir no painel as cinco chamadas mais recentes, sem exibir a próxima senha antes da chamada. |
| RF04 | O painel deve anunciar chamadas usando `speechSynthesis`; a segunda chamada deve ser precedida pelo áudio “Última chamada”. |
| RF05 | O sistema deve autenticar atendentes e gestores; o gestor também pode atender. |
| RF06 | O atendente deve poder chamar a próxima senha, chamar novamente, iniciar e finalizar um atendimento. |
| RF07 | O sistema deve registrar duas chamadas sem comparecimento como `NAO_COMPARECEU`. |
| RF08 | O sistema deve permitir que o gestor mantenha cadastros de atendentes e guichês. |
| RF09 | O sistema deve fornecer relatórios diários e mensais com totais emitidos/atendidos, totais por tipo, detalhes, tempos médios e auditoria das chamadas e atendimentos. |
| RF10 | O relatório detalhado deve apresentar número, tipo, emissão, atendimento e guichê; dados de atendimento e guichê ficam em branco quando não atendida. |
| RF11 | O gestor deve poder solicitar a simulação de um dia para geração de dados de relatório. |
| RF12 | Os relatórios devem apresentar tempo médio por tipo comparado à meta e produtividade por atendente. |
| RF13 | Ao encerrar o expediente, o sistema deve descartar as senhas ainda aguardando; atendimentos em curso são finalizados pelo atendente. |

## Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 — Segurança | A autenticação é restrita a atendentes e gestores; senhas de acesso devem ser armazenadas com hash BCrypt. O totem e o painel são públicos. |
| RNF02 — Disponibilidade | Falhas ou indisponibilidade da API devem ser comunicadas de forma clara nas interfaces, sem interromper a aplicação. O painel mantém visíveis as últimas chamadas disponíveis e apresenta um aviso. |
| RNF03 — Auditoria | O sistema deve permitir rastrear atendente, guichê, senha, primeira e segunda chamada, início e fim do atendimento. |
| RNF04 — Desempenho | O sistema deve calcular e apresentar tempos médios por tipo, compará-los às metas e apresentar produtividade por atendente. |
| RNF05 — Concorrência | Chamadas simultâneas não podem atribuir a mesma senha a mais de um atendente. A escolha da próxima senha usa `SELECT ... FOR UPDATE SKIP LOCKED`; a emissão também deve ser protegida contra concorrência. |
| RNF06 — LGPD | O totem deve ser anônimo; o painel não deve mostrar nomes. O sistema não deve armazenar dados pessoais ou clínicos de clientes. |
| RNF07 — Acessibilidade | A interface deve considerar a Lei Brasileira de Inclusão (Lei 13.146/2015) e WCAG 2.1 nível AA. Cores que diferenciam tipos de senha devem ser acompanhadas de texto. |

## Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Os agentes são AS (sistema), AA (atendente) e AC (cliente anônimo no totem). |
| RN02 | Os tipos de senha são SP (prioritária), SG (geral) e SE (retirada de exames). |
| RN03 | As metas de atendimento são: SP, média de 15 minutos com variação de ±5; SG, média de 5 minutos com variação de ±3; SE, 95% em 1 minuto e 5% em 5 minutos. |
| RN04 | A ordem da fila alterna `[SP] → [SE|SG] → [SP] → [SE|SG]`: após uma SP, chamar SE se houver; caso contrário, SG. Depois, voltar a SP se houver. |
| RN05 | Qualquer guichê pode atender qualquer tipo de senha; dentro do tipo selecionado, atende-se primeiro a senha mais antiga. |
| RN06 | Duas chamadas sem comparecimento resultam no estado `NAO_COMPARECEU`. Aproximadamente 5% das senhas não são atendidas. |
| RN07 | O expediente padrão é das 07h às 17h. Ao final, senhas ainda na fila passam a `DESCARTADA`; atendimentos em curso são finalizados pelo atendente. |
| RN08 | O número da senha segue `YYMMDD-PPSQ`; a sequência `SQ` é independente por tipo e reinicia a cada dia. |
| RN09 | O painel mostra somente as cinco últimas chamadas, nunca a próxima senha. |
| RN10 | Os estados seguem `EMITIDA → AGUARDANDO → CHAMADA → CHAMADA_NOVAMENTE → EM_ATENDIMENTO → ATENDIDA`, com saídas para `NAO_COMPARECEU` e `DESCARTADA` conforme as regras. |
| RN11 | Somente atendentes e gestores fazem login; o perfil gestor pode manter cadastros e consultar relatórios, além de atender. |

## Estratégia de recuperação de falhas

- **Falha do backend:** manter no painel as últimas chamadas já recebidas e exibir um aviso de indisponibilidade. Totem e área do atendente devem exibir uma mensagem clara, sem quebrar a interface.
- **Concorrência na fila:** selecionar a senha com bloqueio `FOR UPDATE SKIP LOCKED`, evitando que atendentes concorrentes obtenham o mesmo registro. Proteger também a emissão para evitar sequências duplicadas.
- **Fim do expediente:** descartar as senhas que permanecerem aguardando; deixar o atendente finalizar normalmente os atendimentos já iniciados.
- **Falha durante a operação:** não apresentar confirmação de sucesso quando a operação não for concluída; informar a falha ao usuário para que ele possa verificar o estado antes de tentar novamente.
