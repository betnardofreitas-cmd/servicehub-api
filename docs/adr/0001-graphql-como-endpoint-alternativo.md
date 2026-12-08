# ADR 0001 — GraphQL como endpoint alternativo (em vez de gRPC)

**Status:** aceito (fase 2)

## Contexto
A disciplina pedia um endpoint alternativo ao REST. As opções eram GraphQL e gRPC.

## Decisão
Usar GraphQL em `POST /graphql`, no mesmo servidor HTTP da API.

## Motivos
- gRPC exigiria outra porta, compilação de `.proto`, stubs gerados e um interceptor próprio para validar o JWT, duplicando a segurança.
- GraphQL passa pela mesma `SecurityFilterChain`, pelo mesmo `JwtAuthFilter` e aceita `@PreAuthorize`.
- Reaproveita os services, com validação, sanitização e regras de negócio.
- O cliente pede só os campos de que precisa, sem over-fetching.

## Consequências
Perdemos a vantagem de performance do gRPC, que não faz diferença num monólito desse tamanho.
