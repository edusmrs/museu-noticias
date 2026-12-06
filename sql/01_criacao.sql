-- =====================================================
-- Módulo de Notícias - Museu Treze de Maio
-- Script 1: criação do banco e das tabelas
-- =====================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS museu_noticias
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE museu_noticias;

-- Apaga na ordem certa (por causa das chaves estrangeiras)
DROP TABLE IF EXISTS noticia;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS usuario;

-- Usuários do sistema
CREATE TABLE usuario (
    id          INT          AUTO_INCREMENT PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    senha_hash  VARCHAR(255) NOT NULL,                 -- nunca a senha em texto puro
    perfil      ENUM('ADMIN', 'EDITOR', 'LEITOR') NOT NULL DEFAULT 'LEITOR',
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Categorias das notícias
CREATE TABLE categoria (
    id     INT         AUTO_INCREMENT PRIMARY KEY,
    nome   VARCHAR(60) NOT NULL UNIQUE,
    ativo  BOOLEAN     NOT NULL DEFAULT TRUE
);

-- Notícias
CREATE TABLE noticia (
    id               INT          AUTO_INCREMENT PRIMARY KEY,
    titulo           VARCHAR(200) NOT NULL,
    resumo           VARCHAR(300) NOT NULL,
    texto            TEXT         NOT NULL,
    imagem_capa      VARCHAR(255) NULL,                -- caminho do arquivo (ex.: imagens/capa.png)
    categoria_id     INT          NOT NULL,
    autor_id         INT          NOT NULL,
    situacao         ENUM('RASCUNHO', 'PUBLICADA', 'ARQUIVADA') NOT NULL DEFAULT 'RASCUNHO',
    destaque         BOOLEAN      NOT NULL DEFAULT FALSE,
    data_publicacao  DATETIME     NULL,
    criado_em        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_noticia_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT fk_noticia_autor     FOREIGN KEY (autor_id)     REFERENCES usuario (id)
);

-- Índice para deixar o feed mais rápido
CREATE INDEX idx_noticia_feed ON noticia (situacao, destaque, data_publicacao);
