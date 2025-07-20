# GradeMaker - Backend

Este documento descreve a arquitetura, configuração e execução do backend do projeto GradeMaker.

---

## 🚀 Quick Start (Desenvolvimento)

Para subir todo o ambiente de desenvolvimento (Backend, Frontend e Banco de Dados) com hot-reload:

1.  Pré-requisitos: Certifique-se de que Docker e Docker Compose estão instalados.
2.  Execute o comando: Na raiz do projeto, rode o seguinte comando no terminal:
    bash docker-compose -f docker-compose.dev.yml up --build
3.  Acesse os serviços:
    - Backend API: http://localhost:8080
    - Frontend App: http://localhost:3000

---

## ⚙️ Como Executar a Aplicação

A aplicação é totalmente containerizada com Docker para facilitar o ambiente de desenvolvimento.

### Ambiente de Desenvolvimento

Projetado para agilidade, com hot-reload habilitado tanto para o backend quanto para o frontend.

- Arquivo de Configuração: docker-compose.dev.yml
- Para iniciar:
  bash docker-compose -f docker-compose.dev.yml up
- Para forçar uma reconstrução (build) das imagens:
  bash docker-compose -f docker-compose.dev.yml up --build

---

## 🐋 Docker Compose

O projeto utiliza Docker Compose para orquestrar os serviços necessários para o ambiente de desenvolvimento. Abaixo está o conteúdo do arquivo `docker-compose.dev.yml`:

```yaml
services:
  db:
    image: postgres:15
    container_name: bd_igris_dev
    restart: always
    ports:
      - "5433:5432"
    environment:
      POSTGRES_DB: igris
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: 123456
    volumes:
      - postgres_data_dev:/var/lib/postgresql/data
      - ./backend/init:/docker-entrypoint-initdb.d

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile.dev
    container_name: back_igris_dev
    ports:
      - "8080:8080"
    depends_on:
      - db
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/igris
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: 123456
      SPRING_JPA_HIBERNATE_DDL_AUTO: none
      SPRING_DEVTOOLS_RESTART_ENABLED: "true"
    volumes:
      - ./backend:/app
      - ~/.m2:/root/.m2

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile.dev
    container_name: front_igris_dev
    ports:
      - "3000:3000"
    depends_on:
      - backend
    volumes:
      - ./frontend:/app
      - /app/node_modules
    environment:
      - CHOKIDAR_USEPOLLING=true
      - REACT_APP_API_BASE_URL=http://backend:8080
      - HOST=0.0.0.0

volumes:
  postgres_data_dev:
```

---

## 🏛️ Arquitetura do Backend

O projeto segue uma estrutura modular, dividindo as responsabilidades em pacotes de domínio (academico, grade, usuario, etc.) e pacotes de suporte (common, security).

mermaid graph TD A[GradeMaker] --> B[GradeMakerApplication.java] A --> C[academico/] A --> D[common/] A --> E[grade/] A --> F[instituicao/] A --> G[security/] A --> H[usuario/] A --> I[resources/] subgraph "Módulos de Domínio" C --> C1[controller, dto, model, repository, service] E --> E1[controller, dto, model, repository, service] F --> F1[controller, dto, model, repository, service] H --> H1[controller, dto, model, repository, service] end subgraph "Módulos de Suporte" D --> D1[config, exception, infra, notification, response] G --> G1[controllers, filters, config, dto] end I --> I1[application.properties, template-recuperacao.html]

---

## 🔧 Configuração e Uso da API

### Primeiro Acesso e Criação de Usuário

Para que um usuário possa fazer login, são necessários dois passos: criar o usuário e conceder um perfil de acesso.

1.  Criar Usuário via curl:
    bash curl -X POST http://localhost:8080/api/public/usuarios \ -H "Content-Type: application/json" \ -d '{"nome":"Maria","email":"maria@email.com","senha":"123456"}'

2.  Conceder Acesso ao Usuário via curl:
    bash curl -X POST http://localhost:8080/api/public/dar-acesso \ -H "Content-Type: application/json" \ -d '{"usuarioEmail": "maria@email.com", "perfilId": 1, "instituicaoId": 1}'
    > Nota: Sem executar os dois comandos acima, o usuário não conseguirá fazer login no sistema.

---

## 🗄️ Gerenciamento do Banco de Dados

### Script de Inicialização

O banco de dados é populado automaticamente na primeira vez que o container é criado, usando o script localizado em ./backend/init/init.sql. Este script cria as tabelas e insere dados essenciais (perfis, instituições, etc.).

> ⚠️ Importante: Qualquer alteração na estrutura do banco de dados deve ser refletida no arquivo init.sql para garantir a consistência do ambiente.

### Resetando o Banco de Dados

Para limpar todos os dados e forçar a reexecução do script init.sql, use o seguinte comando. Ele remove os containers e o volume de dados associado.

bash docker-compose -f docker-compose.dev.yml down -v

### Acessando o Console do Banco (psql)

- Ambiente de Desenvolvimento:
  bash docker exec -it bd_igris_dev psql -U postgres -d igris
- Dentro do console psql, para listar tabelas:
  sql \dt

---

## 🐛 Solução de Problemas

- Hot-reload do backend não funciona:
  1.  Verifique se o volume - ./backend:/app está mapeado corretamente no docker-compose.dev.yml.
  2.  Confirme se a variável de ambiente SPRING_DEVTOOLS_RESTART_ENABLED está definida como true.
  3.  Reinicie os containers do zero com down -v e up --build.

> Este documento serve como o manual de instruções oficial do projeto. Sinta-se à vontade para atualizá-lo caso descubra novos passos ou informações relevantes.
