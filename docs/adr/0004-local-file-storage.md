# ADR 0004: MinIO o'rniga lokal fayl saqlash

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Material, video va topshiriq fayllari MinIO'da edi. O'quv dasturida MinIO yo'q, IO/NIO esa bor.

## Qaror

- `FileStorage` (`upload`, `download`, `delete`) → `LocalFileStorage` (Java NIO, `educenter.storage.root`,
  standart `uploads/`).
- `PresignedUrlProvider` → `SignedLinks`: muddatli havola `/files?key=…&expires=…&signature=…`,
  imzo HMAC-SHA256 (`STORAGE_SIGNING_SECRET`, bo'lmasa `JWT_SECRET`).
- `SignedFileController` faylni `FileSystemResource` sifatida beradi, shuning uchun video `Range` so'rovlari
  (oldinga o'tkazish) ishlaydi.

## Oqibatlar

- Qo'shimcha server kerak emas. Testlarda `InMemoryFileStorage` ishlatiladi; ikkala implementatsiya bir xil
  `FileStorageContractTest` dan o'tadi (LSP).
- `uploads/` papkasi `.gitignore` da.
