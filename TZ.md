# EDU Center (monolit) — texnik topshiriq (TZ)

Versiya: 2.0 · Sana: 2026-12-11
Loyiha: **EDU_Center_Monolit** · Repozitoriya: `github.com/nusratovmironshox125-wq/EDU_Center_Monolit`
IDE: IntelliJ IDEA · OS: Windows · Baza: lokal PostgreSQL `edu_center`

Bu TZ oldingi **EDU_Centor** (mikroservis) loyihasini **bitta Spring Boot ilovasi** (modulli monolit) sifatida
qayta yozish uchun. Hujjat SDLC bosqichlari bo'yicha tuzilgan:

```
1. Rejalashtirish → 2. Talablar → 3. Loyihalash → 4. Amalga oshirish → 5. Test → 6. Joylashtirish → 7. Qo'llab-quvvatlash
```

Har bosqichning natijasi (artefakti) repozitoriyada bor: quyidagi jadvalda ko'rsatilgan.

| SDLC bosqichi | Natija (artefakt) |
|---|---|
| Rejalashtirish | shu TZ, 1-bo'lim |
| Talablar | 2-bo'lim: FR, BR, NFR jadvallari |
| Loyihalash | 3-bo'lim, [`docs/solid.md`](docs/solid.md), [`docs/events.md`](docs/events.md), [`docs/adr/`](docs/adr) |
| Amalga oshirish | `src/main/java`, `src/main/resources/db/migration`, `frontend/` |
| Test | `src/test/java` (310 ta test), `frontend/src/**/*.test.tsx` |
| Joylashtirish | `README.md`, `.env.example`, `docker-compose.yml`, `.run/` |
| Qo'llab-quvvatlash | `CHANGELOG.md`, ADR'lar, loglar, `SlowServiceCallAspect` |

---

## 1. Rejalashtirish (SDLC: Planning)

### 1.1 Maqsad

EDU Center — istalgan fan bo'yicha o'quv markazini boshqaradigan web platforma: guruhlar, davomat, vazifalar,
testlar, baholar, video darslar, to'lovlar va statistika bitta tizimda. Tizim o'quvchining kursni tashlab ketish
xavfini oldindan ko'rsatadi (**xavf radari**). Ota-onaga xabarlar email va kabinet orqali boradi.

Qayta yozish maqsadi: funksionallikni saqlagan holda arxitekturani soddalashtirish va **faqat o'quv dasturi
mavzularidagi** texnologiyalarni ishlatish.

### 1.2 Loyiha doirasi

**Kiradi:** Spring Boot REST API (bitta ilova), Swagger, email bildirishnomalar, React frontend, Flyway, Redis kesh,
testlar (unit, integratsion), demo ma'lumotlar.

**Kirmaydi (olib tashlangan):** mikroservislar va API gateway, Telegram bot, Kafka/outbox/OpenFeign, MinIO,
Zipkin/OpenTelemetry, WebSocket, PDF va Excel kutubxonalari. Shuningdek: QR davomat, Payme/Click, mobil ilova,
Kubernetes, ko'p filial rejimi.

### 1.3 Rollar

| Rol | Kod | Asosiy maqsadi |
|---|---|---|
| Admin | `ADMIN` | markaz, yo'nalish, kurs, guruh, to'lovlar, hisobotlar |
| Ustoz | `TEACHER` | o'z guruhlari: dars, davomat, vazifa, test, baho, video va material |
| O'quvchi | `STUDENT` | darslar, vazifalar, testlar, video, natija, to'lov holati |
| Ota-ona | `PARENT` | farzandining davomati, bahosi va qarzi (kabinet va email) |

### 1.4 Texnologiyalar (faqat o'quv dasturidan)

