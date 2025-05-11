### Estrutura de pastas

```mermaid
graph TD
    A[Api Cadastro] --> B[GradeMakerApplication.java]
    A --> C[academico/]
    C --> C1[controller/]
    C1 --> C1a[CursoController.java]
    C1 --> C1b[DiaSemanaController.java]
    C1 --> C1c[DisciplinaController.java]
    C1 --> C1d[DisciplinaCursoController.java]
    C1 --> C1e[DisponibilidadeController.java]
    C1 --> C1f[MatrizController.java]
    C1 --> C1g[TurmaController.java]
    C1 --> C1h[TurnoController.java]
    C --> C2[dto/]
    C2 --> C2a[CursoDto.java]
    C2 --> C2b[DiaSemanaDto.java]
    C2 --> C2c[DisciplinaCursoDto.java]
    C2 --> C2d[DisciplinaDto.java]
    C2 --> C2e[DisponibilidadeDto.java]
    C2 --> C2f[MatrizDto.java]
    C2 --> C2g[TurmaDto.java]
    C2 --> C2h[TurnoDto.java]
    C --> C3[model/]
    C3 --> C3a[Curso.java]
    C3 --> C3b[DiaSemana.java]
    C3 --> C3c[DisciplinaCurso.java]
    C3 --> C3d[Disciplina.java]
    C3 --> C3e[Disponibilidade.java]
    C3 --> C3f[Matriz.java]
    C3 --> C3g[Turma.java]
    C3 --> C3h[Turno.java]
    C --> C4[repository/]
    C4 --> C4a[CursoRepository.java]
    C4 --> C4b[DiaSemanaRepository.java]
    C4 --> C4c[DisciplinaCursoRepository.java]
    C4 --> C4d[DisciplinaRepository.java]
    C4 --> C4e[DisponibilidadeRepository.java]
    C4 --> C4f[MatrizRepository.java]
    C4 --> C4g[TurmaRepository.java]
    C4 --> C4h[TurnoRepository.java]
    C --> C5[service/]
    C5 --> C5a[CursoService.java]
    C5 --> C5b[DiaSemanaService.java]
    C5 --> C5c[DisciplinaCursoService.java]
    C5 --> C5d[DisciplinaService.java]
    C5 --> C5e[DisponibilidadeService.java]
    C5 --> C5f[InstituicaoConfigService.java]
    C5 --> C5g[MatrizService.java]
    C5 --> C5h[TurmaService.java]
    C5 --> C5i[TurnoService.java]

    A --> D[common/]
    D --> D1[config/]
    D1 --> D1a[CacheConfig.java]
    D1 --> D1b[ConfigSistema.java]
    D1 --> D1c[ConfiguracoesCors.java]
    D --> D2[exception/]
    D2 --> D2a[IdNotFoundException.java]
    D2 --> D2b[ValidationException.java]
    D --> D3[infra/]
    D3 --> D3a[GlobalExceptionHandler.java]
    D --> D4[notification/]
    D4 --> D4a[model/]
    D4a --> D4a1[EmailRecuperacao.java]
    D4 --> D4b[service/]
    D4b --> D4b1[EnviarEmailService.java]
    D4b --> D4b2[GeradorDeLinkService.java]
    D --> D5[response/]
    D5 --> D5a[ApiResponse.java]

    A --> E[grade/]
    E --> E1[controller/]
    E1 --> E1a[GerarGradeController.java]
    E1 --> E1b[GradeController.java]
    E --> E2[dto/]
    E2 --> E2a[AulaDto.java]
    E2 --> E2b[GradeDto.java]
    E2 --> E2c[GradeGeradaDto.java]
    E2 --> E2d[GradeGeradaJavaV1Dto.java]
    E --> E3[model/]
    E3 --> E3a[Grade.java]
    E3 --> E3b[GradeModelV1.java]
    E --> E4[repository/]
    E4 --> E4a[GradeRepository.java]
    E --> E5[service/]
    E5 --> E5a[GerarGradeJavaV1Service.java]
    E5 --> E5b[GerarGradeService.java]
    E5 --> E5c[GradeService.java]

    A --> F[instituicao/]
    F --> F1[controller/]
    F1 --> F1a[ConfigController.java]
    F1 --> F1b[CoordenacaoController.java]
    F1 --> F1c[CoordenadorCursoInstituicaoController.java]
    F1 --> F1d[InstituicaoController.java]
    F --> F2[dto/]
    F2 --> F2a[CoordenacaoDto.java]
    F2 --> F2b[CoordenadorCursoInstituicaoDto.java]
    F2 --> F2c[InstituicaoDto.java]
    F --> F3[model/]
    F3 --> F3a[Config.java]
    F3 --> F3b[Coordenacao.java]
    F3 --> F3c[CoordenadorCursoInstituicao.java]
    F3 --> F3d[InstituicaoConfig.java]
    F3 --> F3e[Instituicao.java]
    F --> F4[repository/]
    F4 --> F4a[ConfigRepository.java]
    F4 --> F4b[CoordenacaoRepository.java]
    F4 --> F4c[CoordenadorCursoInstituicaoRepository.java]
    F4 --> F4d[InstituicaoConfigRepository.java]
    F4 --> F4e[InstituicaoRepository.java]
    F --> F5[service/]
    F5 --> F5a[ConfigService.java]
    F5 --> F5b[CoordenacaoService.java]
    F5 --> F5c[CoordenadorCursoInstituicaoService.java]
    F5 --> F5d[InstituicaoService.java]

    A --> G[security/]
    G --> G1[AuthController.java]
    G --> G2[CustomPermissionEvaluator.java]
    G --> G3[CustomUserDetailService.java]
    G --> G4[dto/]
    G4 --> G4a[AuthRequestDto.java]
    G4 --> G4b[TrocaPerfilRequestDto.java]
    G --> G5[JwtAuthenticationFilter.java]
    G --> G6[JwtUtil.java]
    G --> G7[PublicAuthController.java]
    G --> G8[SecurityAuthorityConfig.java]
    G --> G9[SecurityConfig.java]

    A --> H[usuario/]
    H --> H1[controller/]
    H1 --> H1a[PerfilController.java]
    H1 --> H1b[ProfessorController.java]
    H1 --> H1c[PublicUsuarioController.java]
    H1 --> H1d[UsuarioController.java]
    H1 --> H1e[UsuarioPerfilController.java]
    H --> H2[dto/]
    H2 --> H2a[ConfigDto.java]
    H2 --> H2b[CoordenacaoUsuario.java]
    H2 --> H2c[CurrentUserDto.java]
    H2 --> H2d[InstituicaoConfigDto.java]
    H2 --> H2e[PerfilDto.java]
    H2 --> H2f[SenhaDto.java]
    H2 --> H2g[UsuarioDto.java]
    H2 --> H2h[UsuarioOverViewDto.java]
    H2 --> H2i[UsuarioPerfilDto.java]
    H2 --> H2j[UsuarioProfessorDto.java]
    H2 --> H2k[UsuarioSecurityDto.java]
    H2 --> H2l[UsuarioTrocaSenhaDto.java]
    H --> H3[model/]
    H3 --> H3a[CoordenacaoUsuario.java]
    H3 --> H3b[Perfil.java]
    H3 --> H3c[PerfilEnum.java]
    H3 --> H3d[Usuario.java]
    H3 --> H3e[UsuarioPerfil.java]
    H --> H4[repository/]
    H4 --> H4a[PerfilRepository.java]
    H4 --> H4b[UsuarioPerfilRepository.java]
    H4 --> H4c[UsuarioRepository.java]
    H --> H5[service/]
    H5 --> H5a[PerfilService.java]
    H5 --> H5b[ProfessorService.java]
    H5 --> H5c[UsuarioPerfilService.java]
    H5 --> H5d[UsuarioService.java]

    A --> I[resources/]
    I --> I1[application.properties]
    I --> I2[template-recuperacao.html]
```

