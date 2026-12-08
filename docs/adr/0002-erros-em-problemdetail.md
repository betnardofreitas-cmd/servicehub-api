# ADR 0002 — Erros no padrão ProblemDetail (RFC 9457)

**Status:** aceito (fase 3); substitui o formato próprio `ApiError` das fases 1 e 2

## Contexto
O contrato da disciplina exige erros como `application/problem+json`. Antes cada erro saía num formato próprio (`ApiError`).

## Decisão
Todas as respostas de erro usam `ProblemDetail`, com `type` estável terminando num slug:
`unauthorized` (401), `forbidden` (403), `not-found` (404), `invalid-transition` (409),
`conflict` (409), `email-already-exists` (409), `validation-error` (400, com `details` por campo).

## Motivos
- Padrão da indústria, já suportado nativamente pelo Spring 6.
- O `type` permite ao front tratar cada erro sem depender do texto da mensagem.
- 401 e 403 gerados pelo Spring Security (filtro) e pelo `@PreAuthorize` (controller) saem no mesmo formato.

## Consequências
Os testes que verificavam `$.message` passaram a verificar `$.detail`.