| O'quv moduli | Loyihada ishlatilishi |
|---|---|
| Java Core, OOP, Collections, Streams, Optional, record, enum | butun kod; domen hisob-kitoblari (`*Calculator`, `*Resolver`) |
| IO/NIO | `LocalFileStorage` (fayllar diskda), `DebtorsCsvWriter` |
| Maven, Lombok, MapStruct, Datafaker | `pom.xml`, `@RequiredArgsConstructor`, `UserMapper`, `DemoDataLoader` |
| PostgreSQL: jadval, indeks, FK, VIEW | `V1`–`V9` migratsiyalar, `group_refs`/`group_students` view'lari |
| Spring IoC/DI, AOP | konstruktor injection, `SlowServiceCallAspect` |
| Spring MVC, REST, JSON, Validation | controller'lar, `ApiResponse`, `GlobalExceptionHandler` |
| REST client (`RestClient`) | `info`: vaqt (timeapi.io) va ob-havo (Open-Meteo) |
| Spring Security, JWT, CORS, BCrypt | `SecurityConfig`, `JwtAuthenticationFilter`, `@PreAuthorize` |
| Spring Data JPA: entity, relation, Specification, Pageable, auditing, `@Version` | barcha modullar |
| Flyway | `src/main/resources/db/migration` |
| OpenAPI (springdoc) | Swagger UI, modul bo'yicha 7 ta guruh |
| `@Async`, `@Scheduled`, Profiles, Logging | email yuborish, oylik hisob, xavf radari, `dev` profili, `logs/edu-center.log` |
| Spring Mail + FreeMarker | `EmailSender`, `MailRenderer`, kvitansiya shabloni |
| Spring Events | modullar orasidagi voqealar (`EventPublisher`, `EventDispatcher`) |
| Cache, Redis | dashboard keshi, video progress buferi |
| JUnit 5, Mockito, AssertJ, `@SpringBootTest`, MockMvc | `src/test/java` |

Istisno (foydalanuvchi talabi bilan): frontend **React** (Thymeleaf emas) — [ADR 0007](docs/adr/0007-react-frontend.md).
Integratsion testlar uchun Testcontainers (haqiqiy PostgreSQL) ishlatiladi.

### 1.5 Muvaffaqiyat mezonlari

- IntelliJ IDEA'da `EduCenterApplication (dev)` bilan ilova ishga tushadi, Flyway bazani o'zi yaratadi.
- `http://localhost:8080/swagger-ui.html` da hamma endpoint ko'rinadi, "Authorize" (JWT) ishlaydi.
- `mvnw.cmd test` yashil (Docker Desktop yoqilgan holda), `npm test` va `npm run build` yashil.
- 8.1-bo'limdagi demo senariysi boshidan oxirigacha ishlaydi.

---

## 2. Talablar (SDLC: Requirements)

### 2.1 Funksional talablar

