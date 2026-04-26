DELETE FROM config_sistema;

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

-- == Configurações gerais do sistema ==
INSERT INTO config_sistema (campo, descricao, valor) VALUES
('sistema.limite_conexao', 'Limite de conexões simultâneas', '100'),
('sistema.idioma', 'Idioma do sistema', 'pt-BR'),
('sistema.modo_manutencao', 'Indica se o sistema está em manutenção', 'false');
