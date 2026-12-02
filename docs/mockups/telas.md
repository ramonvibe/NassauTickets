# Telas

## Landing — `#/`

Apresenta o propósito do nassauTickets e direciona para totem, painel ou login.

```text
+--------------------------------------+
| nassauTickets            [Entrar]    |
| Controle de atendimento por senhas   |
| [Emitir senha]       [Ver painel]    |
+--------------------------------------+
```

## Totem — `#/totem`

Permite ao cliente anônimo escolher SP, SG ou SE e exibe a senha emitida. Não solicita nem mostra identificação pessoal.

```text
+--------------------------------------+
| Escolha o atendimento                |
| [SP Prioritária] [SG Geral] [SE Exame]|
|                                      |
| Sua senha: 261202-SP001              |
+--------------------------------------+
```

## Painel — `#/painel`

Exibe as cinco últimas chamadas, com número da senha, tipo e guichê; anuncia chamadas por áudio. Nunca mostra a próxima senha antes de ser chamada. Em falha do backend, mantém as chamadas conhecidas e apresenta um aviso.

```text
+--------------------------------------+
| Painel de atendimento                |
| Senha       Tipo       Guichê        |
| 261202-SP001 SP         1            |
| 261202-SE001 SE         2            |
| ... até cinco chamadas               |
+--------------------------------------+
```

## Login — `#/login`

Formulário de login e senha para atendente ou gestor.

```text
+--------------------------------------+
| Acesso à equipe                      |
| Login: [________________]            |
| Senha: [________________]            |
|              [Entrar]                |
+--------------------------------------+
```

## Atendente — `#/atendente`

Mostra o atendente autenticado, guichê, senha atual e ações para chamar próxima, chamar novamente, iniciar ou finalizar o atendimento.

```text
+--------------------------------------+
| Atendente              Guichê [1 v]  |
| Atual: 261202-SP001 - SP             |
| [Chamar próxima] [Chamar novamente]  |
| [Iniciar]          [Finalizar]       |
+--------------------------------------+
```

## Gestor — `#/gestor`

Oferece acesso a cadastros de atendentes e guichês, relatórios diários/mensais, simulação de um dia e visão de desempenho por tipo e atendente.

```text
+--------------------------------------+
| Gestão                               |
| [Atendentes] [Guichês] [Relatórios] |
| Período: [Dia v] [Data________]      |
| Emitidas | Atendidas | Tempos médios |
| Detalhamento e auditoria             |
+--------------------------------------+
```
