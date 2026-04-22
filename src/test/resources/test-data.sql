-- =========================
-- TURNOS
-- =========================
INSERT INTO turno (id_turno, descricao) VALUES
(1, 'Matutino'),
(2, 'Noturno');

-- =========================
-- DIA SEMANA
-- =========================
INSERT INTO dia_semana (id_dia_semana, descricao) VALUES
(1, 'Domingo'), -- Domingo geralmente não é um dia letivo.
(2, 'Segunda-feira'),
(3, 'Terça-feira'),
(4, 'Quarta-feira'),
(5, 'Quinta-feira'),
(6, 'Sexta-feira'),
(7, 'Sábado');

-- =========================
-- PERFIL (IMPORTANTE PARA TRIGGER)
-- =========================
INSERT INTO perfil (id_perfil, nome, descricao) VALUES
(1, 'ACESSO_ADMIN', 'Perfil com acesso de administrador, pode gerenciar todo o sistema.'),
(2, 'ACESSO_COORDENADOR', 'Perfil de coordenador, com permissões de gerenciamento de cursos, turmas e professor'),
(3, 'ACESSO_PROFESSOR', 'Perfil de professor, com permissões de preencher disponibilidades e consultar grades aprovadas'),
(4, 'ACESSO_COMUM', 'Perfil default dos novos usuários da aplicação só podendo ver páginas básicas');


-- =========================
-- INSTITUICAO
-- =========================
INSERT INTO instituicao (id_instituicao, nome) VALUES
(1, 'Instituição Teste A'),
(2, 'Instituição Teste B');

-- =========================
-- CURSO
-- =========================
INSERT INTO curso (id_curso, nome) VALUES
(1, 'ADS'),
(2, 'SI');

-- =========================
-- DISCIPLINA
-- =========================
INSERT INTO disciplina (id_disciplina, nome) VALUES
(1, 'Banco de Dados'),
(2, 'Programação');

-- =========================
-- COORDENACAO
-- =========================
INSERT INTO coordenacao (id_coordenacao, nome) VALUES
(1, 'ADS'),
(2, 'SI');

-- =========================
-- USUARIO
-- =========================
INSERT INTO usuario (id_usuario, nome, login, senha) VALUES
(1, 'Professor 1', 'prof1', '123'),
(2, 'Professor 2', 'prof2', '123');

-- =========================
-- USUARIO PERFIL (TRIGGER COMPATÍVEL)
-- =========================
INSERT INTO usuario_perfil (
    id_usuario, id_perfil, id_instituicao, email_usuario, ativo
) VALUES
(1, 2, 1, 'prof1', TRUE),
(2, 3, 1, 'prof2', TRUE);

-- =========================
-- CATEGORIAS FEEDBACK
-- =========================
INSERT INTO categorias_feedback (id, nome, descricao) VALUES
(1, 'Qualidade', 'Qualidade da disciplina'),
(2, 'Didática', 'Didática do professor');

-- =========================
-- DISCIPLINA CURSO
-- =========================
INSERT INTO disciplina_curso (id_curso, id_disciplina) VALUES
(1, 1),
(2, 2);

-- =========================
-- TURMA
-- =========================
INSERT INTO turma (id_turma, nome, semestre, ano, id_curso, id_turno, id_instituicao) VALUES
(1, 'Turma A', 1, 2026, 1, 1, 1),
(2, 'Turma B', 1, 2026, 2, 2, 1);

-- =========================
-- MATRIZ
-- =========================
INSERT INTO matriz (id_turma, id_disciplina) VALUES
(1, 1),
(2, 2);

-- =========================
-- DISPONIBILIDADE
-- =========================
INSERT INTO disponibilidade (
    id_usuario, id_dia_semana, id_turno, semestre, ano, id_instituicao
) VALUES
(1, 1, 1, 1, 2026, 1),
(2, 2, 2, 1, 2026, 1);

-- =========================
-- COORDENACAO VINCULO
-- =========================
INSERT INTO coordenacao_vinculo (
    id_usuario, id_coordenacao, id_instituicao
) VALUES
(1, 1, 1),
(2, 2, 2);

-- =========================
-- GRADE
-- =========================
INSERT INTO grade (
    id_grade, id_coordenacao, id_instituicao, ano, semestre, ativo
) VALUES
('g1', 1, 1, 2026, 1, TRUE),
('g2', 2, 2, 2026, 1, TRUE);

-- =========================
-- ALOCACAO_GRADE
-- =========================
INSERT INTO alocacao_grade (
    id_turma, id_matriz, id_disponibilidade, id_disciplina, id_dia_semana, id_grade, status
) VALUES
(1, 1, 1, 1, 1, 'g1', 'OK'),
(2, 2, 2, 2, 2, 'g2', 'OK');

-- =========================
-- LINK
-- =========================
INSERT INTO tipo_link (id_tipo_link, descricao, endpoint) VALUES
(1, 'Google', '/google'),
(2, 'YouTube', '/youtube');

INSERT INTO link (
    descricao, url, token, id_usuario, id_tipo_link
) VALUES
('Link 1', 'http://test.com/1', 'abc', 1, 1),
('Link 2', 'http://test.com/2', 'def', 2, 2);

-- =========================
-- FEEDBACK
-- =========================
INSERT INTO feedback (descricao, id_usuario) VALUES
('Muito bom', 1),
('Regular', 2);

-- =========================
-- FEEDBACK CATEGORIA
-- =========================
INSERT INTO feedback_categoria (id_feedback, id_categoria) VALUES
(1, 1),
(2, 2);

-- =========================
-- ERROS
-- =========================
INSERT INTO erros (versao, erros) VALUES
(1, 'Erro teste 1'),
(2, 'Erro teste 2');

-- =========================
-- CONFIG SISTEMA
-- =========================
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('tema', 'Tema do sistema', 'dark'),
('timeout', 'Timeout sessão', '30');

-- =========================
-- CONFIG FACULDADE
-- =========================
INSERT INTO config_faculdade (campo, descricao) VALUES
('nota_minima', 'Nota mínima aprovação'),
('frequencia', 'Frequência mínima');

-- =========================
-- INSTITUICAO CONFIG
-- =========================
INSERT INTO instituicao_config (
    id_config_faculdade, id_instituicao, valor
) VALUES
(1, 1, '7.0'),
(2, 1, '75%');

-- =========================
-- COORDENADOR CURSO INSTITUICAO
-- =========================
INSERT INTO coordenador_curso_instituicao (
    id_usuario, id_coordenacao, id_instituicao, id_curso
) VALUES
(1, 1, 1, 1),
(2, 2, 2, 2);

-- =========================
-- USUARIO DISCIPLINA
-- =========================
INSERT INTO usuario_disciplina (id_usuario, id_disciplina) VALUES
(1, 1),
(2, 2);

