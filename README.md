# EDU Center (monolit)

O'quv markazini boshqarish platformasi: guruhlar, davomat, vazifalar, testlar, baholar, video darslar, to'lovlar,
dashboardlar va o'quvchining kursni tashlab ketish xavfini oldindan ko'rsatuvchi **xavf radari**.

Bu oldingi [EDU_Centor](https://github.com/nusratovmironshox125-wq/EDU_Centor) mikroservis loyihasining
**modulli monolit** ko'rinishi: bitta Spring Boot ilovasi + React frontend. Telegram bot, gateway, Kafka/outbox,
MinIO va Zipkin olib tashlangan; faqat o'quv dasturidagi texnologiyalar ishlatilgan.

- Texnik topshiriq (SDLC bosqichlari bo'yicha): [TZ.md](TZ.md)
- SOLID loyihada qanday qo'llangan: [docs/solid.md](docs/solid.md)
- Arxitektura qarorlari: [docs/adr](docs/adr)
- Modullar orasidagi voqealar: [docs/events.md](docs/events.md)

## Arxitektura

```
React (:3000) ──▶ Spring Boot (:8080)
                   auth · academic · learning · media · billing · insight · notification · common
                          │
        PostgreSQL edu_center · Redis (kesh) · MailHog (dev email) · uploads/ (fayllar)
```

Har modul bir xil tuzilgan: `controller → service (interfeys) → service/impl → repository → entity`, `dto`,
`domain` (Spring'siz hisob-kitoblar). Modullar bir-birining repository'siga tegmaydi: service interfeysi,
`UserDirectory`/`GroupDirectory` yoki Spring Events orqali ishlaydi.

## Texnologiyalar

Java 21 · Spring Boot 3.5 (Web, RestClient, Validation, Data JPA, Security + JWT, Cache + Redis, Mail + FreeMarker, AOP,
Scheduling, Async) · PostgreSQL · Flyway · springdoc-openapi · Lombok · MapStruct · Datafaker ·
JUnit 5, Mockito, Testcontainers · React 19, TypeScript, Vite.

## Kerakli dasturlar

| Dastur | Izoh |
|---|---|
| JDK 21 | IntelliJ IDEA: *File → Project Structure → SDK* |
| PostgreSQL 15+ | kompyuterda, `localhost:5432` |
| Docker Desktop | Redis va MailHog uchun, hamda testlar (Testcontainers) uchun |
| Node.js 20+ (LTS) | frontend uchun |
| IntelliJ IDEA | Ultimate'da Spring Boot va npm run konfiguratsiyalari tayyor |

## Ishga tushirish (Windows, IntelliJ IDEA)

1. **Baza.** pgAdmin yoki `psql` da:
   ```sql
   CREATE DATABASE edu_center;
   ```
   Jadvallarni Flyway birinchi ishga tushishda o'zi yaratadi.

2. **Sozlamalar.** Loyiha papkasida:
   ```bat
   copy .env.example .env
   ```
   `.env` ichida `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (kamida 32 belgi), `SEED_ADMIN_PASSWORD`,
   `DEMO_PASSWORD` ni to'ldiring. `.env` hech qachon commit qilinmaydi.

3. **Redis va MailHog:**
   ```bat
   docker compose up -d
   ```
   Xatlar `http://localhost:8025` da ko'rinadi. Redis o'chiq bo'lsa ham ilova ishlaydi (keshsiz).

4. **Backend.** IntelliJ'da `pom.xml` → *Open as Project*. Yuqoridagi ro'yxatdan
   **EduCenterApplication (dev)** ni tanlab ▶ bosing (konfiguratsiya `.run/` papkasida, `dev` profili).
   Yoki terminalda:
   ```bat
   mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
   ```
   - Swagger: <http://localhost:8080/swagger-ui.html> (o'ng yuqorida modul guruhini tanlang, "Authorize" ga token qo'ying)
   - Loglar: `logs/edu-center.log`

5. **Frontend.** IntelliJ'da **frontend (npm run dev)** konfiguratsiyasi, yoki:
   ```bat
   cd frontend
   npm ci
   npm run dev
   ```
   Brauzerda: <http://localhost:3000>. Vite `/api` va `/files` so'rovlarini `:8080` ga yo'naltiradi.

## Demo akkauntlar (`dev` profili)

Birinchi ishga tushishda baza bo'sh bo'lsa yaratiladi.

| Rol | Login | Parol |
|---|---|---|
| Admin | `+998900000001` | `.env` dagi `SEED_ADMIN_PASSWORD` |
| Ustoz | `teacher1@demo.uz` … `teacher3@demo.uz` | `DEMO_PASSWORD` |
| O'quvchi | `student1@demo.uz` … `student18@demo.uz` | `DEMO_PASSWORD` |
| Ota-ona | `parent1@demo.uz` … `parent6@demo.uz` (1–6-o'quvchilarning ota-onasi) | `DEMO_PASSWORD` |

Demo ma'lumotlarni o'chirish uchun `.env` da `DEMO_DATA=false`.

## Testlar

Docker Desktop yoqilgan bo'lishi kerak (integratsion testlar Testcontainers PostgreSQL'da ishlaydi, sizning
`edu_center` bazangizga tegmaydi).

```bat
mvnw.cmd test
cd frontend && npm test
```

Natija: backend 310 test, frontend 25 test.

## Loyiha tuzilmasi

```
src/main/java/uz/educenter/
├── auth/           login, JWT, foydalanuvchilar, ota-ona bog'lanishi
├── academic/       yo'nalish, baholash sxemasi, kurs, guruh, enrollment, dars, davomat
├── learning/       vazifa, topshirish, test, baho
├── media/          material, video, ko'rish progressi
├── billing/        tarif, oylik hisob, to'lov, chegirma, qarz, kvitansiya, CSV
├── insight/        dashboardlar, hisobotlar, xavf radari
├── notification/   email va ilova ichidagi xabarlar
├── info/           O'zbekiston vaqti va ob-havo (tashqi serverlardan)
├── demo/           demo ma'lumotlar (dev)
└── common/         javob formati, xatolar, xavfsizlik, voqealar, fayl saqlash, AOP
frontend/           React ilova
docs/               SOLID, voqealar, ADR
```

## API turlarini yangilash (frontend)

Backend ishlab turganda:
```bat
cd frontend
npm run api:generate
```
`src/api/schema/*.ts` fayllari `/v3/api-docs/{modul}` dan qayta yaratiladi.
