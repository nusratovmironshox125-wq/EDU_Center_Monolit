# ADR 0006: Telegram bot olib tashlandi, xabarlar email va ilova ichida

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Foydalanuvchi talabi: Telegram botni olib tashlash. Spring Mail va FreeMarker o'quv dasturida bor.

## Qaror

- `NotificationChannel`: `IN_APP`, `EMAIL`. `TelegramSender`, ulanish kodlari va bot sozlamalari olib tashlandi.
- `EmailSender`: `JavaMailSender` + `MimeMessage`, HTML matn `freemarker/mail/notification.ftlh` dan
  (`MailRenderer`). Yuborish `@Async` (`notify-*` thread pool).
- Lokal ishlab chiqishda xatlar MailHog'ga tushadi (`http://localhost:8025`).
- Frontend'dan Telegram sahifasi, real vaqtli WebSocket (STOMP) olib tashlandi; xabarlar soni har daqiqada so'raladi.

## Oqibatlar

- Yangi kanal (masalan SMS) `NotificationSender` ni amalga oshiruvchi yangi klass bilan qo'shiladi (OCP).
