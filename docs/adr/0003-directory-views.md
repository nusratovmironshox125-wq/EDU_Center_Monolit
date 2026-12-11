# ADR 0003: Replica jadvallari o'rniga SQL view'lar

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Mikroservislarda har servis foydalanuvchi va guruh ma'lumotining o'z nusxasini (`user_profiles`,
`group_refs`, `group_students`) voqealar orqali to'ldirardi. Bitta bazada nusxa shart emas.

## Qaror

- `common.directory`: `UserProfile` (`users` jadvali) va `ParentChild` (`parent_student`) faqat o'qiladigan
  (`@Immutable`) entity'lar. `UserDirectory` interfeysi → `UserDirectoryService`.
- `common.groupdirectory`: `GroupRef` va `GroupStudent` — `V8__create_directory_views.sql` dagi `group_refs` va
  `group_students` **view**'lari ustidagi `@Immutable` entity'lar. `GroupDirectory` → `GroupDirectoryService`,
  egalik tekshiruvi `GroupAccessGuard` da.
- Modullar orasidagi foreign key'lar `V9__add_cross_module_foreign_keys.sql` da qo'shildi.

## Oqibatlar

- Ma'lumot har doim yangi, sinxronlash xatosi yo'q.
- learning, media, billing, insight, notification modullari academic'ning entity'larini bilmaydi, faqat
  `GroupDirectory` abstraksiyasini biladi (DIP, ISP).
