# nassauTickets (UniNassauCare)

Sistema acadêmico de controle de atendimento por senhas para um laboratório de análises clínicas, desenvolvido para a disciplina de Web Coding da UNINASSAU. O sistema organiza a emissão, chamada e acompanhamento de senhas sem identificar clientes no totem ou no painel público.

## Objetivo

Oferecer um fluxo simples para clientes anônimos emitirem senhas, atendentes chamarem e registrarem atendimentos, e gestores manterem cadastros e consultarem relatórios.

## Tecnologias

- Frontend: React 19, Vite, Tailwind CSS 4 e three.js.
- Backend: Java 21, Spring Boot 4 e Spring Data JPA.
- Banco de dados: MySQL 8.0, executado por Docker Compose.

Java 21 com Spring Boot fornece uma base tipada e estruturada para a API, integração com persistência relacional por Spring Data JPA e controle transacional necessário para atualizações concorrentes da fila. A escolha também mantém o backend no ecossistema Java usado no projeto acadêmico.

## Arquitetura

```text
Cliente / Atendente / Gestor
            |
            v
Frontend React --- API REST (Spring Boot) --- MySQL
      |                    |
      +-- painel público   +-- regras, autenticação e relatórios
          e totem
```

## Estrutura de pastas

```text
.
├── backend/                 # API Java e configuração do MySQL
├── docs/
│   ├── branding/
│   ├── mer/
│   ├── mockups/
│   ├── models/uml/
│   └── requirements/
├── frontend/                # Aplicação React
├── .gitignore
├── LICENSE
└── README.md
```

## Configuração e execução

Requisitos: JDK 21, Node.js/npm e Docker com Docker Compose.

O backend lê as variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` para a conexão com o banco, e `EXPEDIENTE_INICIO` e `EXPEDIENTE_FIM` para o horário de funcionamento. O expediente padrão é `07:00`–`17:00`. Para demonstrações, é possível configurar a abertura fora desse horário.

1. Inicie o MySQL a partir da pasta `backend`:

   ```bash
   cd backend
   docker compose up -d
   ```

2. Em outro terminal, inicie a API. No Linux/macOS:

   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

   No Windows, use `mvnw.cmd spring-boot:run` dentro de `backend`.

3. Inicie o frontend:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Páginas e acessos de demonstração

As páginas são acessadas por rotas hash: `#/` (landing), `#/totem`, `#/painel`, `#/login`, `#/atendente` e `#/gestor`.

| Perfil | Usuário | Senha |
|---|---|---|
| Gestor | `gestor` | `gestor123` |
| Atendente | `atendente` | `atendente123` |

Os guichês 1, 2 e 3 são criados automaticamente.

## Demonstração

Fora do horário de 7h às 17h o totem e as chamadas ficam bloqueados. Para demonstrar a qualquer hora, abra o expediente ao subir a API:

```bash
# Linux/macOS
EXPEDIENTE_INICIO=00:00 EXPEDIENTE_FIM=23:59 ./mvnw spring-boot:run
```

```powershell
# Windows PowerShell
$env:EXPEDIENTE_INICIO="00:00"; $env:EXPEDIENTE_FIM="23:59"; .\mvnw.cmd spring-boot:run
```

Roteiro sugerido:

1. Abra o painel (`#/painel`) numa janela separada e clique em **Ativar som** (o navegador só libera áudio após um clique).
2. No totem (`#/totem`), emita senhas de tipos diferentes.
3. Entre como `atendente`, escolha o guichê e use **Chamar próxima**, **Chamar novamente**, **Iniciar** e **Finalizar**. O painel anuncia a senha e, na segunda chamada, "Última chamada".
4. Entre como `gestor`, abra **Relatórios** e use **Gerar dia simulado** num dia passado para ter dados de relatório com os tempos médios da especificação.
5. Pare o backend: o painel continua exibindo as últimas chamadas com o aviso "Sem conexão com o servidor" e o totem orienta procurar a recepção.

Quem já tinha o banco criado com o schema antigo precisa recriá-lo (`docker compose down -v` e `docker compose up -d` dentro de `backend`), pois `atendente.senha_acesso` passou a guardar o hash da senha.

## Testes realizados

- Teste automatizado da regra de prioridade e da numeração (`./mvnw test`).
- Fluxo completo pela API: emissão, ordem SP → SE → SP → SE → SG → SG, chamada novamente, não comparecimento após duas chamadas, início e fim de atendimento, fila vazia e respostas 401/403/409.
- Concorrência: dois atendentes chamando ao mesmo tempo 20 vezes, sem nenhuma senha repetida.
- Simulação de um dia com 120 senhas: tempos médios de SP 15,3 min, SG 4,7 min e SE 1,1 min.
- Telas do totem, painel, atendente e gestor nos temas claro e escuro, e comportamento do painel e do totem com o backend desligado.

## Funcionalidades

- Emissão anônima de senhas SP (prioritária), SG (geral) e SE (retirada de exames).
- Painel público com as cinco últimas chamadas e anúncio por `speechSynthesis`.
- Operações do atendente para chamar, chamar novamente, iniciar e finalizar atendimento.
- Cadastros de atendentes e guichês, relatórios diários/mensais e simulação de um dia para o gestor.
- Resumo de desempenho por tipo de senha e produtividade por atendente.

## Regras de negócio resumidas

A prioridade alterna entre SP e uma senha SE ou SG: `[SP] → [SE|SG] → [SP] → [SE|SG]`. Qualquer guichê atende qualquer tipo. Duas chamadas sem comparecimento registram `NAO_COMPARECEU`; no encerramento, senhas ainda na fila são descartadas e atendimentos em curso são finalizados pelo atendente. Consulte [Requisitos](docs/requirements/requisitos.md), [Casos de uso](docs/requirements/casos-de-uso.md), [Contrato da API](docs/requirements/api.md), [Diagramas UML](docs/models/uml/diagramas.md), [MER](docs/mer/mer.md), [Identidade visual](docs/branding/identidade.md) e [Telas](docs/mockups/telas.md).

## Branches

- `main`: versão estável.
- `dev`: desenvolvimento.
- Branches de trabalho por integrante são integradas na `dev`, e a `dev` é mesclada na `main`.

## Membros

| Nome | Matrícula | Papel |
|---|---|---|
| Ramon Monteiro Neto Filho | 01908981 | Scrum Master |
| Edson Rafael da Silva Filho | 01180144 | Testador |
| Cauã Moura Costa | 01888216 | Desenvolvedor |
| Pedro Henrique Barbosa Cabral | 01885327 | Documentador |
| Daniel Tavares de Oliveira Souza | 01889356 | Desenvolvedor |
| Filipe Augusto Galdino dos Santos | 01909125 | Testador |

## Licença

Distribuído sob a licença MIT. Consulte [LICENSE](LICENSE).
