# ADR 0002: Outbox o'rniga Spring Events

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Mikroservislarda voqea yo'qolmasligi uchun outbox jadvali, relay scheduler, OpenFeign orqali yetkazish va
idempotent consumer (`processed_events`) kerak edi. Bitta jarayonda tarmoq yo'q.

## Qaror

- `EventPublisher` interfeysi saqlanadi (DIP), implementatsiyasi `SpringEventPublisher`:
  `ApplicationEventPublisher.publishEvent(new PublishedEvent(topic, envelope))`.
- `EventDispatcher` voqeani `@TransactionalEventListener(phase = AFTER_COMMIT, fallbackExecution = true)` bilan
  oladi va topic'ga obuna bo'lgan har `EventSubscriber` ni alohida `REQUIRES_NEW` tranzaksiyada chaqiradi.
- Outbox, relay, `/internal/events`, `processed_events` jadvallari olib tashlandi.

## Oqibatlar

- Voqea faqat biznes tranzaksiyasi commit bo'lgandan keyin tarqaladi: rollback bo'lsa, xabar ham, hisob ham yo'q.
- Obunachining xatosi asosiy so'rovni buzmaydi, logga yoziladi.
- Ilova commit va obunachi orasida to'xtasa, voqea yo'qoladi. O'quv markazi uchun bu maqbul: oylik hisoblar
  scheduler bilan qayta tekshiriladi (`unique(enrollment_id, period)`), dashboard agregatlari qayta hisoblanadi.
- Testlarda voqealar `@RecordApplicationEvents` bilan tekshiriladi.