| ID | Talab | Modul |
|---|---|---|
| FR-01 | Login, refresh, logout. JWT: access 15 daqiqa, refresh 7 kun. Parollar BCrypt bilan | auth |
| FR-02 | Admin foydalanuvchi yaratadi, tahrirlaydi, faolsizlantiradi. Rollar: ADMIN, TEACHER, STUDENT, PARENT | auth |
| FR-03 | Ota-onani bir yoki bir nechta o'quvchiga bog'lash (M:N) | auth |
| FR-04 | Yo'nalishlar (Subject) CRUD. Admin istalgan yo'nalishni qo'sha oladi | academic |
| FR-05 | Baholash sxemalari: `POINTS_100`, `FIVE_SCALE`, `CEFR`, `PASS_FAIL`. Kursda komponent og'irliklari bor (masalan, uy vazifasi 30%, imtihon 70%) | academic |
| FR-06 | Kurs CRUD: yo'nalish, baholash sxemasi, og'irliklar, oylik narx | academic |
| FR-07 | Guruh: kurs, ustoz, haftalik jadval, xona, sig'im (maksimal o'quvchi soni), holat | academic |
| FR-08 | Enrollment: o'quvchini guruhga yozish, chiqarish, muzlatish va qayta faollashtirish. Sig'imdan oshib bo'lmaydi | academic |
| FR-09 | Darslar (Lesson): sana, mavzu | academic |
| FR-10 | Davomat: ustoz har dars uchun qo'lda belgilaydi (`PRESENT`, `ABSENT`, `LATE`). Ommaviy saqlash mumkin | academic |
| FR-11 | Vazifa turlari: `FILE`, `TEXT`, `LINK`, `QUIZ`. Muddat va maksimal ball bor | learning |
| FR-12 | Topshirish: fayl, matn yoki havola. Muddatdan keyin topshirilsa "kech" belgisi qo'yiladi, qayta topshirish versiyalanadi | learning |
| FR-13 | Test: ustoz savol va variantlarni yaratadi, vaqt chegarasi va urinishlar sonini belgilaydi. O'quvchi topshiradi, tizim avtomatik baholaydi | learning |
| FR-14 | Baholar: vazifa, imtihon va test uchun. Yakuniy baho avtomatik hisoblanadi. O'zgarishlar jurnali yuritiladi | learning |
| FR-15 | Dars materiallari: yuklash, ro'yxat, yuklab olish, o'chirish | media |
| FR-16 | Video: fayl yuklash yoki YouTube/Vimeo havolasi. Faqat guruh a'zolari ko'radi (imzolangan havola). Ko'rish progressi va analitika saqlanadi | media |
| FR-17 | To'lovlar: tarif, oylik hisob (`Charge`), admin qo'lda kiritadigan to'lov, taqsimlash, chegirma, muzlatish, holatlar, kvitansiya (chop etiladigan HTML), qarzdorlar ro'yxati, CSV eksport (Excel ochadi) | billing |
| FR-18 | To'lov holati ko'rinishi: admin hammasini ko'radi, ustoz faqat rangli belgini (summasiz), o'quvchi va ota-ona faqat o'zinikini | billing, insight |
| FR-19 | Rolga mos dashboardlar: admin, ustoz, o'quvchi, ota-ona | insight |
| FR-20 | Hisobotlar: davomat foizi, o'rtacha baho, guruh statistikasi | insight |
| FR-21 | Xavf radari: haftalik xavf bali, darajasi (yashil, sariq yoki qizil) va sabablari | insight |
| FR-22 | Bildirishnomalar: email (FreeMarker HTML shablon) va ilova ichidagi ro'yxat | notification |
| FR-23 | Saytda O'zbekiston vaqti (ishonchli tashqi serverdan) va Toshkent ob-havosi; server javob bermasa sayt ishlashda davom etadi | info |

### 2.2 Biznes qoidalari

