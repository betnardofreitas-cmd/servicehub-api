# ServiceHub API

API REST em **Java 21 + Spring Boot 3.5** que conecta prestadores de serviço a clientes: cadastro e login com JWT, publicação de serviços, contratação (ordens de serviço), mudança de status e avaliações públicas.

## Como rodar (sem passo manual)

```bash
docker compose up -d --build
```

- API: http://localhost:8090 (teste: `GET http://localhost:8090/api/v1/info`)
- Swagger: http://localhost:8090/swagger-ui.html
- GraphQL: `POST http://localhost:8090/graphql` (GraphiQL em `/graphiql`)

O compose sobe o PostgreSQL 16 e a API. O CORS já libera `http://localhost:5173`, a origem da bancada de testes.

## Endpoints principais (`/api/v1`)

| Método | Rota | Quem |
|---|---|---|
| GET | `/info` | público |
| POST | `/auth/register` | público (PROVIDER ou CLIENT) |
| POST | `/auth/login` | público, devolve `accessToken` |
| POST | `/services` | PROVIDER |
| GET | `/services`, `/services/{id}`, `/services/{id}/reviews` | público |
| POST | `/service-requests` | CLIENT (nasce `PENDING`, `totalPrice` = preço do serviço) |
| GET | `/service-requests`, `/service-requests/{id}` | participantes |
| PATCH | `/service-requests/{id}/status` | prestador: ACCEPTED, REJECTED, IN_PROGRESS, COMPLETED; cliente: CANCELLED |
| POST | `/service-requests/{id}/reviews` | CLIENT da ordem, depois de COMPLETED, uma vez |
| CRUD | `/clients` | ADMIN (fase 1) |
| GET | `/admin/users` | ADMIN |

Os erros seguem **ProblemDetail (RFC 9457)**, `application/problem+json`: sem token → 401 `.../unauthorized`, papel errado → 403 `.../forbidden`, transição inválida → 409 `.../invalid-transition`.

## Segurança
- Senhas com BCrypt; JWT HS256 com `sub` = e-mail e claim `roles`.
- `@PreAuthorize` por papel; dono da ordem verificado no service.
- Bean Validation nos DTOs e sanitização de texto livre (escape de HTML).

## Testes

```bash
mvn test
```

Os testes também rodam no GitHub Actions a cada push. São de quatro tipos:
- unitários com Mockito;
- de controller com MockMvc;
- de integração com H2, incluindo `ServiceFlowIntegrationTest`, que reproduz os 15 passos da bancada;
- unitário da máquina de estados.

## Decisões (ADRs)
- [0001 — GraphQL como endpoint alternativo](docs/adr/0001-graphql-como-endpoint-alternativo.md)
- [0002 — Erros em ProblemDetail](docs/adr/0002-erros-em-problemdetail.md)
- [0003 — Máquina de estados da ordem](docs/adr/0003-maquina-de-estados-da-ordem.md)

## Histórico
Fase 1 (CRUD de clientes) → Aula 8 (Security, BCrypt, validação) → Aula 9 (JWT, papéis, GraphQL) → Aula 10 (testes) → **Fase 3**: marketplace completo, ProblemDetail, Docker da API e CORS.
