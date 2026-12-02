# Casos de uso

## Atores

| Ator | Descrição |
|---|---|
| AC — Cliente anônimo | Emite senha no totem e acompanha as chamadas no painel público. |
| AA — Atendente | Autentica-se e opera as chamadas e os atendimentos em um guichê. |
| Gestor | Autentica-se, pode atender, mantém cadastros e consulta relatórios. |
| AS — Sistema | Controla fila, estados, expediente, painel e registros de auditoria. |

## Casos de uso e fluxos

### Emitir senha

**Ator:** AC. **Pré-condição:** expediente aberto.

- **Principal:** AC escolhe SP, SG ou SE no totem; AS gera o número diário, registra a emissão e coloca a senha em `AGUARDANDO`; o totem mostra o número.
- **Alternativo:** expediente fechado: AS informa que a emissão não está disponível. Falha da API: o totem mostra uma mensagem clara e permanece utilizável.

### Acompanhar painel

**Ator:** AC.

- **Principal:** AC consulta o painel; AS apresenta as cinco últimas chamadas, sem revelar a próxima senha, e anuncia chamadas por áudio.
- **Alternativo:** segunda chamada: o áudio é precedido por “Última chamada”. Falha do backend: o painel mantém as chamadas já conhecidas e exibe aviso.

### Autenticar

**Atores:** AA, Gestor.

- **Principal:** ator informa login e senha; AS valida as credenciais e concede acesso conforme o perfil.
- **Alternativo:** credenciais inválidas: AS informa que a autenticação falhou, sem abrir a área protegida.

### Chamar próxima

**Atores:** AA, Gestor. **Pré-condições:** usuário autenticado, guichê selecionado e expediente aberto.

- **Principal:** ator solicita a próxima senha; AS escolhe uma senha `AGUARDANDO` conforme a alternância de tipos, registra chamada, guichê e atendente e atualiza o painel.
- **Alternativos:** fila vazia: informa que não há senha aguardando. Chamada anterior ainda sem segunda chamada ou atendimento em curso: solicita concluir a ação pendente. Se a senha anterior já recebeu duas chamadas sem comparecimento, registra `NAO_COMPARECEU` e tenta chamar a próxima. Conflito concorrente: AS seleciona outra senha disponível ou informa que não há senha.

### Chamar novamente

**Atores:** AA, Gestor. **Pré-condição:** senha atual está em `CHAMADA`.

- **Principal:** ator solicita nova chamada; AS registra a segunda chamada e atualiza o painel com o áudio “Última chamada”.
- **Alternativo:** não há senha em `CHAMADA`: AS informa que a operação não é válida para o estado atual.

### Iniciar atendimento

**Atores:** AA, Gestor. **Pré-condição:** senha atual está em `CHAMADA` ou `CHAMADA_NOVAMENTE`.

- **Principal:** ator confirma o início; AS muda o estado para `EM_ATENDIMENTO` e registra o horário de início.
- **Alternativo:** estado incompatível: AS informa que o atendimento não pode ser iniciado.

### Finalizar atendimento

**Atores:** AA, Gestor. **Pré-condição:** atendimento em `EM_ATENDIMENTO`.

- **Principal:** ator finaliza; AS registra o horário de fim e muda a senha para `ATENDIDA`.
- **Alternativo:** não há atendimento em curso: AS informa que a operação não é válida.

### Registrar não comparecimento

**Ator principal:** AS; **ator operacional:** AA ou Gestor ao solicitar a próxima senha.

- **Principal:** depois da segunda chamada sem início do atendimento, AA/Gestor solicita outra senha; AS registra a anterior como `NAO_COMPARECEU` e prossegue com a fila.
- **Alternativo:** estado ainda não é `CHAMADA_NOVAMENTE`: AS não registra ausência e informa o estado incompatível.

### Gerar relatórios

**Ator:** Gestor.

- **Principal:** gestor escolhe dia ou mês; AS apresenta totais emitidos e atendidos, totais por tipo, detalhes, tempos médios, comparação com metas, produtividade e auditoria.
- **Alternativo:** período sem dados: apresenta totais vazios/zerados. Parâmetros inválidos: informa o erro sem gerar relatório.
- **Variação — simulação:** gestor solicita a simulação de um dia; AS gera registros para uso nos relatórios.

### Manter cadastros

**Ator:** Gestor.

- **Principal:** gestor consulta, cria, atualiza ou remove cadastro de atendente ou guichê; AS valida e persiste a alteração.
- **Alternativo:** dados inválidos ou cadastro inexistente: AS informa a falha e não confirma a alteração.

### Encerrar expediente

**Ator principal:** AS; **ator operacional:** AA.

- **Principal:** ao atingir o fim do expediente, AS encerra novas emissões e descarta senhas ainda aguardando. AA finaliza os atendimentos em curso.
- **Alternativo:** atendimento segue em curso: permanece sob responsabilidade do atendente até ser finalizado; não é descartado como senha aguardando.
