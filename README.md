# Sistema de Reserva de Salas e Equipamentos

Aplicacao distribuida com microsservicos para a disciplina de Sistemas Distribuidos (ADS, IFBA Eunapolis). Projeto refatorado a partir de um monolito Spring Boot de agendamento de salas.

## Estado atual (etapas 2 a 5 e interface web)

- Interface web React integrada, apontando para o gateway (R7)
- Gateway (entrada unica) roteando para Recursos, Reservas e Notificacoes
- Servico Recursos (salas e equipamentos) com banco proprio
- Servico Reservas (reservas, conflitos, check-in e check-out) com banco proprio
- Servico Notificacoes consumindo eventos da fila, com banco proprio
- Reservas consulta Recursos por REST ao criar uma reserva (comunicacao sincrona)
- Reservas publica o evento ReservaCriada no RabbitMQ e o Notificacoes consome sozinho (comunicacao assincrona)
- Controle de concorrencia na criacao de reserva, com trava por sala e data
- Tolerancia a falhas: timeout, retry e resposta 503 tratada quando o Recursos nao responde; consumidor com retry e a fila guardando a mensagem quando o Notificacoes esta fora
- Postgres (um banco logico por servico) e RabbitMQ no docker-compose
- Health check em cada servico

Proxima etapa: rodar e documentar os seis testes obrigatorios e montar o relatorio final.

## Arquitetura

```
Front (React)  ->  API Gateway (8080)  ->  Recursos (8081)   ->  Banco recursos_db
                                           Reservas (8082)   ->  Banco reservas_db
                                               |  (REST ao Recursos ao criar reserva)
                                               |  (publica ReservaCriada)
                                               v
                                           RabbitMQ  ->  Notificacoes (8083)  ->  Banco notificacoes_db
```

## Pre-requisitos

- Docker e Docker Compose
- Para rodar um servico fora do container: Java 21 e Maven

## Como executar

Na raiz do projeto:

```
cp .env.example .env
docker compose up --build
```

O primeiro build baixa as dependencias e leva alguns minutos. Servicos no ar:

- Interface web: http://localhost:5173 (faca login com qualquer email e senha, a sessao e local nesta versao)
- Gateway: http://localhost:8080
- Recursos (direto): http://localhost:8081
- RabbitMQ (painel): http://localhost:15672 (usuario e senha guest)
- Postgres: localhost:5432 (usuario e senha admin)

## Como verificar

Health check do Recursos:

```
curl http://localhost:8081/actuator/health
```

Listar salas (via gateway, que repassa ao Recursos):

```
curl http://localhost:8080/v1/salas
```

Criar uma sala:

```
curl -X POST http://localhost:8080/v1/salas \
  -H "Content-Type: application/json" \
  -d '{"nome":"Sala 101","capacidade":20,"localizacao":"Bloco A"}'
```

Buscar uma sala por id:

```
curl http://localhost:8080/v1/salas/{idSala}
```

O servico ja vem com tres salas de exemplo (Laboratorio 1, Sala de reuniao, Auditorio), criadas na primeira subida.

## Servicos e portas

| Servico | Porta | Banco | Responsabilidade |
|---|---|---|---|
| gateway | 8080 | - | Entrada unica e roteamento |
| frontend | 5173 | - | Interface web React (login, salas, reservas) |
| recursos-service | 8081 | recursos_db | Catalogo de salas e equipamentos |
| reservas-service | 8082 | reservas_db | Reservas, conflitos e check-in/out |
| notificacoes-service | 8083 | notificacoes_db | Consome eventos e registra notificacoes |

## Endpoints do Recursos

| Metodo | Rota | Descricao |
|---|---|---|
| GET | /v1/salas | Lista salas |
| GET | /v1/salas/{idSala} | Busca sala por id |
| POST | /v1/salas | Cria sala |
| DELETE | /v1/salas/{idSala} | Remove sala |

## Endpoints do Reservas

| Metodo | Rota | Descricao |
|---|---|---|
| POST | /v1/reserva/sala/{salaId} | Cria reserva (consulta Recursos por REST) |
| GET | /v1/reserva | Lista reservas |
| GET | /v1/reserva/sala/{salaId} | Lista reservas de uma sala |
| DELETE | /v1/reserva/{reservaId} | Cancela reserva |
| PATCH | /v1/reserva/{reservaId}/check-in | Check-in |
| PATCH | /v1/reserva/{reservaId}/check-out | Check-out |

Exemplo de criacao (troque o salaId por um id real vindo de GET /v1/salas):

