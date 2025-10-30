-- ========= CRIAÇÃO DAS TABELAS =========

CREATE TABLE turno (
    id_turno SERIAL PRIMARY KEY,
    descricao VARCHAR(50)
);

CREATE TABLE dia_semana (
    id_dia_semana SERIAL PRIMARY KEY,
    descricao VARCHAR(50)
);

CREATE TABLE curso (
    id_curso SERIAL PRIMARY KEY,
    nome VARCHAR(255)
);

CREATE TABLE disciplina (
    id_disciplina SERIAL PRIMARY KEY,
    nome VARCHAR(255)
);

CREATE TABLE erros (
    id_erros SERIAL PRIMARY KEY,
    versao INTEGER NOT NULL,
    erros VARCHAR(255) NOT NULL
);

CREATE TABLE config_sistema (
    id_config_sistema SERIAL PRIMARY KEY,
    campo VARCHAR(255) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    valor VARCHAR(255) NOT NULL
);

CREATE TABLE tipo_link (
    id_tipo_link SERIAL PRIMARY KEY,
    descricao VARCHAR(255) NOT NULL,
    endpoint VARCHAR(255) NOT NULL
);

CREATE TABLE instituicao (
    id_instituicao SERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE config_faculdade (
    id_config_faculdade SERIAL PRIMARY KEY,
    campo VARCHAR(255) NOT NULL,
    descricao VARCHAR(255) NOT NULL
);

CREATE TABLE coordenacao (
    id_coordenacao SERIAL PRIMARY KEY,
    nome VARCHAR(200) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE usuario (
    id_usuario BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    login VARCHAR(255) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL
);

CREATE TABLE perfil (
    id_perfil SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    descricao TEXT
);

CREATE TABLE categorias_feedback (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao TEXT
);

CREATE TABLE disciplina_curso (
    id_disciplina_curso SERIAL PRIMARY KEY,
    id_curso INTEGER,
    id_disciplina INTEGER,
    CONSTRAINT uq_disciplina_curso UNIQUE (id_curso, id_disciplina),
    FOREIGN KEY (id_curso) REFERENCES curso(id_curso) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE CASCADE
);

CREATE TABLE turma (
    id_turma SERIAL PRIMARY KEY,
    nome VARCHAR(255),
    semestre INTEGER,
    ano INTEGER,
    id_curso INTEGER NOT NULL,
    id_turno INTEGER NOT NULL,
    id_instituicao INTEGER NOT NULL,
    FOREIGN KEY (id_curso) REFERENCES curso(id_curso) ON DELETE CASCADE,
    FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE,
    FOREIGN KEY (id_turno) REFERENCES turno(id_turno) ON DELETE CASCADE
);

CREATE TABLE matriz (
    id_matriz BIGSERIAL PRIMARY KEY,
    id_turma INTEGER,
    id_disciplina INTEGER,
    CONSTRAINT uq_matriz UNIQUE (id_turma, id_disciplina),
    FOREIGN KEY (id_turma) REFERENCES turma(id_turma) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE CASCADE
);

CREATE TABLE instituicao_config (
    id_instituicao_config SERIAL PRIMARY KEY,
    id_config_faculdade INTEGER NOT NULL,
    id_instituicao INTEGER NOT NULL,
    valor VARCHAR(200) NOT NULL,
    CONSTRAINT uq_instituicao_config UNIQUE (id_config_faculdade, id_instituicao),
    FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE,
    FOREIGN KEY (id_config_faculdade) REFERENCES config_faculdade(id_config_faculdade) ON DELETE CASCADE
);

CREATE TABLE coordenador_curso_instituicao (
    id_coordenador_curso_instituicao SERIAL PRIMARY KEY,
    ativo BOOLEAN DEFAULT TRUE,
    id_usuario BIGINT NOT NULL,
    id_coordenacao INTEGER NOT NULL,
    id_instituicao INTEGER NOT NULL,
    id_curso INTEGER NOT NULL,
    CONSTRAINT uq_coordenador_curso_instituicao UNIQUE (id_usuario, id_coordenacao, id_instituicao, id_curso),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_coordenacao) REFERENCES coordenacao(id_coordenacao) ON DELETE CASCADE,
    FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE,
    FOREIGN KEY (id_curso) REFERENCES curso(id_curso) ON DELETE CASCADE
);

CREATE TABLE usuario_perfil (
    id_usuario_perfil SERIAL PRIMARY KEY,
    email_usuario VARCHAR(255) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE,
    id_usuario BIGINT NOT NULL,
    id_perfil BIGINT NOT NULL,
    id_instituicao INTEGER NOT NULL,
    CONSTRAINT uq_usuario_perfil UNIQUE (id_usuario, id_perfil, id_instituicao),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_perfil) REFERENCES perfil(id_perfil) ON DELETE CASCADE,
    FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE
);

CREATE TABLE usuario_disciplina (
    id_usuario_disciplina SERIAL PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    id_disciplina INTEGER NOT NULL,
    CONSTRAINT uq_usuario_disciplina UNIQUE (id_usuario, id_disciplina),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE CASCADE
);

CREATE TABLE disponibilidade (
    id_disponibilidade BIGSERIAL PRIMARY KEY,
    semestre INTEGER NOT NULL,
    ano INTEGER NOT NULL,
    id_dia_semana INTEGER NOT NULL,
    id_usuario BIGINT NOT NULL,
    id_turno INTEGER NOT NULL,
    id_instituicao INTEGER NOT NULL,
    CONSTRAINT uq_disponibilidade UNIQUE (id_usuario, id_dia_semana, id_turno, semestre, ano, id_instituicao),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_dia_semana) REFERENCES dia_semana(id_dia_semana) ON DELETE CASCADE,
    FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE,
    FOREIGN KEY (id_turno) REFERENCES turno(id_turno) ON DELETE CASCADE
);

