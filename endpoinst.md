# Documentação de Endpoints da API

## 1. **[Dia da semana]**

**Método:** `GET`  
**URL:** `/api/dia-semana`  
**Descrição:** Retorna os dias da semana em sequência com seu id e nome.


### Exemplo de Requisição

```bash
curl -X [GET] "http://localhost:8080/api/dia-semana" ``

### Exemplo de Resposta

**Código de Status:** `200 OK`

```json
{
  "status": 200,
  "message": "Dias da semana encontradas com sucesso",
  "timestamp": "2025-07-18T22:17:06.834834752Z",
  "data": [
    {
      "idDiaSemana": 1,
      "descricao": "Domingo"
    },
    {
      "idDiaSemana": 2,
      "descricao": "Segunda-feira"
    },
    {
      "idDiaSemana": 3,
      "descricao": "Terça-feira"
    },
    {
      "idDiaSemana": 4,
      "descricao": "Quarta-feira"
    },
    {
      "idDiaSemana": 5,
      "descricao": "Quinta-feira"
    },
    {
      "idDiaSemana": 6,
      "descricao": "Sexta-feira"
    },
    {
      "idDiaSemana": 7,
      "descricao": "Sábado"
    }
  ],
  "metadata": {
    "count": 7
  }
}

```

## 1. **[Turno]**

**Método:** `GET`  
**URL:** `/api/turno`  
**Descrição:** Retorna os turnos cadastrados.


### Exemplo de Requisição

```bash
curl -X [GET] "http://localhost:8080/api/turno" ```

### Exemplo de Resposta

**Código de Status:** `200 OK`

### Exemplo de Resposta

**Código de Status:** `200 OK`

```json
{
  "status": 200,
  "message": "Turnos encontradas com sucesso",
  "timestamp": "2025-07-18T22:37:21.639959949Z",
  "data": [
    {
      "id": 1,
      "descricao": "Matutino"
    },
    {
      "id": 2,
      "descricao": "Vespertino"
    },
    {
      "id": 3,
      "descricao": "Noturno"
    }
  ],
  "metadata": {
    "count": 3
  }
}
```

