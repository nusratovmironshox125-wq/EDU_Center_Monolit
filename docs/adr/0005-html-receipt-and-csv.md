# ADR 0005: Kvitansiya HTML'da, qarzdorlar CSV'da

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Kvitansiya PDF (OpenPDF) va qarzdorlar Excel (Apache POI) ko'rinishida edi. Bu kutubxonalar o'quv dasturida yo'q;
FreeMarker va IO esa bor.

## Qaror

- Kvitansiya: FreeMarker shabloni `freemarker/billing/receipt.ftlh` → chop etishga tayyor HTML
  (`ReceiptHtmlRenderer`). Brauzerda "Chop etish → PDF sifatida saqlash" mumkin.
- Qarzdorlar: `DebtorsCsvWriter`, UTF-8 BOM va `;` ajratuvchi — Excel to'g'ridan-to'g'ri ochadi.

## Oqibatlar

- Ikki og'ir kutubxona olib tashlandi. Frontend fayl nomlari `.html` va `.csv`.