| ID | Qoida |
|---|---|
| BR-01 | **Guruh sig'imi** atomar band qilinadi: `UPDATE groups SET enrolled_count = enrolled_count + 1 WHERE id = :id AND enrolled_count < capacity`. 0 qator o'zgarsa, javob `409 Conflict`. `unique(group_id, student_id)`. Chiqarish yoki muzlatishda hisoblagich kamayadi |
| BR-02 | **Oylik hisob:** scheduler har oyning 1-kuni 00:05 da ishga tushib, har faol enrollment uchun `Charge` yaratadi. `unique(enrollment_id, period)` tufayli qayta ishga tushsa ham hisob takrorlanmaydi |
| BR-03 | **Hisob summasi** = oylik narx × (1 − chegirma %). Oy o'rtasida qo'shilgan o'quvchiga summa qolgan kunlarga proporsional hisoblanadi. Muzlatilgan oy uchun hisob yaratilmaydi. To'lov muddati — oyning 10-kuni (sozlanadi) |
| BR-04 | **To'lov taqsimoti:** to'lov eng eski to'lanmagan hisobdan boshlab yopiladi (FIFO). Taqsimot `payment_allocations` jadvalida saqlanadi |
| BR-05 | **Qarz** = hisoblangan summa − taqsimlangan to'lovlar. **Holat** quyidagi tartibda aniqlanadi: `FROZEN` → `PAID` (qarz 0) → `OVERDUE` (muddat o'tgan, qarz > 0) → `PARTIAL` (to'langan > 0) → `PENDING`. Muddat o'tgan kunlar = bugun − `due_date` |
| BR-06 | **To'lov idempotentligi:** `POST /payments` so'rovida `Idempotency-Key` sarlavhasi majburiy. Bir xil kalit bilan kelgan takroriy so'rov yangi to'lov yaratmaydi, avvalgi javobni qaytaradi |
| BR-07 | **Davomat %** = (PRESENT + 0,5 × LATE) / o'tgan darslar × 100. LATE koeffitsienti sozlanadi |
| BR-08 | **Yakuniy baho:** komponentlar (ASSIGNMENT, EXAM, QUIZ) foizda o'rtachalanadi, so'ng og'irliklar bo'yicha qo'shiladi. Baho qo'yilmagan komponent hisobga olinmaydi va og'irliklar qayta normallashtiriladi. Natija kurs sxemasiga o'tkaziladi (BR-09) |
| BR-09 | **Sxemaga o'tkazish (0–100% dan):** `POINTS_100` → shu son; `FIVE_SCALE` → ≥86: 5, ≥71: 4, ≥56: 3, aks holda 2; `CEFR` → oraliqlar sxemaning `config` maydonidan olinadi; `PASS_FAIL` → ≥60: o'tdi. Chegaralar `config` (jsonb) maydonida saqlanadi |
| BR-10 | **Xavf radari:** har dushanba 06:00 da hisoblanadi. Qoidalar 2.2.1 jadvalida |
| BR-11 | **Video:** pleyer har 10 soniyada joriy pozitsiyani yuboradi. Ma'lumot Redis'da yig'iladi va har daqiqada ommaviy saqlanadi. ≥90% ko'rilgan video `completed` hisoblanadi |
| BR-12 | **Vaqtli test:** taymer serverda ishlaydi (`started_at` + chegara). Javoblar avtomatik saqlanadi. Vaqt tugasa, scheduler urinishni o'zi topshiradi. Topshirish idempotent. O'quvchiga to'g'ri javoblar yuborilmaydi |
| BR-13 | **Pul:** hamma joyda `BigDecimal`, bazada `NUMERIC(14,2)`, yaxlitlash `HALF_UP`, 2 xona. `double` va `float` taqiqlanadi |
| BR-14 | **Egalik:** ustoz faqat o'z guruhlari bilan ishlaydi, o'quvchi faqat o'zi bilan, ota-ona faqat bog'langan farzandlari bilan. Begona resursga murojaatda `403` qaytadi |
| BR-15 | Ustoz to'lov summalarini ko'rmaydi, faqat holat belgisini ko'radi |

#### 2.2.1 Xavf radari qoidalari

Ballar boshlang'ich qiymatlar bo'lib, `application.yml` orqali o'zgartiriladi.

| Signal | Shart | Ball |
|---|---|---|
| Ketma-ket qoldirilgan darslar | 2 ta / 3 va undan ko'p | 15 / 30 |
| So'nggi 30 kunda davomat | <80% / <60% | 10 / 20 |
| Baho tendensiyasi | so'nggi 3 baho oldingi 3 tadan 10% / 20% past | 15 / 25 |
| Qarz muddati | >7 kun / >30 kun | 10 / 20 |
| Video faolligi | 14 kun davomida ko'rilmagan | 10 |
| Topshirilmagan vazifa | muddati o'tgan ≥2 ta | 15 |

Ballar yig'indisi 100 bilan cheklanadi. Darajalar: 0–29 `GREEN`, 30–59 `YELLOW`, ≥60 `RED`. `RED` ga o'tilganda ustozga va ota-onaga **bir marta** xabar (email + ilova ichida) ketadi. Daraja o'zgarmasa, xabar takrorlanmaydi.

### 2.3 Nofunksional talablar

| ID | Talab |
|---|---|
| NFR-01 | Java 21, Spring Boot 3.5.x, bitta bajariladigan jar |
| NFR-02 | Har modulda qatlamlar `Controller → Service (interfeys) → ServiceImpl → Repository`. Entity tashqariga qaytarilmaydi, faqat DTO (Java record) |
| NFR-03 | Javob formati bir xil: `ApiResponse`. Status kodlari: 200, 201, 204, 400, 401, 403, 404, 409 |
| NFR-04 | Jakarta Validation barcha kiruvchi DTO'larda, xatolar `@RestControllerAdvice` orqali bir xil formatda |
| NFR-05 | Ro'yxat endpointlari `Pageable` (page, size, sort) va filtrlarni qo'llab-quvvatlaydi |
| NFR-06 | Swagger (springdoc): hamma endpoint hujjatlangan, modul bo'yicha guruhlar, JWT Authorize |
| NFR-07 | Bitta PostgreSQL bazasi `edu_center`, Flyway migratsiyalari, `ddl-auto=validate`, audit maydonlari (`created_at`, `created_by` …) |
| NFR-08 | Modullar orasidagi aloqa: service interfeysi, `common` abstraksiyalari yoki Spring Events (commit'dan keyin). Modul boshqa modul repository'siga murojaat qilmaydi |
| NFR-09 | Fayllar diskda (`STORAGE_ROOT`), imzolangan muddatli havola orqali beriladi. Hajm chegarasi: so'rov 500 MB |
| NFR-10 | Loglar: konsol va `logs/edu-center.log`, har qatorda `correlationId`. 300 ms dan sekin service chaqiruvlari WARN bilan logga yoziladi (AOP) |
| NFR-11 | Testlar: unit (JUnit 5, Mockito) va integratsion (`@SpringBootTest` + Testcontainers PostgreSQL). Test o'chirib "yashil" qilish taqiqlanadi |
| NFR-12 | Lokal muhitda oddiy GET so'rovlar 300 ms dan tez. Dashboardlar tayyor agregatlardan va Redis keshidan o'qiladi; Redis o'chsa ham ishlaydi (kesh xatosi e'tiborsiz qoldiriladi) |
| NFR-13 | Maxfiy ma'lumotlar (parollar, `JWT_SECRET`) faqat `.env` da, repozitoriyada faqat `.env.example` |

---

## 3. Loyihalash (SDLC: Design)

### 3.1 Arxitektura: modulli monolit ([ADR 0001](docs/adr/0001-modular-monolith.md))

```
React (Vite, :3000) ──/api, /files──▶ Spring Boot ilova :8080
                                       ├── auth          foydalanuvchilar, JWT, ota-ona bog'lanishi
                                       ├── academic      yo'nalish, sxema, kurs, guruh, jadval, enrollment, dars, davomat
                                       ├── learning      vazifa, topshirish, test, baho, baho tarixi
                                       ├── media         material, video, ko'rish progressi
                                       ├── billing       tarif, hisob, to'lov, chegirma, qarz, kvitansiya
                                       ├── insight       agregatlar, dashboardlar, xavf radari
                                       ├── notification  email va ilova ichidagi xabarlar
                                       ├── info          O'zbekiston vaqti va ob-havo (tashqi serverlardan)
                                       ├── demo          dev profilida demo ma'lumotlar (Faker)
                                       └── common        javob formati, xatolar, xavfsizlik, voqealar, fayl saqlash, AOP
                                             │
                    PostgreSQL edu_center · Redis (kesh) · MailHog (dev email) · disk (uploads/)
```

### 3.2 Modullar aloqasi

- **Sinxron:** service interfeysi orqali (masalan, `EnrollmentServiceImpl` → `GroupCapacityService`).
- **O'qish uchun umumiy abstraksiyalar** ([ADR 0003](docs/adr/0003-directory-views.md)): `UserDirectory` va
  `GroupDirectory` — `users`, `parent_student` jadvallari va `group_refs`, `group_students` view'lari ustida.
- **Asinxron reaksiya** ([ADR 0002](docs/adr/0002-spring-events.md)): `EventPublisher` → `PublishedEvent` →
  `EventDispatcher` (AFTER_COMMIT) → `EventSubscriber`'lar. Voqealar shartnomasi: [`docs/events.md`](docs/events.md).

### 3.3 SOLID

Majburiy. Batafsil misollar va tekshiruvchi testlar: [`docs/solid.md`](docs/solid.md). Qisqacha:

| Tamoyil | Loyihada |
|---|---|
| S | controller / service / repository / domain alohida; hisob-kitob `*Calculator`, `*Resolver` klasslarida; kesishuvchi masalalar filtr, advice va aspect'da |
| O | `GradingScheme`, `RiskRule`, `NotificationSender`, `EventReaction`, `EventSubscriber`, `ExternalTimeSource`, `WeatherSource` — yangi tur yangi klass bilan qo'shiladi |
| L | `GradingSchemeContractTest`, `FileStorageContractTest` barcha implementatsiyalarni bir xil tekshiradi |
| I | `FileStorage` va `PresignedUrlProvider`, `UserDirectory` va `GroupDirectory`, `EventPublisher` — kichik interfeyslar |
| D | controller → service interfeysi; `FileStorage`, `EventPublisher`, `Clock` bean'lari; faqat konstruktor injection |

### 3.4 Modul ichki tuzilmasi (andoza)

```
uz.educenter.academic
├── group/
│   ├── controller/      GroupController
│   ├── dto/             GroupRequest, GroupResponse          (Java record)
│   ├── entity/          Group, GroupSchedule, GroupStatus
│   ├── repository/      GroupRepository, GroupSpecifications
│   └── service/
│       ├── GroupService.java
│       └── impl/GroupServiceImpl.java
├── enrollment/ …       (xuddi shu andoza)
├── attendance/domain/   AttendanceRateCalculator   (Spring'siz)
└── messaging/           AcademicEventPublisher
```

### 3.5 Ma'lumotlar bazasi

Bitta `edu_center` bazasi, Flyway migratsiyalari modul bo'yicha:

| Migratsiya | Jadvallar |
|---|---|
| `V1` auth | `users`, `refresh_tokens`, `parent_student` |
| `V2` academic | `subjects`, `grading_schemes` (4 ta sxema seed), `courses`, `groups`, `group_schedules`, `enrollments`, `lessons`, `attendances` |
| `V3` learning | `assignments`, `submissions`, `quizzes`, `questions`, `question_options`, `quiz_attempts`, `attempt_answers`, `grades`, `grade_history` |
| `V4` media | `materials`, `videos`, `video_progress`, `video_minute_views` … |
| `V5` billing | `tariffs`, `discounts`, `charges`, `payments`, `payment_allocations` |
| `V6` insight | agregatlar: `attendance_stats`, `grade_stats`, `payment_status_view`, `video_engagement`, `risk_scores` … |
| `V7` notification | `notifications` |
| `V8` | view'lar `group_refs`, `group_students` |
| `V9` | modullar orasidagi foreign key'lar |

Pul: `NUMERIC(14,2)`, Java'da `BigDecimal`. Optimistik qulf: `@Version`. Audit: `AuditableEntity`.

### 3.6 API

Hamma endpoint `/api/v1/...` ostida va Swagger'da hujjatlangan: `http://localhost:8080/swagger-ui.html`
(yuqori o'ngda modul guruhini tanlash mumkin). OpenAPI: `/v3/api-docs/{auth|academic|learning|media|billing|insight|notification}`.
Fayllar: `GET /files?key=…&expires=…&signature=…` (token shart emas, imzo tekshiriladi).

### 3.7 Xavfsizlik

- JWT (HS256), access 15 daqiqa, refresh 7 kun; refresh token bazada hash ko'rinishida, har ishlatilganda almashtiriladi.
- Stateless `SecurityFilterChain`; ochiq yo'llar: login, refresh, Swagger, `/files/**`, `/error`.
- Rol: `@PreAuthorize`; egalik: `GroupAccessGuard` va service ichidagi tekshiruvlar (BR-14).
- CORS faqat `FRONTEND_ORIGIN` uchun. Parollar BCrypt.

### 3.8 Javob va xatolik formati

```json
{ "success": true, "message": "OK", "data": { }, "errors": null, "timestamp": "2026-12-11T10:00:00Z" }
{ "success": false, "message": "Validation failed", "data": null,
  "errors": [ { "field": "capacity", "message": "must be greater than 0" } ], "timestamp": "..." }
```

`ResourceNotFoundException` / noma'lum endpoint → 404, `ConflictException` → 409, `BusinessException` → 400,
ruxsat yo'q → 403, validatsiya → 400, token yo'q yoki eskirgan → 401.

---

## 4. Amalga oshirish (SDLC: Implementation)

### 4.1 Repozitoriya tuzilmasi

```
EDU_Center_Monolit/
├── pom.xml, mvnw, mvnw.cmd
├── src/main/java/uz/educenter/   modullar (3.1)
├── src/main/resources/
│   ├── application.yml, application-dev.yml
│   ├── db/migration/             Flyway V1–V9
│   └── freemarker/               mail/notification.ftlh, billing/receipt.ftlh
├── src/test/java/uz/educenter/   unit va integratsion testlar
├── frontend/                     React + TypeScript + Vite
├── docs/                         solid.md, events.md, adr/
├── .run/                         IntelliJ ishga tushirish konfiguratsiyalari
├── docker-compose.yml            Redis, MailHog
├── .env.example
├── README.md, TZ.md, CHANGELOG.md
```

### 4.2 Kodlash standartlari

- Kod, izohlar va commit xabarlari ingliz tilida; hujjatlar o'zbek tilida.
- Faqat konstruktor injection; maydon ustida `@Autowired` yo'q.
- DTO — Java `record`; pul — `BigDecimal`, `HALF_UP`, 2 xona; vaqt — `Clock` bean orqali.
- `switch`/`if` bilan tur tanlash o'rniga Strategy + registry (OCP).

### 4.3 Bajarilgan bosqichlar

| # | Bosqich | Natija |
|---|---|---|
| 1 | Skelet | `pom.xml`, `common` (javob, xatolar, xavfsizlik, audit, OpenAPI) |
| 2 | auth | login/refresh/logout, foydalanuvchilar, ota-ona bog'lanishi, dev admin |
| 3 | academic | yo'nalish, sxema, kurs, guruh (atomar sig'im), enrollment, dars, davomat |
| 4 | learning | vazifa, topshirish (versiya, kech), test (taymer, avto topshirish), baho, yakuniy baho |
| 5 | media | material, video (fayl yoki YouTube/Vimeo), progress Redis'da, analitika |
| 6 | billing | tarif, oylik hisob, FIFO taqsimot, idempotent to'lov, kvitansiya HTML, qarzdorlar CSV |
| 7 | insight | agregatlar, 4 ta dashboard (Redis kesh), xavf radari |
| 8 | notification | voqealarga reaksiyalar, email (FreeMarker) va ilova ichidagi xabarlar |
| 9 | frontend | React ilova (Telegram va WebSocket qismlarisiz) |
| 10 | demo, hujjatlar | `DemoDataLoader`, README, TZ, SOLID, ADR |
| 11 | info | saytda vaqt va ob-havo (ADR 0008) |

---

## 5. Test (SDLC: Testing)

| Daraja | Vosita | Nima tekshiriladi |
|---|---|---|
| Unit | JUnit 5, Mockito, AssertJ | `*Calculator`, `*Resolver`, `GradingScheme`, `RiskRule`, `DebtorsCsvWriter`, JWT, xatolar |
| Contract (LSP) | parametrlangan testlar | barcha `GradingScheme`, `FileStorage` (`LocalFileStorage`, `InMemoryFileStorage`) |
| Integratsion | `@SpringBootTest`, MockMvc, Testcontainers PostgreSQL | controller → service → baza zanjiri, migratsiyalar, voqealar (`@RecordApplicationEvents`) |
| Parallellik | `ExecutorService` + `CountDownLatch` | guruh sig'imi (BR-01), to'lov idempotentligi (BR-06) |
| Xavfsizlik | MockMvc + haqiqiy JWT | har rol va egalik qoidasi uchun 401 va 403 |
| Frontend | Vitest, Testing Library | login, menyu, sahifalar |
| Qabul | 8.1-senariy bo'yicha qo'lda | butun tizim |

Natija (2026-12-11): backend **310** test, frontend **25** test — hammasi o'tdi.
Test nomlash: `method_condition_expectedResult`.

---

## 6. Joylashtirish (SDLC: Deployment)

Batafsil qadamlar: [`README.md`](README.md).

1. PostgreSQL'da `edu_center` bazasini yaratish.
2. `copy .env.example .env` va qiymatlarni to'ldirish.
3. `docker compose up -d` (Redis, MailHog).
4. IntelliJ: `EduCenterApplication (dev)` → `http://localhost:8080/swagger-ui.html`.
5. `frontend`: `npm ci`, `npm run dev` → `http://localhost:3000`.

Versiyalash: SemVer, teglar `vX.Y.Z`. Ushbu monolit versiya `v2.0.0` dan boshlanadi.

---

## 7. Qo'llab-quvvatlash (SDLC: Maintenance)

- `CHANGELOG.md`: har versiya uchun Added, Changed, Removed bo'limlari.
- `docs/adr/`: har muhim qaror uchun ADR (kontekst, qaror, oqibatlar). Qaror o'zgarsa, yangi ADR yoziladi.
- `docs/events.md`: voqea `payload` i o'zgarsa, `version` oshiriladi.
- Loglar: `logs/edu-center.log`, `correlationId` bo'yicha qidirish; sekin chaqiruvlar `Slow service call` deb belgilanadi.
- Yangi baholash sxemasi, xavf qoidasi, bildirishnoma kanali yoki voqea obunachisi mavjud kodni o'zgartirmasdan
  yangi klass sifatida qo'shiladi (OCP).

---

## 8. Qabul qilish

### 8.1 Demo senariysi

1. `dev` profilida ilova ishga tushadi: admin (`+998900000001`) va demo ma'lumotlar (3 ustoz, 18 o'quvchi,
   6 ota-ona, 3 guruh) avtomatik yaratiladi; har o'quvchiga oylik hisob tushadi.
