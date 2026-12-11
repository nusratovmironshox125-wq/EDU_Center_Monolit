# ADR 0001: Modulli monolit

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Oldingi EDU_Centor loyihasi 7 ta mikroservis, API gateway, `common-lib`, outbox va OpenFeign, MinIO, Zipkin va
Telegram botdan iborat edi. Bitta jamoa va bitta o'quv markazi uchun bu ortiqcha murakkablik: 9 ta jarayonni
ishga tushirish, servislar orasidagi tarmoq xatolari, ma'lumot nusxalari (replica) va ularni sinxronlash.
O'quv dasturi (Java core → Spring Boot) faqat bitta Spring Boot ilovasini qamraydi.

## Qaror

Hamma narsa bitta Spring Boot 3 ilovasida (`uz.educenter`), lekin mikroservis chegaralari **modul** sifatida
saqlanadi: `auth`, `academic`, `learning`, `media`, `billing`, `insight`, `notification` va umumiy `common`.

- Har modulning ichki tuzilmasi bir xil: `controller → service (interfeys) → service/impl → repository → entity`,
  `dto`, `domain` (Spring'siz hisob-kitoblar).
- Modul boshqa modulning repository'si yoki entity'siga murojaat qilmaydi. Kerakli ma'lumot service interfeysi,
  `common` dagi abstraksiya (`UserDirectory`, `GroupDirectory`) yoki voqea orqali olinadi.
- Bitta PostgreSQL bazasi `edu_center`, bitta `public` schema, Flyway migratsiyalari modul bo'yicha
  (`V1__auth` … `V7__notification`).

## Oqibatlar

- Bitta jarayon: IntelliJ'da bitta Run, bitta port (8080), bitta Swagger.
- Modullar orasidagi chaqiruv oddiy Java chaqiruvi, tarmoq xatosi va qayta urinish yo'q.
- Kelajakda modulni alohida servisga ajratish oson: chegaralar va voqealar shartnomasi saqlangan.
