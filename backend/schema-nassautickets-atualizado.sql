-- Schema nassauTickets (MySQL 8.0+)
CREATE DATABASE IF NOT EXISTS nassautickets;
USE nassautickets;

CREATE TABLE IF NOT EXISTS atendente (
  perfil VARCHAR(45) NOT NULL,
  login VARCHAR(45) NOT NULL,
  nome VARCHAR(45) NOT NULL,
  senha_acesso VARCHAR(100) NOT NULL, -- hash BCrypt
  PRIMARY KEY (login)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS guiche (
  numero_guiche INT NOT NULL,
  descricao VARCHAR(30) NOT NULL,
  PRIMARY KEY (numero_guiche)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS senha (
  numero_senha VARCHAR(30) NOT NULL,
  estado VARCHAR(20) NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  data_hora_emissao DATETIME NOT NULL,
  PRIMARY KEY (numero_senha),
  KEY idx_senha_estado_tipo_emissao (estado, tipo, data_hora_emissao),
  KEY idx_senha_emissao (data_hora_emissao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS chamada (
  data_hora DATETIME NOT NULL,
  numero_chamada INT NOT NULL,
  id_chamada INT NOT NULL AUTO_INCREMENT,
  numero_senha VARCHAR(30) NOT NULL,
  numero_guiche INT NOT NULL,
  login VARCHAR(45) NOT NULL,
  PRIMARY KEY (id_chamada),
  KEY fk_numero_senha_idx (numero_senha),
  KEY fk_numero_guiche_idx (numero_guiche),
  KEY fk_login_idx (login),
  KEY idx_chamada_data_hora (data_hora),
  CONSTRAINT fk_login FOREIGN KEY (login) REFERENCES atendente (login),
  CONSTRAINT fk_numero_guiche FOREIGN KEY (numero_guiche) REFERENCES guiche (numero_guiche),
  CONSTRAINT fk_numero_senha FOREIGN KEY (numero_senha) REFERENCES senha (numero_senha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS atendimento (
  id_atendimento INT NOT NULL AUTO_INCREMENT,
  data_hora_inicio DATETIME NOT NULL,
  data_hora_fim DATETIME NULL,
  id_chamada INT NOT NULL,
  PRIMARY KEY (id_atendimento),
  KEY fk_id_chamada_idx (id_chamada),
  CONSTRAINT fk_id_chamada FOREIGN KEY (id_chamada) REFERENCES chamada (id_chamada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