```
curl -X POST http://localhost:8080/v1/reserva/sala/COLE_O_ID_DA_SALA \
  -H "Content-Type: application/json" \
  -d '{"dataReserva":"2026-12-10","horaInicio":"09:00:00","horaFim":"10:00:00","numeroPessoas":5,"nomeCliente":"Maria","contatoCliente":"maria@exemplo.com"}'
```

Se o numero de pessoas passar da capacidade da sala, ou o horario conflitar com outra reserva, a resposta e 409.

## Como testar a concorrencia

Dispare duas criacoes iguais ao mesmo tempo (mesma sala, data e horario). Uma volta 201 e a outra 409. Em bash (Git Bash ou WSL):

```
ID=COLE_O_ID_DA_SALA
BODY='{"dataReserva":"2026-12-10","horaInicio":"14:00:00","horaFim":"15:00:00","numeroPessoas":2}'
curl -s -o /dev/null -w "%{http_code}\n" -X POST http://localhost:8080/v1/reserva/sala/$ID -H "Content-Type: application/json" -d "$BODY" &
curl -s -o /dev/null -w "%{http_code}\n" -X POST http://localhost:8080/v1/reserva/sala/$ID -H "Content-Type: application/json" -d "$BODY" &
wait
```

No PowerShell puro isso nao roda em paralelo com `&`. Use Git Bash, ou abra dois terminais e dispare quase junto, ou use PowerShell 7 com ForEach-Object -Parallel.

## Endpoint do Notificacoes

| Metodo | Rota | Descricao |
|---|---|---|
| GET | /v1/notificacoes | Lista as notificacoes geradas a partir dos eventos |

## Como testar o fluxo assincrono

Crie uma reserva (POST em /v1/reserva/sala/{salaId}) e, logo depois, liste as notificacoes:

```
curl.exe http://localhost:8080/v1/notificacoes
```

Deve aparecer uma notificacao do tipo RESERVA_CRIADA para aquela reserva. O Reservas publicou o evento na fila e o Notificacoes consumiu sozinho, sem o Reservas chamar o Notificacoes diretamente.

Para mostrar a independencia (o evento espera na fila enquanto o consumidor esta fora), derrube so o Notificacoes, crie uma reserva e depois suba o Notificacoes de novo:

```
docker compose stop notificacoes-service
# crie uma reserva via POST em /v1/reserva/sala/{salaId}
docker compose start notificacoes-service
curl.exe http://localhost:8080/v1/notificacoes
```

A reserva e criada normalmente mesmo com o Notificacoes fora, e quando ele volta consome a mensagem que ficou guardada na fila. Da para acompanhar a fila tambem no painel do RabbitMQ em http://localhost:15672.

## Tolerancia a falhas e observabilidade

Resiliencia aplicada:

- Chamada sincrona ao Recursos com timeout (conexao 2s, leitura 3s) e ate 2 tentativas; se ainda falhar, o Reservas responde 503 tratado em vez de travar
- Fila duravel: com o Notificacoes fora do ar, o evento fica guardado e e consumido quando o servico volta
- Consumidor com retry (ate 3 tentativas) em falha transitoria ao processar o evento
- Health check em todos os servicos via /actuator/health, com detalhes de banco e RabbitMQ
- Logs em cada etapa (criacao, chamada REST, publicacao e consumo do evento) para acompanhar o fluxo

## Como testar a tolerancia a falha

Derrube so o Recursos e tente criar uma reserva. O Reservas responde 503 tratado, em vez de travar:

```
docker compose stop recursos-service
curl -i -X POST http://localhost:8080/v1/reserva/sala/00000000-0000-0000-0000-000000000000 -H "Content-Type: application/json" -d '{"dataReserva":"2026-12-10","horaInicio":"09:00:00","horaFim":"10:00:00","numeroPessoas":2}'
docker compose start recursos-service
```

## Autenticacao

Nesta versao a interface usa uma sessao local: o login aceita qualquer email e senha e guarda a sessao no proprio navegador, sem um servico de auth no backend. A proposta preve a autenticacao no gateway como um servico dedicado numa etapa futura. As telas de salas e reservas funcionam normalmente sobre essa sessao local.

## Observacao sobre versoes

Os servicos novos usam Spring Boot 3.3.5 e Java 21, com Spring Cloud 2023.0.3 no gateway. Sao versoes estaveis e independentes do monolito original (que usava Spring Boot 4). Cada servico e um processo separado e pode ser reiniciado sem derrubar os demais.