### Tabelas do banco de dados
```sql
CREATE TABLE curso (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(255)
);

CREATE TABLE turno (
    id SERIAL PRIMARY KEY ,
    descricao VARCHAR(255),
    ativo INTEGER
);

CREATE TABLE disciplina (
    id SERIAL PRIMARY KEY ,
    nome VARCHAR(255)
);

CREATE TABLE professor (
    id SERIAL PRIMARY KEY ,
    nome VARCHAR(255)
);

CREATE TABLE dia_semana (
    id SERIAL PRIMARY KEY ,
    descricao VARCHAR(255),
    ativo INTEGER
);

CREATE TABLE turma (
    id SERIAL PRIMARY KEY ,
    nome VARCHAR(255),
    semestre INTEGER,
    ano INTEGER,
    id_curso INTEGER,
    id_turno INTEGER,
    FOREIGN KEY (id_curso) REFERENCES curso(id) ON DELETE CASCADE,
    FOREIGN KEY (id_turno) REFERENCES turno(id) ON DELETE CASCADE
);

CREATE TABLE matriz (
    id SERIAL PRIMARY KEY ,
    id_turma INTEGER,
    id_disciplina INTEGER,
    ano INTEGER,
    semestre INTEGER,
    FOREIGN KEY (id_turma) REFERENCES turma(id) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id) ON DELETE CASCADE
);

CREATE TABLE disciplina_curso (
    id SERIAL PRIMARY KEY ,
    id_curso INTEGER,
    id_disciplina INTEGER,
    FOREIGN KEY (id_curso) REFERENCES curso(id) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id) ON DELETE CASCADE
);

CREATE TABLE disponibilidade (
    id SERIAL PRIMARY KEY ,
    semestre INTEGER,
    ano INTEGER,
    id_dia_semana INTEGER,
    id_professor INTEGER,
    id_turno INTEGER,
    id_disciplina INTEGER,
    FOREIGN KEY (id_professor) REFERENCES professor(id) ON DELETE CASCADE,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina(id) ON DELETE CASCADE,
    FOREIGN KEY (id_dia_semana) REFERENCES dia_semana(id) ON DELETE CASCADE,
    FOREIGN KEY (id_turno) REFERENCES turno(id) ON DELETE CASCADE
);

CREATE TABLE grade (
    id SERIAL PRIMARY KEY ,
	id_turma INTEGER,
    seg INTEGER,
    ter INTEGER,
    qua INTEGER,
    qui INTEGER,
    sex INTEGER,
    sab INTEGER,
    versao INTEGER,
    status INTEGER,
	FOREIGN KEY (id_turma) REFERENCES turma(id) ON DELETE CASCADE
);

CREATE TABLE erros (
    id SERIAL PRIMARY KEY,
    versao INTEGER NOT NULL,
    erros VARCHAR(255) NOT NULL
);

CREATE TABLE config (
    id SERIAL PRIMARY KEY,
    campo VARCHAR(255) NOT NULL,
    valor INTEGER NOT NULL
);

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    descricao TEXT
);

CREATE TABLE usuario_roles (
    usuario_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, role_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);



-- ______________________________________

INSERT INTO turno (descricao, ativo) VALUES
('Matutino', 1),   -- 1
('Vespertino', 1), -- 2
('Noturno', 1);    -- 3

INSERT INTO dia_semana (descricao, ativo) VALUES
('Domingo', 1),          -- 1
('Segunda-feira', 1),    -- 2
('Terça-feira', 1),      -- 3
('Quarta-feira', 1),     -- 4
('Quinta-feira', 1),     -- 5
('Sexta-feira', 1),      -- 6
('Sábado', 1);           -- 7

INSERT INTO professor (nome) VALUES
('Alex Delgado Goncalves Casanas'),        -- 1
('Alfredo Manoel de Oliveira Neto'),       -- 2
('Eliel Silva da Cruz'),                   -- 3
('Fernando Antonio Fernandes Anselmo'),    -- 4
('Flavia Maria Alves Lopes'),              -- 5
('Gabriel de Oliveira Alves'),             -- 6
('Gleidson Porto Batista'),                -- 7
('Herbert Antonio Moreira Severino'),      -- 8
('Ione Ferrarini Goulart'),                -- 9
('Kadidja Valeria Reginaldo de Oliveira'), -- 10
('Karla Roberto Sartin'),                  -- 11
('Leonardo Fillipe Marinho Araujo'),       -- 12
('Leticia Toledo Maia Zoby'),              -- 13
('Rafael Soares de Almeida'),              -- 14
('Relyson Lima de Magalhaes Ramos'),       -- 15
('Welton Dias de Lima'),                   -- 16
('Wilson Amaral Martins');                 -- 17

INSERT INTO curso (nome) VALUES
('Ciência da Computação (Bacharelado)'),          -- 1
('CST em Análise e Desenvolvimento de Sistemas'), -- 2
('Engenharia de Software (Bacharelado)'),         -- 3
('Sistemas de Informação (Bacharelado)');         -- 4

INSERT INTO disciplina (nome) VALUES
('Análise e Projeto de Sistemas'),                -- 1
('Análise e Projeto de Sistemas II'),             -- 2
('Ciência de Dados e Aprendizagem de Máquina'),   -- 3
('Computação Gráfica'),                           -- 4
('Engenharia de Software'),                       -- 5
('Estruturas de Dados I'),                        -- 6
('Estruturas de Dados II'),                       -- 7
('Fundamentos de Inteligência Artificial'),       -- 8
('Gestão de Projeto em Sistemas de Informação'),  -- 9
('Gestão de Sistemas de Informação e Métodos'),   -- 10
('Laboratório de Banco de Dados'),                -- 11
('Paradigmas de Linguagens de Programação'),      -- 12
('Programação Para Dispositivos Móveis'),         -- 13
('Programação Web'),                              -- 14
('Projeto de Linguagens de Programação'),         -- 15
('Redes de Computadores'),                        -- 16
('Segurança e Auditoria de Sistemas'),            -- 17
('Sistemas Operacionais'),                        -- 18
('Técnicas de Desenvolvimento de Algoritmos'),    -- 19
('Técnicas de Programação'),                      -- 20
('Teoria Geral da Administração');                -- 21

INSERT INTO disciplina_curso (id_curso, id_disciplina) VALUES
(1, 1),
(1, 3),
(1, 4),
(1, 6),
(1, 7),
(1, 12),
(1, 14),
(1, 15),
(1, 16),
(1, 18),
(1, 19),
(2, 2),
(2, 5),
(2, 13),
(2, 14),
(2, 16),
(2, 18),
(2, 19),
(3, 5),
(3, 14),
(3, 20),
(4, 1),
(4, 5),
(4, 8),
(4, 9),
(4, 10),
(4, 11),
(4, 16),
(4, 17),
(4, 19),
(4, 21);



```
