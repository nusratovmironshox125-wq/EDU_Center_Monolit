# ADR 0007: Frontend React'da (Thymeleaf emas)

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

O'quv dasturida Thymeleaf bor, lekin foydalanuvchi frontendni React'da, IntelliJ IDEA'da ochiladigan qilib
so'radi. Oldingi loyihaning React ilovasi tayyor edi.

## Qaror

- `frontend/`: React 19 + TypeScript + Vite + TanStack Query, `openapi-fetch` bilan tipli API.
- API turlari backend'ning OpenAPI guruhlaridan (`/v3/api-docs/{modul}`) `npm run api:generate` bilan yaratiladi.
- Dev rejimida Vite `:3000` portida, `/api` va `/files` so'rovlarini `:8080` ga yo'naltiradi (proxy).
- Access token xotirada, refresh token `localStorage` da (sahifa yangilanganda sessiya saqlanadi).
- Thymeleaf bog'liqliklari `pom.xml` dan olib tashlandi.

## Oqibatlar

- Backend faqat REST API; CORS `FRONTEND_ORIGIN` uchun ochiq (prod uchun).
