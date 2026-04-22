-- Limpeza total e reset de contadores (Desta forma evita conflitos de ID)
TRUNCATE TABLE alocacao_grade, disponibilidade, grade, matriz, turma, usuario_perfil, usuario_disciplina, coordenador_curso_instituicao, coordenacao_vinculo RESTART IDENTITY CASCADE;

-- =========================
-- TURNOS
-- =========================
INSERT INTO turno (id_turno, descricao) VALUES
(1, 'Matutino'),
(2, 'Noturno')
ON CONFLICT (id_turno) DO NOTHING;

-- =========================
-- DIA SEMANA
-- =========================
INSERT INTO dia_semana (id_dia_semana, descricao) VALUES
(1, 'Domingo'),
(2, 'Segunda-feira'),
(3, 'Terça-feira'),
(4, 'Quarta-feira'),
(5, 'Quinta-feira'),
(6, 'Sexta-feira'),
(7, 'Sábado')
ON CONFLICT (id_dia_semana) DO NOTHING;

-- =========================
-- PERFIL
-- =========================
INSERT INTO perfil (id_perfil, nome, descricao) VALUES
(1, 'ACESSO_ADMIN', 'Perfil com acesso de administrador.'),
(2, 'ACESSO_COORDENADOR', 'Perfil de coordenador.'),
(3, 'ACESSO_PROFESSOR', 'Perfil de professor.'),
(4, 'ACESSO_COMUM', 'Perfil default')
ON CONFLICT (id_perfil) DO NOTHING;

-- =========================
-- INSTITUICAO
-- =========================
INSERT INTO instituicao (id_instituicao, nome) VALUES
(1, 'Instituição Teste A'),
(2, 'Instituição Teste B')
ON CONFLICT (id_instituicao) DO NOTHING;

-- =========================
-- CURSO
-- =========================
INSERT INTO curso (id_curso, nome) VALUES
(1, 'ADS'),
(2, 'SI')
ON CONFLICT (id_curso) DO NOTHING;

-- =========================
-- DISCIPLINA
-- =========================
INSERT INTO disciplina (id_disciplina, nome) VALUES
(1, 'Banco de Dados'),
(2, 'Programação')
ON CONFLICT (id_disciplina) DO NOTHING;

-- =========================
-- COORDENACAO
-- =========================
INSERT INTO coordenacao (id_coordenacao, nome) VALUES
(1, 'ADS'),
(2, 'SI')
ON CONFLICT (id_coordenacao) DO NOTHING;

-- =========================
-- USUARIO
-- =========================
INSERT INTO usuario (id_usuario, nome, login, senha) VALUES
(1, 'Professor 1', 'prof1', '123'),
(2, 'Professor 2', 'prof2', '123')
ON CONFLICT (id_usuario) DO NOTHING;

-- =========================
-- USUARIO PERFIL
-- =========================
INSERT INTO usuario_perfil (id_usuario, id_perfil, id_instituicao, email_usuario, ativo) VALUES
(1, 2, 1, 'prof1', TRUE),
(2, 3, 1, 'prof2', TRUE)
ON CONFLICT (id_usuario, id_perfil, id_instituicao) DO NOTHING;

-- =========================
-- CATEGORIAS FEEDBACK
-- =========================
INSERT INTO categorias_feedback (id, nome, descricao) VALUES
(1, 'Qualidade', 'Qualidade da disciplina'),
(2, 'Didática', 'Didática do professor')
ON CONFLICT (id) DO NOTHING;

-- =========================
-- DISCIPLINA CURSO
-- =========================
INSERT INTO disciplina_curso (id_curso, id_disciplina) VALUES
(1, 1),
(2, 2)
ON CONFLICT (id_curso, id_disciplina) DO NOTHING;

-- =========================
-- TURMA
-- =========================
INSERT INTO turma (id_turma, nome, semestre, ano, id_curso, id_turno, id_instituicao) VALUES
(1, 'Turma A', 1, 2026, 1, 1, 1),
(2, 'Turma B', 1, 2026, 2, 2, 1)
ON CONFLICT (id_turma) DO NOTHING;

-- =========================
-- MATRIZ
-- =========================
INSERT INTO matriz (id_turma, id_disciplina) VALUES
(1, 1),
(2, 2)
ON CONFLICT (id_turma, id_disciplina) DO NOTHING;

-- =========================
-- DISPONIBILIDADE
-- =========================
INSERT INTO disponibilidade (id_usuario, id_dia_semana, id_turno, semestre, ano, id_instituicao) VALUES
(1, 1, 1, 1, 2026, 1),
(2, 2, 2, 1, 2026, 1)
ON CONFLICT (id_usuario, id_dia_semana, id_turno, semestre, ano, id_instituicao) DO NOTHING;

-- =========================
-- COORDENACAO VINCULO
-- =========================
INSERT INTO coordenacao_vinculo (id_usuario, id_coordenacao, id_instituicao) VALUES
(1, 1, 1),
(2, 2, 2)
ON CONFLICT (id_usuario, id_coordenacao, id_instituicao) DO NOTHING;

-- =========================
-- GRADE
-- =========================
INSERT INTO grade (id_grade, id_coordenacao, id_instituicao, ano, semestre, ativo) VALUES
('g1', 1, 1, 2026, 1, TRUE),
('g2', 2, 2, 2026, 1, TRUE)
ON CONFLICT (id_grade) DO NOTHING;

-- =========================
-- ALOCACAO_GRADE (Ajustado)
-- =========================
INSERT INTO alocacao_grade (
    id_alocacao, id_turma, id_matriz, id_disponibilidade, id_disciplina, id_dia_semana, id_grade, status
) VALUES
(1, 1, 1, 1, 1, 1, 'g1', 'OK'),
(2, 2, 2, 2, 2, 2, 'g2', 'OK')
ON CONFLICT (id_alocacao) DO NOTHING;

-- =========================
-- LINK
-- =========================
INSERT INTO tipo_link (id_tipo_link, descricao, endpoint) VALUES
(1, 'Google', '/google'),
(2, 'YouTube', '/youtube')
ON CONFLICT (id_tipo_link) DO NOTHING;

-- =========================
-- CONFIG SISTEMA
-- =========================
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('tema', 'Tema do sistema', 'dark'),
('timeout', 'Timeout sessão', '30')
ON CONFLICT (id_config_sistema) DO NOTHING;

-- =========================
-- CONFIG FACULDADE
-- =========================
INSERT INTO config_faculdade (campo, descricao) VALUES
('nota_minima', 'Nota mínima aprovação'),
('frequencia', 'Frequência mínima')
ON CONFLICT (id_config_faculdade) DO NOTHING;

-- =========================
-- INSTITUICAO CONFIG
-- =========================
INSERT INTO instituicao_config (id_config_faculdade, id_instituicao, valor) VALUES
(1, 1, '7.0'),
(2, 1, '75%')
ON CONFLICT (id_config_faculdade, id_instituicao) DO NOTHING;

-- =========================
-- COORDENADOR CURSO INSTITUICAO
-- =========================
INSERT INTO coordenador_curso_instituicao (id_usuario, id_coordenacao, id_instituicao, id_curso) VALUES
(1, 1, 1, 1),
(2, 2, 2, 2)
ON CONFLICT (id_usuario, id_coordenacao, id_instituicao, id_curso) DO NOTHING;

-- =========================
-- USUARIO DISCIPLINA
-- =========================
INSERT INTO usuario_disciplina (id_usuario, id_disciplina) VALUES
(1, 1),
(2, 2)
ON CONFLICT (id_usuario, id_disciplina) DO NOTHING;