# Diagramas UML

## Casos de uso

```mermaid
flowchart LR
    AC[AC - Cliente anônimo]
    AA[AA - Atendente]
    G[Gestor]
    AS[AS - Sistema]

    subgraph Sistema[nassauTickets]
        UC1((Emitir senha))
        UC2((Acompanhar painel))
        UC3((Autenticar))
        UC4((Chamar próxima))
        UC5((Chamar novamente))
        UC6((Iniciar atendimento))
        UC7((Finalizar atendimento))
        UC8((Registrar não comparecimento))
        UC9((Gerar relatórios))
        UC10((Manter cadastros))
        UC11((Encerrar expediente))
    end

    AC --> UC1
    AC --> UC2
    AA --> UC3
    G --> UC3
    AA --> UC4
    AA --> UC5
    AA --> UC6
    AA --> UC7
    G --> UC4
    G --> UC5
    G --> UC6
    G --> UC7
    G --> UC9
    G --> UC10
    AS --> UC1
    AS --> UC2
    AS --> UC4
    AS --> UC8
    AS --> UC11
    UC4 -. após duas chamadas sem comparecimento .-> UC8
```

## Máquina de estados da senha

```mermaid
stateDiagram-v2
    [*] --> EMITIDA
    EMITIDA --> AGUARDANDO: emissão confirmada
    AGUARDANDO --> CHAMADA: primeira chamada
    CHAMADA --> CHAMADA_NOVAMENTE: segunda chamada
    CHAMADA --> EM_ATENDIMENTO: início
    CHAMADA_NOVAMENTE --> EM_ATENDIMENTO: início
    CHAMADA_NOVAMENTE --> NAO_COMPARECEU: atendente chama próxima
    EM_ATENDIMENTO --> ATENDIDA: finalização
    AGUARDANDO --> DESCARTADA: fim do expediente
    ATENDIDA --> [*]
    NAO_COMPARECEU --> [*]
    DESCARTADA --> [*]
```

## Sequência — chamar próxima com dois atendentes concorrentes

```mermaid
sequenceDiagram
    actor AA1 as Atendente 1
    actor AA2 as Atendente 2
    participant API as AS / API
    participant DB as MySQL
    AA1->>API: Solicita próxima (guichê 1)
    AA2->>API: Solicita próxima (guichê 2)
    par Transação do atendente 1
        API->>DB: SELECT ... FOR UPDATE SKIP LOCKED
        DB-->>API: Senha A bloqueada para a transação 1
        API->>DB: Registra chamada da senha A
    and Transação do atendente 2
        API->>DB: SELECT ... FOR UPDATE SKIP LOCKED
        DB-->>API: Ignora senha A bloqueada; retorna senha B
        API->>DB: Registra chamada da senha B
    end
    DB-->>API: Confirma transações
    API-->>AA1: Senha A chamada
    API-->>AA2: Senha B chamada
```

## Classes das entidades

```mermaid
classDiagram
    class Atendente {
        +String perfil
        +String login
        +String nome
        +String senha_acesso
    }
    class Guiche {
        +int numero_guiche
        +String descricao
    }
    class Senha {
        +String numero_senha
        +String estado
        +String tipo
        +DateTime data_hora_emissao
    }
    class Chamada {
        +DateTime data_hora
        +int numero_chamada
        +int id_chamada
        +String numero_senha
        +int numero_guiche
        +String login
    }
    class Atendimento {
        +int id_atendimento
        +DateTime data_hora_inicio
        +DateTime data_hora_fim
        +int id_chamada
    }
    Atendente "1" --> "0..*" Chamada : registra
    Guiche "1" --> "0..*" Chamada : recebe
    Senha "1" --> "0..*" Chamada : chamada em
    Chamada "1" --> "0..*" Atendimento : referencia
```
