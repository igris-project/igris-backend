-- ========= INSERÇÃO DE DADOS BÁSICOS E DE CONFIGURAÇÃO =========



-- == Configurações do Sunny ==
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('sunny.tamanho_populacao', 'Tamanho da população do algoritmo Sunny', '100'),
('sunny.numero_geracoes', 'Número de gerações do algoritmo Sunny', '200'),
('sunny.taxa_crossover', 'Taxa de crossover do algoritmo Sunny', '0.8'),
('sunny.taxa_mutacao', 'Taxa de mutação do algoritmo Sunny', '0.05'),
('sunny.taxa_elitismo', 'Taxa de elitismo do algoritmo Sunny', '0.1'),
('sunny.tamanho_torneio', 'Tamanho do torneio no algoritmo Sunny', '5'),
('sunny.penalidade_conflito', 'Penalidade aplicada para conflitos na grade', '10'),
('sunny.pontuacao_base', 'Pontuação base para avaliação de soluções', '100'),
('sunny.bonus_diversidade', 'Bônus aplicado para diversidade de soluções', '20');


-- Configurações do algoritmo Morpheus
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('morpheus.tamanho_populacao', 'Tamanho da população do algoritmo Morpheus', '100'),
('morpheus.numero_geracoes', 'Número de gerações do algoritmo Morpheus', '200'),
('morpheus.taxa_crossover', 'Taxa de crossover do algoritmo Morpheus', '0.8'),
('morpheus.taxa_mutacao', 'Taxa de mutação do algoritmo Morpheus', '0.05'),
('morpheus.taxa_elitismo', 'Taxa de elitismo do algoritmo Morpheus', '0.1'),
('morpheus.tamanho_torneio', 'Tamanho do torneio no algoritmo Morpheus', '5'),
('morpheus.penalidade_conflito', 'Penalidade aplicada para conflitos na grade (Morpheus)', '10'),
('morpheus.pontuacao_base', 'Pontuação base para avaliação de soluções (Morpheus)', '100'),
('morpheus.bonus_diversidade', 'Bônus aplicado para diversidade de soluções (Morpheus)', '20');


-- Configurações do algoritmo Rocket
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('rocket.tamanho_populacao', 'Tamanho da população do algoritmo Rocket', '100'),
('rocket.numero_geracoes', 'Número de gerações do algoritmo Rocket', '200'),
('rocket.taxa_crossover', 'Taxa de crossover do algoritmo Rocket', '0.8'),
('rocket.taxa_mutacao', 'Taxa de mutação do algoritmo Rocket', '0.05'),
('rocket.taxa_elitismo', 'Taxa de elitismo do algoritmo Rocket', '0.1'),
('rocket.tamanho_torneio', 'Tamanho do torneio no algoritmo Rocket', '5'),
('rocket.penalidade_conflito', 'Penalidade aplicada para conflitos na grade (Rocket)', '10'),
('rocket.pontuacao_base', 'Pontuação base para avaliação de soluções (Rocket)', '100'),
('rocket.bonus_diversidade', 'Bônus aplicado para diversidade de soluções (Rocket)', '20');


-- == Configurações gerais do sistema ==
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('sistema.limite_conexao', 'Limite de conexões simultâneas', '100'),
('sistema.idioma', 'Idioma do sistema', 'pt-BR'),
('sistema.modo_manutencao', 'Indica se o sistema está em manutenção', 'false');



INSERT INTO turno (id_turno, descricao) VALUES
(1, 'Matutino'),
(2, 'Vespertino'),
(3, 'Noturno');

INSERT INTO dia_semana (id_dia_semana, descricao) VALUES
(1, 'Domingo'), -- Domingo geralmente não é um dia letivo.
(2, 'Segunda-feira'),
(3, 'Terça-feira'),
(4, 'Quarta-feira'),
(5, 'Quinta-feira'),
(6, 'Sexta-feira'),
(7, 'Sábado');

INSERT INTO perfil (id_perfil, nome, descricao) VALUES
(1, 'ACESSO_INSTITUICAO', 'Perfil com acesso de administrador da instituição, gerencia coordenadores, cursos e turmas.'),
(2, 'ACESSO_COORDENADOR', 'Perfil de coordenador, com permissões de gerenciamento de cursos, turmas e professor'),
(3, 'ACESSO_PROFESSOR', 'Perfil de professor, com permissões de preencher disponibilidades e consultar grades aprovadas'),
(4, 'ACESSO_MASTER', 'Perfil de desenvolvedor do sistema'),
(5, 'ACESSO_COMUM', 'Perfil default dos novos usuários da aplicação só podendo ver páginas básicas');

INSERT INTO config_faculdade (campo, descricao) VALUES
('peso_conflito_dia_seguinte', 'Penalidade aplicada ao professor com aulas em dias consecutivos'),
('peso_conflito_aula_mesmo_dia_turnos_distintos', 'Penalidade por alocar aulas em turnos diferentes no mesmo dia para o mesmo professor'),
('peso_conflito_sobrecarga_professor', 'Penalidade por exceder o número máximo de aulas no mesmo dia para o professor'),
('peso_conflito_semana_desbalanceada', 'Penalidade para distribuição irregular de aulas ao longo da semana'),
('estilo_tema', 'Definirá se o tema da aplicação será escuro ou claro'),
('estilo_cor_principal', 'Cor principal da interface');


-- ========= INSERÇÃO DE DADOS =========

