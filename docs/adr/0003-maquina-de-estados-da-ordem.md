# ADR 0003 — Máquina de estados da ordem de serviço

**Status:** aceito (fase 3)

## Decisão
As transições permitidas ficam centralizadas no enum `RequestStatus`:

```
PENDING -> ACCEPTED | REJECTED | CANCELLED
ACCEPTED -> IN_PROGRESS | CANCELLED
IN_PROGRESS -> COMPLETED
COMPLETED, REJECTED, CANCELLED: finais
```

- Transição fora do mapa: **409** `invalid-transition`.
- Quem não participa da ordem, ou papel errado para a transição: **403**. ACCEPTED, REJECTED, IN_PROGRESS e COMPLETED são do prestador; CANCELLED é do cliente.
- O `totalPrice` é copiado do serviço na contratação, para que mudar o preço depois não altere ordens antigas.

## Motivos
Uma única fonte de verdade, testável com teste unitário simples (`RequestStatusTest`), e sem `if` espalhado pelos services.
