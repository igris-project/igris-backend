parar e Remover o container (caso exista):
 docker stop sunny-service 
 docker rm sunny-service

Gerar a imagem:
 docker build -f Dockerfile.dev -t sunny:1.3 .
(obs: não esquecer do ponto no final)

colocar o container pra rodar:
docker run -d --name sunny-service -p 8081:8081 sunny:1.3


verificar se está rodando:
docker ps

se não aparecer verificar os logs com :
docker ps -a

teste o sunny individual na rota:http://localhost:8081/sunny


===============

Agora vamos pra rede interna que ligará os dois serviços:

criar a redesemestre


inspecionar ela: 
docker network inspect igris-network

adcionar os containers:
docker network connect igris-network igris_app
 docker network connect igris-network sunny-service

(Obs: se atentem aos nomes dos containers. As variáveis de ambiente do igris apontam pra esses nomes)


Configurada a rede, teste a conexao do sunny com a api principal através da rota:
http://localhost:8080/api/sunny/home

a rota pra geração das grades é:

http://localhost:8080/api/sunny/gerar-grade


ainda essa semana eu finalizo todas as rotas e faço a documentação de cada endpoint.