INSERT INTO instituicao (id_instituicao, nome, ativo) VALUES
(1, 'GRADE MAKER', TRUE),
(2, 'UDF Centro-Universitário', TRUE),
(3, 'IESB', TRUE),
(4, 'UNB', FALSE),
(5, 'UNICEUB', TRUE);


-- ========= INSERTS DO ADMINISTRADOR =========
INSERT INTO usuario (id_usuario, nome, apelido, login, senha) VALUES
(1, 'Admin Igris', 'admin', 'admin.igris', 'default'),
(2, 'Weslley Wilker Oliveira da Costa', 'Wilker', 'wilker.monkiz', 'default'),
(3, 'João Pedro Marques Boa Sorte Soares', 'jp', 'jp.boasorte', 'default'),
(4, 'Anderson Gabriel da Silva Campos', 'anderson', 'anderson.dutste', 'default'),
(5, 'João Victor Vieira Matos', 'Victor', 'joao.victor', 'default');

INSERT INTO usuario_perfil (id_usuario, id_perfil, id_instituicao, email_usuario, ativo) VALUES
-- Admin Igris na Instituicao 1 (GRADE MAKER)
(1, 1, 1, 'admin.igris@udf.edu.br', true),
(1, 2, 1, 'admin.igris@udf.edu.br', true),
(1, 3, 1, 'admin.igris@udf.edu.br', true),
(1, 4, 1, 'admin.igris@udf.edu.br', true),
-- Admin Igris na Instituicao 2 (UDF)
(1, 1, 2, 'admin.igris@udf.edu.br', true),
(1, 2, 2, 'admin.igris@udf.edu.br', true),
(1, 3, 2, 'admin.igris@udf.edu.br', true),
(1, 4, 2, 'admin.igris@udf.edu.br', true),
(1, 5, 2, 'admin.igris@udf.edu.br', true),
-- Admin Igris na Instituicao 3 (IESB)
(1, 1, 3, 'admin.igris@udf.edu.br', true),
(1, 2, 3, 'admin.igris@udf.edu.br', true),
(1, 3, 3, 'admin.igris@udf.edu.br', true),
(1, 4, 3, 'admin.igris@udf.edu.br', true),
(1, 5, 3, 'admin.igris@udf.edu.br', true),
-- Admin Igris na Instituicao 4 (UNB - Inativo)
(1, 1, 4, 'admin.igris@udf.edu.br', true),
(1, 2, 4, 'admin.igris@udf.edu.br', true),
(1, 3, 4, 'admin.igris@udf.edu.br', true),
(1, 4, 4, 'admin.igris@udf.edu.br', true),
(1, 5, 4, 'admin.igris@udf.edu.br', true),
-- Admin Igris na Instituicao 5 (UNICEUB)
(1, 1, 5, 'admin.igris@udf.edu.br', true),
(1, 2, 5, 'admin.igris@udf.edu.br', true),
(1, 3, 5, 'admin.igris@udf.edu.br', true),
(1, 4, 5, 'admin.igris@udf.edu.br', true),
(1, 5, 5, 'admin.igris@udf.edu.br', true),
(2, 1, 1, 'weslleywilker10@gmail.com', true),
(3, 1, 1, 'joaoboasorte1579@gmail.com', true),
(4, 1, 1, 'ab13022004@gmail.com', true),
(5, 1, 1, 'joaovictor27032004udf@gmail.com', true);


-- Inserção de categorias de feedback padrão
INSERT INTO categorias_feedback (nome, descricao) VALUES
('Bug', 'Relato de erro ou problema no sistema'),
('Melhoria', 'Sugestão de melhoria ou nova funcionalidade'),
('Elogio', 'Feedback positivo sobre o sistema'),
('Crítica', 'Crítica construtiva sobre funcionalidades'),
('Suporte', 'Solicitação de ajuda ou suporte técnico');


INSERT INTO tipo_link (descricao, endpoint) VALUES
('Cadastrar novo usuário', '/public/usuarios/link/cadastro-professor/'),
('Trocar senha', '/public/auth/trocar-senha/');





SELECT setval(pg_get_serial_sequence('config_sistema', 'id_config_sistema'), COALESCE(MAX(id_config_sistema), 1)) FROM config_sistema;
SELECT setval(pg_get_serial_sequence('turno', 'id_turno'), COALESCE(MAX(id_turno), 1)) FROM turno;
SELECT setval(pg_get_serial_sequence('dia_semana', 'id_dia_semana'), COALESCE(MAX(id_dia_semana), 1)) FROM dia_semana;
SELECT setval(pg_get_serial_sequence('perfil', 'id_perfil'), COALESCE(MAX(id_perfil), 1)) FROM perfil;
SELECT setval(pg_get_serial_sequence('config_faculdade', 'id_config_faculdade'), COALESCE(MAX(id_config_faculdade), 1)) FROM config_faculdade;
SELECT setval(pg_get_serial_sequence('instituicao', 'id_instituicao'), COALESCE(MAX(id_instituicao), 1)) FROM instituicao;
SELECT setval(
    pg_get_serial_sequence('usuario', 'id_usuario'),
    COALESCE(MAX(id_usuario), 1)
)
FROM usuario;
SELECT setval(pg_get_serial_sequence('usuario_perfil', 'id_usuario_perfil'), COALESCE(MAX(id_usuario_perfil), 1)) FROM usuario_perfil;
SELECT setval(pg_get_serial_sequence('categorias_feedback', 'id'), COALESCE(MAX(id), 1)) FROM categorias_feedback;
SELECT setval(pg_get_serial_sequence('tipo_link', 'id_tipo_link'), COALESCE(MAX(id_tipo_link), 1)) FROM tipo_link;


