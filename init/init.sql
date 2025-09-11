-- ========= CRIAÇÃO DAS TABELAS =========

CREATE TABLE turno (
    id_turno SERIAL PRIMARY KEY,
    descricao VARCHAR(255),
    ativo BOOLEAN
);

CREATE TABLE dia_semana (
    id_dia_semana SERIAL PRIMARY KEY,
    descricao VARCHAR(255),
    ativo BOOLEAN
);

CREATE TABLE instituicao (
    id_instituicao SERIAL PRIMARY KEY,
    nome VARCHAR(260) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE config_faculdade (
    id_config_faculdade SERIAL PRIMARY KEY,
    campo VARCHAR(255) NOT NULL,
    descricao VARCHAR(255) NOT NULL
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

CREATE TABLE usuario (
    id_usuario BIGSERIAL PRIMARY KEY,
    nome VARCHAR(260) NOT NULL,
    login VARCHAR(200) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL
);

CREATE TABLE perfil (
    id_perfil BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    descricao TEXT
);

CREATE TABLE usuario_perfil (
    id_usuario_perfil SERIAL PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    id_perfil BIGINT NOT NULL,
    id_instituicao INTEGER NOT NULL,
    email_usuario VARCHAR(255) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE,
    CONSTRAINT uq_usuario_perfil UNIQUE (id_usuario, id_perfil, id_instituicao),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_perfil) REFERENCES perfil(id_perfil) ON DELETE CASCADE,
    FOREIGN KEY (id_instituicao) REFERENCES instituicao(id_instituicao) ON DELETE CASCADE
);

CREATE TABLE coordenacao (
    id_coordenacao SERIAL PRIMARY KEY,
    nome VARCHAR(200) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE curso (
    id_curso SERIAL PRIMARY KEY,
    nome VARCHAR(255)
);

CREATE TABLE coordenador_curso_instituicao (
     id_coordenador_curso_instituicao SERIAL PRIMARY KEY,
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

-- Tabela de vínculo entre usuário, coordenação e instituição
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

CREATE TABLE disciplina (
    id_disciplina SERIAL PRIMARY KEY,
    nome VARCHAR(255)
);

CREATE TABLE disciplina_curso (
    id_disciplina_curso SERIAL PRIMARY KEY,
    id_curso INTEGER,
    id_disciplina INTEGER,
    CONSTRAINT uq_disciplina_curso UNIQUE (id_curso, id_disciplina),
    FOREIGN KEY (id_curso) REFERENCES curso(id_curso) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE CASCADE
);

CREATE TABLE usuario_disciplina (
    id_usuario_disciplina SERIAL PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    id_disciplina INTEGER NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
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
    id_matriz SERIAL PRIMARY KEY,
    id_turma INTEGER,
    id_disciplina INTEGER,
    FOREIGN KEY (id_turma) REFERENCES turma(id_turma) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id_disciplina) ON DELETE CASCADE
);

CREATE TABLE disponibilidade (
    id_disponibilidade SERIAL PRIMARY KEY,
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

CREATE TABLE grade (
    id_grade SERIAL PRIMARY KEY,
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
    nome VARCHAR(255) NOT NULL
);

CREATE TABLE link (
    id_link SERIAL PRIMARY KEY,
    descricao VARCHAR(255) NOT NULL,
    url TEXT NOT NULL,
    criacao TIMESTAMP,
    id_usuario BIGINT NOT NULL,
    id_tipo_link INTEGER NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_tipo_link) REFERENCES tipo_link(id_tipo_link) ON DELETE CASCADE
);


-- ========= INSERÇÃO DE DADOS BÁSICOS E DE CONFIGURAÇÃO =========

INSERT INTO turno (id_turno, descricao, ativo) VALUES
(1, 'Matutino', true),
(2, 'Vespertino', true),
(3, 'Noturno', true);

INSERT INTO dia_semana (id_dia_semana, descricao, ativo) VALUES
(1, 'Domingo', false),
(2, 'Segunda-feira', true),
(3, 'Terça-feira', true),
(4, 'Quarta-feira', true),
(5, 'Quinta-feira', true),
(6, 'Sexta-feira', true),
(7, 'Sábado', true);

INSERT INTO perfil (id_perfil, nome, descricao) VALUES
(1, 'ACESSO_ADMIN', 'Perfil com acesso de administrador, pode gerenciar todo o sistema.'),
(2, 'ACESSO_COORDENADOR', 'Perfil de coordenador, com permissões de gerenciamento de cursos, turmas e professor'),
(3, 'ACESSO_PROFESSOR', 'Perfil de professor, com permissões de preencher disponibilidades e consultar grades aprovadas');

INSERT INTO config_faculdade (campo, descricao) VALUES
('peso_conflito_dia_seguinte', 'Penalidade aplicada ao professor com aulas em dias consecutivos'),
('peso_conflito_aula_mesmo_dia_turnos_distintos', 'Penalidade por alocar aulas em turnos diferentes no mesmo dia para o mesmo professor'),
('peso_conflito_sobrecarga_professor', 'Penalidade por exceder o número máximo de aulas no mesmo dia para o professor'),
('peso_conflito_semana_desbalanceada', 'Penalidade para distribuição irregular de aulas ao longo da semana'),
('estilo_tema', 'Definirá se o tema da aplicação será escuro ou claro'),
('estilo_cor_principal', 'Cor principal da interface');

INSERT INTO config_sistema (campo, descricao, valor) VALUES
('limite_conexao', 'Limite de conexões simultâneas', '100'),
('idioma', 'Idioma do sistema', 'pt-BR'),
('modo_manutencao', 'Indica se o sistema está em manutenção', 'false');

-- ========= INSERÇÃO DE DADOS =========

INSERT INTO instituicao (id_instituicao, nome, ativo) VALUES
(1, 'GRADE MAKER', TRUE),
(2, 'UDF Centro-Universitário', TRUE),
(3, 'IESB', TRUE),
(4, 'UNB', FALSE),
(5, 'UNICEUB', TRUE),
(6, 'UNIEURO', TRUE);

INSERT INTO coordenacao (id_coordenacao, nome, ativo) VALUES
(1, 'Ciências da Computação', TRUE),
(2, 'Engenharia de Software', TRUE),
(3, 'Sistemas de Informação', TRUE);

INSERT INTO curso (id_curso, nome) VALUES
(1, 'Ciência da Computação (Bacharelado)'),
(2, 'CST em Análise e Desenvolvimento de Sistemas'),
(3, 'Engenharia de Software (Bacharelado)'),
(4, 'Sistemas de Informação (Bacharelado)');

INSERT INTO disciplina (id_disciplina, nome) VALUES
(1, 'Análise e Projeto de Sistemas'), (2, 'Análise e Projeto de Sistemas II'), (3, 'Ciência de Dados e Aprendizagem de Máquina'),
(4, 'Computação Gráfica'), (5, 'Engenharia de Software'), (6, 'Estruturas de Dados I'), (7, 'Estruturas de Dados II'),
(8, 'Fundamentos de Inteligência Artificial'), (9, 'Gestão de Projeto em Sistemas de Informação'), (10, 'Gestão de Sistemas de Informação e Métodos'),
(11, 'Laboratório de Banco de Dados'), (12, 'Paradigmas de Linguagens de Programação'), (13, 'Programação Para Dispositivos Móveis'),
(14, 'Programação Web'), (15, 'Projeto de Linguagens de Programação'), (16, 'Redes de Computadores'), (17, 'Segurança e Auditoria de Sistemas'),
(18, 'Sistemas Operacionais'), (19, 'Técnicas de Desenvolvimento de Algoritmos'), (20, 'Técnicas de Programação'),
(21, 'Teoria Geral da Administração'), (22, 'Analise de Dados'), (23, 'Computabilidade e Complexibilidade de Algoritmos');

-- Carga inicial de usuários
INSERT INTO usuario (id_usuario, nome, login, senha) VALUES
(1, 'Alex Delgado Goncalves Casanas', 'alex.casanas', 'default'), (2, 'Alfredo Manoel de Oliveira Neto', 'alfredo.oliveira', 'default'),
(3, 'Eliel Silva da Cruz', 'eliel.cruz', 'default'), (4, 'Fernando Antonio Fernandes Anselmo', 'fernando.anselmo', 'default'),
(5, 'Flavia Maria Alves Lopes', 'flavia.lopes', 'default'), (6, 'Gabriel de Oliveira Alves', 'gabriel.alves', 'default'),
(7, 'Gleidson Porto Batista', 'gleidson.batista', 'default'), (8, 'Herbert Antonio Moreira Severino', 'herbert.severino', 'default'),
(9, 'Ione Ferrarini Goulart', 'ione.goulart', 'default'), (10, 'Kadidja Valeria Reginaldo de Oliveira', 'kadidja.oliveira', 'default'),
(11, 'Karla Roberto Sartin', 'karla.sartin', 'default'), (12, 'Leonardo Fillipe Marinho Araujo', 'leonardo.araujo', 'default'),
(13, 'Leticia Toledo Maia Zoby', 'leticia.zoby', 'default'), (14, 'Rafael Soares de Almeida', 'rafael.almeida', 'default'),
(15, 'Relyson Lima de Magalhaes Ramos', 'relyson.ramos', 'default'), (16, 'Welton Dias de Lima', 'welton.lima', 'default'),
(17, 'Wilson Amaral Martins', 'wilson.martins', 'default'), (18, 'Danilo Souza', 'danilo.souza', 'default'),
(19, 'Administrador do Sistema', 'admin', 'default'), (20, 'Kerlla de Souza Luz', 'kerlla.luz', 'default');

-- Associação de usuários a perfis e instituição
INSERT INTO usuario_perfil (id_usuario, id_perfil, id_instituicao, email_usuario, ativo) VALUES
(1, 3, 2, 'alex.casanas@udf.edu.br', true), (2, 3, 2, 'alfredo.oliveira@udf.edu.br', true), (3, 3, 2, 'eliel.cruz@udf.edu.br', true),
(4, 3, 2, 'fernando.anselmo@udf.edu.br', true), (5, 3, 2, 'flavia.lopes@udf.edu.br', true), (6, 3, 2, 'gabriel.alves@udf.edu.br', true),
(7, 3, 2, 'gleidson.batista@udf.edu.br', true), (8, 3, 2, 'herbert.severino@udf.edu.br', true), (9, 3, 2, 'ione.goulart@udf.edu.br', true),
(10, 3, 2, 'kadidja.oliveira@udf.edu.br', true), (11, 3, 2, 'karla.sartin@udf.edu.br', true), (12, 3, 2, 'leonardo.araujo@udf.edu.br', true),
(13, 3, 2, 'leticia.zoby@udf.edu.br', true), (14, 3, 2, 'rafael.almeida@udf.edu.br', true), (15, 3, 2, 'relyson.ramos@udf.edu.br', true),
(16, 3, 2, 'welton.lima@udf.edu.br', true), (17, 3, 2, 'wilson.martins@udf.edu.br', true), (18, 3, 2, 'danilo.souza@udf.edu.br', true),
(19, 1, 1, 'admin@grade-maker.com', true),
(20, 2, 2, 'kerlla.luz@udf.edu.br', true);

-- Relações entre disciplinas e cursos
INSERT INTO disciplina_curso (id_curso, id_disciplina) VALUES
(1, 1), (1, 3), (1, 4), (1, 7), (1, 8), (1, 12), (1, 14), (1, 15), (1, 16), (1, 18), (1, 19), (1, 23),
(2, 2), (2, 5), (2, 6), (2, 7), (2, 13), (2, 14), (2, 16), (2, 18), (2, 19),
(3, 5), (3, 14), (3, 20),
(4, 1), (4, 5), (4, 8), (4, 9), (4, 10), (4, 11), (4, 16), (4, 17), (4, 19), (4, 21), (4, 22);

-- Turmas
INSERT INTO turma (id_turma, nome, semestre, ano, id_curso, id_turno, id_instituicao) VALUES
(19, 'D1', 1, 2025, 1, 1, 2), (20, 'D2', 1, 2025, 1, 1, 2), (21, 'D3', 1, 2025, 1, 1, 2),
(22, 'N1', 1, 2025, 1, 3, 2), (23, 'D1 - 5 e 6', 1, 2025, 1, 1, 2), (24, 'D2 - 5 e 6', 1, 2025, 1, 1, 2),
(26, 'N1 - 5 e 6', 1, 2025, 1, 3, 2), (27, 'D1 - 2', 1, 2025, 1, 1, 2), (28, 'D2 - 2', 1, 2025, 1, 1, 2),
(29, 'N1 - 2', 1, 2025, 1, 3, 2), (30, 'D1 - 3', 1, 2025, 1, 1, 2), (31, 'N1 - 3', 1, 2025, 1, 3, 2);

-- Matriz curricular (disciplinas por turma)
INSERT INTO matriz (id_matriz, id_turma, id_disciplina) VALUES
(47, 23, 4), (48, 23, 12), (49, 23, 23), (50, 24, 12), (51, 24, 23), (52, 24, 1),
(65, 19, 14), (66, 19, 18), (67, 19, 19), (68, 20, 18), (69, 20, 14), (70, 20, 19),
(71, 21, 18), (72, 21, 14), (73, 21, 19), (74, 22, 14), (75, 22, 19), (76, 22, 18),
(95, 27, 16), (96, 27, 1), (97, 27, 7), (98, 28, 7), (99, 28, 1), (100, 28, 16),
(110, 30, 3), (111, 30, 15), (112, 31, 3), (113, 31, 15), (114, 26, 4), (115, 26, 12),
(116, 26, 23), (123, 29, 7), (124, 29, 4), (125, 29, 16), (126, 29, 1);

-- Professores por disciplina
INSERT INTO usuario_disciplina (id_usuario, id_disciplina) VALUES
(1, 1), (1, 5), (1, 16), (1, 17), (2, 14), (2, 18), (3, 14), (4, 13), (4, 14), (5, 19),
(6, 2), (6, 5), (7, 9), (7, 10), (7, 11), (8, 19), (9, 19), (9, 20), (10, 8), (10, 12),
(10, 15), (10, 23), (11, 19), (11, 20), (12, 4), (13, 3), (14, 13), (14, 14), (15, 16), (15, 18);

-- Disponibilidades
INSERT INTO disponibilidade (semestre, ano, id_dia_semana, id_usuario, id_turno, id_instituicao) VALUES
(1, 2025, 2, 1, 1, 2), (1, 2025, 2, 1, 3, 2), (1, 2025, 3, 1, 1, 2), (1, 2025, 3, 1, 3, 2),
(1, 2025, 4, 1, 1, 2), (1, 2025, 4, 1, 3, 2), (1, 2025, 5, 1, 1, 2), (1, 2025, 5, 1, 3, 2),
(1, 2025, 6, 1, 1, 2), (1, 2025, 6, 1, 3, 2), (1, 2025, 2, 2, 1, 2), (1, 2025, 3, 2, 1, 2),
(1, 2025, 4, 2, 1, 2), (1, 2025, 5, 2, 1, 2), (1, 2025, 6, 2, 1, 2), (1, 2025, 2, 3, 1, 2),
(1, 2025, 2, 3, 3, 2), (1, 2025, 3, 3, 1, 2), (1, 2025, 3, 3, 3, 2), (1, 2025, 4, 3, 1, 2),
(1, 2025, 4, 3, 3, 2), (1, 2025, 5, 3, 1, 2), (1, 2025, 5, 3, 3, 2), (1, 2025, 6, 3, 1, 2),
(1, 2025, 2, 4, 3, 2), (1, 2025, 3, 4, 3, 2), (1, 2025, 4, 4, 3, 2), (1, 2025, 2, 5, 1, 2),
(1, 2025, 3, 5, 3, 2), (1, 2025, 4, 5, 1, 2), (1, 2025, 4, 5, 3, 2), (1, 2025, 2, 6, 1, 2),
(1, 2025, 2, 6, 3, 2), (1, 2025, 3, 6, 1, 2), (1, 2025, 3, 6, 3, 2), (1, 2025, 4, 6, 1, 2),
(1, 2025, 4, 6, 3, 2), (1, 2025, 5, 6, 1, 2), (1, 2025, 5, 6, 3, 2), (1, 2025, 6, 6, 1, 2),
(1, 2025, 6, 6, 3, 2), (1, 2025, 2, 7, 3, 2), (1, 2025, 3, 7, 3, 2), (1, 2025, 4, 7, 3, 2),
(1, 2025, 3, 8, 3, 2), (1, 2025, 4, 8, 3, 2), (1, 2025, 3, 9, 1, 2), (1, 2025, 4, 9, 1, 2),
(1, 2025, 5, 9, 1, 2), (1, 2025, 6, 9, 1, 2), (1, 2025, 2, 10, 1, 2), (1, 2025, 2, 10, 3, 2),
(1, 2025, 3, 10, 1, 2), (1, 2025, 3, 10, 3, 2), (1, 2025, 4, 10, 1, 2), (1, 2025, 4, 10, 3, 2),
(1, 2025, 5, 10, 1, 2), (1, 2025, 5, 10, 3, 2), (1, 2025, 6, 10, 1, 2), (1, 2025, 6, 10, 3, 2),
(1, 2025, 4, 11, 3, 2), (1, 2025, 5, 11, 1, 2), (1, 2025, 6, 11, 1, 2), (1, 2025, 6, 11, 3, 2),
(1, 2025, 2, 12, 1, 2), (1, 2025, 4, 12, 1, 2), (1, 2025, 6, 12, 3, 2), (1, 2025, 2, 13, 1, 2),
(1, 2025, 3, 13, 1, 2), (1, 2025, 4, 13, 3, 2), (1, 2025, 2, 14, 1, 2), (1, 2025, 3, 14, 1, 2),
(1, 2025, 4, 14, 1, 2), (1, 2025, 5, 14, 1, 2), (1, 2025, 6, 14, 1, 2), (1, 2025, 2, 15, 1, 2),
(1, 2025, 2, 15, 3, 2), (1, 2025, 3, 15, 1, 2), (1, 2025, 3, 15, 3, 2), (1, 2025, 4, 15, 1, 2),
(1, 2025, 4, 15, 3, 2), (1, 2025, 5, 15, 1, 2), (1, 2025, 5, 15, 3, 2), (1, 2025, 6, 15, 1, 2),
(1, 2025, 6, 15, 3, 2), (1, 2025, 2, 16, 1, 2), (1, 2025, 4, 16, 1, 2), (1, 2025, 6, 16, 1, 2),
(1, 2025, 3, 17, 3, 2), (1, 2025, 5, 17, 3, 2), (1, 2025, 2, 18, 3, 2), (1, 2025, 4, 18, 3, 2),
(1, 2025, 6, 18, 3, 2);


 -- ====== COORDENACAO_VINCULO (UDF Centro-Universitário - id_instituicao = 2) ======
-- Titulares (prioridade 1)
INSERT INTO coordenacao_vinculo (id_usuario, id_coordenacao, id_instituicao, prioridade) VALUES
(20, 2, 2, 1),  -- Kerlla -> Engenharia de Software @ UDF
(1,  1, 2, 1),  -- Alex   -> Ciências da Computação @ UDF
(13, 3, 2, 1);  -- Leticia-> Sistemas de Informação @ UDF

-- Vices (prioridade 2)
INSERT INTO coordenacao_vinculo (id_usuario, id_coordenacao, id_instituicao, prioridade) VALUES
(12, 1, 2, 2),  -- Leonardo como vice de CC @ UDF
(14, 2, 2, 2),  -- Rafael   como vice de ES @ UDF
(7,  3, 2, 2);  -- Gleidson como vice de SI @ UDF

-- ====== (Opcional) Fallback na instituição 1 (GRADE MAKER) ======
-- Se fizer sentido no seu negócio deixar o admin como vínculo de coordenação:
INSERT INTO coordenacao_vinculo (id_usuario, id_coordenacao, id_instituicao, prioridade) VALUES
(19, 1, 1, 1),
(19, 2, 1, 1),
(19, 3, 1, 1);

-- ========= ATUALIZAÇÃO DAS SEQUENCES =========
-- Dica: COALESCE(..., 0) garante que, se a tabela estiver vazia, o próximo nextval() começará em 1.

SELECT setval(pg_get_serial_sequence('turno', 'id_turno'), COALESCE(MAX(id_turno), 0)) FROM turno;
SELECT setval(pg_get_serial_sequence('dia_semana', 'id_dia_semana'), COALESCE(MAX(id_dia_semana), 0)) FROM dia_semana;
SELECT setval(pg_get_serial_sequence('instituicao', 'id_instituicao'), COALESCE(MAX(id_instituicao), 0)) FROM instituicao;
SELECT setval(pg_get_serial_sequence('config_faculdade', 'id_config_faculdade'), COALESCE(MAX(id_config_faculdade), 0)) FROM config_faculdade;
SELECT setval(pg_get_serial_sequence('instituicao_config', 'id_instituicao_config'), COALESCE(MAX(id_instituicao_config), 0)) FROM instituicao_config;
SELECT setval(pg_get_serial_sequence('usuario', 'id_usuario'), COALESCE(MAX(id_usuario), 0)) FROM usuario;
SELECT setval(pg_get_serial_sequence('perfil', 'id_perfil'), COALESCE(MAX(id_perfil), 0)) FROM perfil;
SELECT setval(pg_get_serial_sequence('usuario_perfil', 'id_usuario_perfil'), COALESCE(MAX(id_usuario_perfil), 0)) FROM usuario_perfil;
SELECT setval(pg_get_serial_sequence('coordenacao', 'id_coordenacao'), COALESCE(MAX(id_coordenacao), 0)) FROM coordenacao;
SELECT setval(pg_get_serial_sequence('curso', 'id_curso'), COALESCE(MAX(id_curso), 0)) FROM curso;
SELECT setval(pg_get_serial_sequence('coordenador_curso_instituicao', 'id_coordenador_curso_instituicao'), COALESCE(MAX(id_coordenador_curso_instituicao), 0)) FROM coordenador_curso_instituicao;
SELECT setval(pg_get_serial_sequence('disciplina', 'id_disciplina'), COALESCE(MAX(id_disciplina), 0)) FROM disciplina;
SELECT setval(pg_get_serial_sequence('disciplina_curso', 'id_disciplina_curso'), COALESCE(MAX(id_disciplina_curso), 0)) FROM disciplina_curso;
SELECT setval(pg_get_serial_sequence('usuario_disciplina', 'id_usuario_disciplina'), COALESCE(MAX(id_usuario_disciplina), 0)) FROM usuario_disciplina;
SELECT setval(pg_get_serial_sequence('turma', 'id_turma'), COALESCE(MAX(id_turma), 0)) FROM turma;
SELECT setval(pg_get_serial_sequence('matriz', 'id_matriz'), COALESCE(MAX(id_matriz), 0)) FROM matriz;
SELECT setval(pg_get_serial_sequence('disponibilidade', 'id_disponibilidade'), COALESCE(MAX(id_disponibilidade), 0)) FROM disponibilidade;
SELECT setval(pg_get_serial_sequence('grade', 'id_grade'), COALESCE(MAX(id_grade), 0)) FROM grade;
SELECT setval(pg_get_serial_sequence('erros', 'id_erros'), COALESCE(MAX(id_erros), 0)) FROM erros;
SELECT setval(pg_get_serial_sequence('config_sistema', 'id_config_sistema'), COALESCE(MAX(id_config_sistema), 0)) FROM config_sistema;
SELECT setval(pg_get_serial_sequence('tipo_link', 'id_tipo_link'), COALESCE(MAX(id_tipo_link), 0)) FROM tipo_link;
SELECT setval(pg_get_serial_sequence('link', 'id_link'), COALESCE(MAX(id_link), 0)) FROM link;
SELECT setval(pg_get_serial_sequence('coordenacao_vinculo', 'id_coordenacao_vinculo'), COALESCE(MAX(id_coordenacao_vinculo), 0)) FROM coordenacao_vinculo;