CREATE TABLE grade_descontinuado (
    id_grade BIGSERIAL PRIMARY KEY,
    id_turma INTEGER,
    seg INTEGER,
    ter INTEGER,
    qua INTEGER,
    qui INTEGER,
    sex INTEGER,
    sab INTEGER,
    versao INTEGER,
    status INTEGER,
    FOREIGN KEY (id_turma) REFERENCES turma(id_turma) ON DELETE CASCADE
);



CREATE TABLE link (
    id_link SERIAL PRIMARY KEY,
    descricao TEXT NOT NULL,
    url TEXT NOT NULL,
    token TEXT NOT NULL,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_usuario BIGINT NOT NULL,
    id_tipo_link BIGINT NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_tipo_link) REFERENCES tipo_link(id_tipo_link) ON DELETE CASCADE
);

CREATE TABLE feedback (
    id_feedback SERIAL PRIMARY KEY,
    descricao VARCHAR(255),
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_usuario BIGINT NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE
);

CREATE TABLE feedback_categoria (
    id_feedback INTEGER NOT NULL,
    id_categoria INTEGER NOT NULL,
    PRIMARY KEY (id_feedback, id_categoria),
    CONSTRAINT uq_feedback_categoria UNIQUE (id_feedback, id_categoria),
    FOREIGN KEY (id_feedback) REFERENCES feedback(id_feedback) ON DELETE CASCADE,
    FOREIGN KEY (id_categoria) REFERENCES categorias_feedback(id) ON DELETE CASCADE
);

CREATE TABLE coordenacao_vinculo (
    id_coordenacao_vinculo SERIAL PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    id_coordenacao INTEGER NOT NULL,
    id_instituicao INTEGER NOT NULL,
    prioridade INTEGER NOT NULL DEFAULT 1,
    CONSTRAINT uq_uci UNIQUE (id_usuario, id_coordenacao, id_instituicao),
    CONSTRAINT fk_uci_usuario      FOREIGN KEY (id_usuario)     REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_uci_coordenacao  FOREIGN KEY (id_coordenacao) REFERENCES coordenacao(id_coordenacao) ON DELETE CASCADE,
    CONSTRAINT fk_uci_instituicao  FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE,
    CONSTRAINT ck_uci_prioridade CHECK (prioridade >= 1)
);


-- ========================================
-- TABELA GRADE (informações gerais da grade)
-- ========================================
CREATE TABLE grade (
    id_grade VARCHAR(1000) PRIMARY KEY,      -- UUID ou identificador único
    id_coordenacao BIGINT NOT NULL,
    id_instituicao BIGINT NOT NULL,
    ano INTEGER NOT NULL,
    semestre INTEGER NOT NULL CHECK (semestre IN (1, 2)),
    data_salvamento TIMESTAMP DEFAULT NOW(),
    ativo BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_grade_coordenacao FOREIGN KEY (id_coordenacao) REFERENCES coordenacao(id_coordenacao) ON DELETE CASCADE,
    CONSTRAINT fk_grade_instituicao FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE
);

-- Índice único condicional (apenas quando ativo = TRUE)
CREATE UNIQUE INDEX uq_grade_unica_ativa
ON grade (id_coordenacao, id_instituicao, ano, semestre)
WHERE ativo = TRUE;



-- ==========================================
-- TABELA ALOCAÇÃO_GRADE (liga docente x aula)
-- ==========================================
CREATE TABLE alocacao_grade (
    id_alocacao BIGSERIAL PRIMARY KEY,
    id_turma INTEGER NOT NULL,
    id_matriz BIGINT NOT NULL,
    id_disponibilidade BIGINT NOT NULL,
    id_disciplina INTEGER NOT NULL,
    id_dia_semana INTEGER NOT NULL,
    id_grade VARCHAR(1000) NOT NULL,
    status VARCHAR(100),
    
    -- FKs
    CONSTRAINT fk_aloc_turma           FOREIGN KEY (id_turma) REFERENCES turma(id_turma) ON DELETE CASCADE,
    CONSTRAINT fk_aloc_matriz          FOREIGN KEY (id_matriz) REFERENCES matriz(id_matriz) ON DELETE CASCADE,
    CONSTRAINT fk_aloc_disp            FOREIGN KEY (id_disponibilidade) REFERENCES disponibilidade(id_disponibilidade) ON DELETE CASCADE,
    CONSTRAINT fk_aloc_disciplina      FOREIGN KEY (id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE CASCADE,
    CONSTRAINT fk_aloc_dia_semana      FOREIGN KEY (id_dia_semana) REFERENCES dia_semana(id_dia_semana) ON DELETE CASCADE,
    CONSTRAINT fk_aloc_grade           FOREIGN KEY (id_grade) REFERENCES grade(id_grade) ON DELETE CASCADE,

    -- Regras adicionais de consistência
    CONSTRAINT uq_aloc_unica UNIQUE (id_turma, id_disciplina, id_dia_semana, id_disponibilidade, id_grade),

);










CREATE OR REPLACE FUNCTION inserir_usuario_perfil_default()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO usuario_perfil (
        id_usuario,
        id_perfil,
        id_instituicao,
        email_usuario,
        ativo
    )
    VALUES (
        NEW.id_usuario,   -- pega o id do usuário recém criado
        4,                -- id do perfil default (ACESSO_COMUM)
        1,                -- id da instituição default (GRADE MAKER)
        NEW.login,        -- usa o login como email (ou ajuste se tiver outro campo)
        TRUE              -- status ativo
    );

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


CREATE TRIGGER trg_usuario_perfil_default
AFTER INSERT ON usuario
FOR EACH ROW
EXECUTE FUNCTION inserir_usuario_perfil_default();


