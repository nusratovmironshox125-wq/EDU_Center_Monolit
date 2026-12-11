# O'zgarishlar tarixi

Format: [Keep a Changelog](https://keepachangelog.com/), versiyalash: [SemVer](https://semver.org/).

## [2.1.0] — 2026-12-11

### Added
- Saytning yuqori panelida O'zbekiston vaqti (timeapi.io) va Toshkent ob-havosi (Open-Meteo) — ADR 0008.
- `info` moduli: `GET /api/v1/time`, `GET /api/v1/weather` (RestClient, kesh, zaxira).

## [2.0.0] — 2026-12-11

EDU_Centor mikroservis loyihasi modulli monolit sifatida qayta yozildi.

### Added
- Bitta Spring Boot 3.5 ilovasi, modullar: auth, academic, learning, media, billing, insight, notification, common.
- Spring Events asosidagi voqealar: `SpringEventPublisher`, `EventDispatcher` (commit'dan keyin) — ADR 0002.
- `group_refs`, `group_students` SQL view'lari va `UserDirectory`/`GroupDirectory` — ADR 0003.
- `LocalFileStorage` (NIO) va HMAC imzoli fayl havolalari — ADR 0004.
- Kvitansiya HTML (FreeMarker) va qarzdorlar CSV eksporti — ADR 0005.
- Email bildirishnomalar (Spring Mail + FreeMarker) — ADR 0006.
- `SlowServiceCallAspect` (AOP): sekin service chaqiruvlarini logga yozadi.
- `DemoDataLoader` (Datafaker): dev profilida demo ma'lumotlar.
- `docker-compose.yml` (Redis, MailHog), IntelliJ `.run/` konfiguratsiyalari.
- Noma'lum endpoint uchun 404 (avval 500 edi).
- Hujjatlar: TZ (SDLC bosqichlari), `docs/solid.md`, ADR 0001–0007.

### Changed
- React frontend: Vite proxy faqat `/api` va `/files`; kvitansiya `.html`, eksport `.csv`.
- Bitta `edu_center` bazasi, bitta schema; Flyway migratsiyalari V1–V9.

### Removed
- API gateway, OpenFeign, outbox va idempotent consumer jadvallari.
- Telegram bot va frontend'dagi Telegram sahifasi.
- WebSocket (STOMP) jonli yangilanishlari.
- MinIO, Zipkin/OpenTelemetry, OpenPDF, Apache POI, Thymeleaf.
