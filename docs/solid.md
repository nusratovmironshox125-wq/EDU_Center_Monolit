# SOLID tamoyillari loyihada qanday qo'llangan

Har tamoyil uchun: qoida, loyihadagi aniq misol va uni tekshiruvchi test.

## S — Single Responsibility (bitta mas'uliyat)

Bitta klass — bitta o'zgarish sababi.

| Qatlam | Vazifasi | Misol |
|---|---|---|
| Controller | faqat HTTP: validatsiya, DTO, status kodi | `GroupController`, `PaymentController` |
| Service (interfeys + `impl`) | biznes jarayoni, tranzaksiya | `EnrollmentService` → `EnrollmentServiceImpl` |
| Repository | ma'lumotga kirish | `GroupRepository`, `ChargeRepository` |
| Domain | sof hisob-kitob (Spring va JPA'siz) | `ChargeCalculator`, `PaymentAllocator`, `PaymentStatusResolver`, `AttendanceRateCalculator`, `FinalGradeCalculator`, `RiskScoreCalculator` |

Kesishuvchi masalalar alohida klasslarda: xatolar — `GlobalExceptionHandler`, JWT — `JwtAuthenticationFilter`,
audit — `AuditableEntity` + `SecurityAuditorAware`, correlation id — `CorrelationIdFilter`,
sekin chaqiruvlar logi — `SlowServiceCallAspect` (AOP), egalik tekshiruvi — `GroupAccessGuard`.
Hujjat ishlab chiqarish ham alohida: `ReceiptHtmlRenderer` (HTML), `DebtorsCsvWriter` (CSV), `MailRenderer` (email).

Tekshiruv: domen klasslari oddiy unit testlar bilan (`ChargeCalculatorTest`, `PaymentAllocatorTest`,
`FinalGradeCalculatorTest`, `RiskRulesTest` …), Spring kontekstisiz.

## O — Open/Closed (kengaytirishga ochiq, o'zgartirishga yopiq)

Yangi xatti-harakat yangi klass qo'shish bilan, mavjud kodni o'zgartirmasdan qo'shiladi. `switch`/`if` zanjiri
bilan tur tanlanmaydi.

| Kengaytirish nuqtasi | Implementatsiyalar | Qanday tanlanadi |
|---|---|---|
| `GradingScheme` | `Points100Scheme`, `FiveScaleScheme`, `CefrScheme`, `PassFailScheme` | `GradingSchemeRegistry` (kod bo'yicha) |
| `RiskRule` | `ConsecutiveAbsenceRule`, `AttendanceRateRule`, `GradeTrendRule`, `DebtRule`, `VideoInactivityRule`, `MissedAssignmentsRule` | `RiskScoreCalculator` `List<RiskRule>` ni oladi |
| `NotificationSender` | `InAppSender`, `EmailSender` | `SenderRegistry` (kanal bo'yicha) |
| `EventReaction` | `AbsenceReaction`, `NewAssignmentReaction`, `PaymentConfirmedReaction`, `DebtReminderReaction`, `RiskRedReaction`, `WeeklySummaryReaction` | `NotificationEventRouter` voqea turi bo'yicha |
| `EventSubscriber` | `EnrollmentEventsListener`, `InsightEventsListener`, `NotificationEventsListener`, `DashboardCacheEvictor` | `EventDispatcher` topic bo'yicha |

Misol: `NotificationDispatcher` va `SenderRegistry` kanal turini bilmaydi, shuning uchun Telegram kanali o'rniga email faqat `TelegramSender` ni o'chirib
va `EmailSender` ni qo'shib almashtirildi.

## L — Liskov Substitution (o'rinbosarlik)

Interfeysning har bir implementatsiyasi bir xil shartnomaga amal qiladi va bir-birining o'rniga qo'yila oladi.
Bu **contract test**lar bilan tekshiriladi:

- `GradingSchemeContractTest` — har sxema 0–100 oralig'idagi `BigDecimal` ni qabul qiladi, `GradeResult`
  qaytaradi, istisno tashlamaydi (64 ta parametrlangan test).
- `FileStorageContractTest` — `LocalFileStorage` (disk) va `InMemoryFileStorage` (test) bir xil testlardan o'tadi.

## I — Interface Segregation (interfeyslarni ajratish)

Kichik, aniq maqsadli interfeyslar:

- `FileStorage` (`upload`, `download`, `delete`) va `PresignedUrlProvider` (`presignedGetUrl`) alohida:
  video sahifasi faqat havola yasaydi, faylni o'qimaydi.
- `EventPublisher` faqat `publish` metodiga ega.
- `UserDirectory` va `GroupDirectory` — boshqa modullarga faqat kerakli o'qish metodlari.
- `GroupService`, `GroupCapacityService`, `EnrollmentService` — alohida interfeyslar, bitta "hammasini qiladigan"
  servis yo'q.

## D — Dependency Inversion (bog'liqlikni teskari qilish)

Yuqori darajadagi kod abstraksiyaga bog'liq, konkret klassga emas:

| Abstraksiya | Implementatsiya |
|---|---|
| `FileStorage`, `PresignedUrlProvider` | `LocalFileStorage`, `SignedLinks` |
| `EventPublisher` | `SpringEventPublisher` |
| `UserDirectory`, `GroupDirectory` | `UserDirectoryService`, `GroupDirectoryService` |
| `NotificationSender` | `InAppSender`, `EmailSender` |
| `ExternalTimeSource`, `WeatherSource` | `TimeApiIoSource`, `OpenMeteoSource` (tashqi serverlar) |
| `XService` | `XServiceImpl` (controller faqat interfeysni biladi) |
| `java.time.Clock` | `Clock.systemUTC()`; testlarda `MutableClock` |

Faqat konstruktor orqali injection (`@RequiredArgsConstructor`), maydon ustida `@Autowired` yo'q.
Modul boshqa modulning repository'siga murojaat qilmaydi.