2. Admin yo'nalishlar, kurslar va guruhlarni ko'radi: har kursning baholash sxemasi farq qiladi, kod bir xil.
3. Oxirgi bo'sh o'ringa ikki so'rov bir vaqtda yuboriladi: biri o'tadi, ikkinchisi 409 oladi.
4. Ustoz dars yaratadi va davomatni belgilaydi; ota-onaga "dars qoldirildi" xabari (email + kabinet) keladi.
5. Ustoz video yuklaydi; o'quvchi ko'radi, to'xtatadi va keyin shu joydan davom etadi.
6. O'quvchi vazifa yuklaydi va test topshiradi; yakuniy baho kurs sxemasida chiqadi.
7. Admin to'lovni kiritadi (bir xil `Idempotency-Key` bilan takroriy so'rov bitta to'lov yaratadi),
   kvitansiyani ochadi, qarzdorlar ro'yxatini CSV'ga eksport qiladi.
8. Xavf radari (har dushanba yoki qo'lda `POST /api/v1/risk/recalculate`) qizil darajadagi o'quvchini ko'rsatadi, ustoz va ota-onaga xabar ketadi.

### 8.2 Atamalar

| Atama | Ma'nosi |
|---|---|
| Modulli monolit | bitta ilova, lekin qat'iy chegaralangan modullar |
| Domain event | "nima bo'ldi" haqidagi xabar; boshqa modullar unga reaksiya qiladi |
| Idempotent | bir xil so'rov necha marta kelsa ham natija bir xil |
| ADR | Architecture Decision Record: arxitektura qarorining qisqa yozuvi |
| SDLC | Software Development Life Cycle: dasturiy ta'minotni ishlab chiqish bosqichlari |
