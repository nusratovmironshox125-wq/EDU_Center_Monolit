# ADR 0008: Saytda O'zbekiston vaqti va ob-havo (tashqi serverlardan)

**Holat:** qabul qilindi · **Sana:** 2026-12-11

## Kontekst

Foydalanuvchi talabi: saytda O'zbekiston vaqti ishonchli tashqi serverdan olinib ko'rsatilsin, yonida ob-havo ham.

## Qaror

- Yangi `info` moduli: `info/time` va `info/weather`, ochiq endpointlar `GET /api/v1/time`, `GET /api/v1/weather`.
- Tashqi serverlarga Spring `RestClient` bilan murojaat qilinadi (timeout 3 s):
  - vaqt: [timeapi.io](https://timeapi.io) — `TimeApiIoSource implements ExternalTimeSource`;
  - ob-havo: [Open-Meteo](https://open-meteo.com) (bepul, API kalitsiz) — `OpenMeteoSource implements WeatherSource`.
- **Vaqt:** server 10 daqiqada bir marta so'raladi, kompyuter soati bilan farqi (offset) eslab qolinadi. Server
  javob bermasa, oxirgi offset yoki kompyuter soati ishlatiladi (`source = SYSTEM`). Brauzerdagi soat har soniyada
  shu farq bilan yuradi, serverga har soniyada so'rov ketmaydi.
- **Ob-havo:** yaxshi javob Redis'da 10 daqiqa keshlanadi (`@Cacheable`). Server javob bermasa, oxirgi ma'lum
  ob-havo yoki "Ma'lumot yo'q" ko'rsatiladi. WMO kodi o'zbekchaga `WeatherCodes` da o'giriladi.
- Manzillar, shahar va koordinatalar `application.yml` dagi `educenter.info.*` da.

## Oqibatlar

- Tashqi server o'chsa ham sayt ishlaydi. Testlarda tashqi tarmoqqa chiqilmaydi (`MockRestServiceServer`,
  soxta manbalar).
- Boshqa vaqt yoki ob-havo serveriga o'tish uchun yangi `ExternalTimeSource` / `WeatherSource` klassi yoziladi (OCP, DIP).
