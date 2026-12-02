# Modelo Entidade-Relacionamento

```mermaid
erDiagram
    ATENDENTE {
        VARCHAR perfil
        VARCHAR login PK
        VARCHAR nome
        VARCHAR senha_acesso
    }
    GUICHE {
        INT numero_guiche PK
        VARCHAR descricao
    }
    SENHA {
        VARCHAR numero_senha PK
        VARCHAR estado
        VARCHAR tipo
        DATETIME data_hora_emissao
    }
    CHAMADA {
        DATETIME data_hora
        INT numero_chamada
        INT id_chamada PK
        VARCHAR numero_senha FK
        INT numero_guiche FK
        VARCHAR login FK
    }
    ATENDIMENTO {
        INT id_atendimento PK
        DATETIME data_hora_inicio
        DATETIME data_hora_fim
        INT id_chamada FK
    }

    ATENDENTE ||--o{ CHAMADA : registra
    GUICHE ||--o{ CHAMADA : atende
    SENHA ||--o{ CHAMADA : recebe
    CHAMADA ||--o{ ATENDIMENTO : referencia
```

## Tabelas e relacionamentos

| Tabela | Descrição |
|---|---|
| `atendente` | Usuários do sistema: perfil, login (chave primária), nome e credencial. A credencial (`senha_acesso`) é `VARCHAR(100)` com hash BCrypt. |
| `guiche` | Guichês de atendimento, identificados por `numero_guiche`, com uma descrição. |
| `senha` | Senhas emitidas, identificadas por `numero_senha`, com estado, tipo e data/hora de emissão. |
| `chamada` | Registro de cada chamada: data/hora, número da chamada, senha, guichê e atendente. `id_chamada` é a chave primária auto incremental. |
| `atendimento` | Registro do início e do fim de atendimento associado a uma chamada. `data_hora_fim` pode ser nulo enquanto estiver em curso. |

Cada chamada referencia exatamente um atendente, um guichê e uma senha; cada um desses registros pode estar associado a zero ou várias chamadas. Cada atendimento referencia exatamente uma chamada; como `atendimento.id_chamada` não possui restrição `UNIQUE` no SQL, o modelo relacional permite zero ou vários atendimentos para uma chamada.
