import { useEffect, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { api, unwrap, type Info } from '../api';

type CurrentTime = Info['schemas']['CurrentTimeResponse'];
type Weather = Info['schemas']['WeatherResponse'];

const TEN_MINUTES = 10 * 60_000;

const timeFormat = new Intl.DateTimeFormat('uz-UZ', {
  timeZone: 'Asia/Tashkent',
  hour: '2-digit',
  minute: '2-digit',
  second: '2-digit',
  hour12: false,
});
const dateFormat = new Intl.DateTimeFormat('uz-UZ', {
  timeZone: 'Asia/Tashkent',
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
});

/**
 * Uzbekistan time and Tashkent weather in the top bar. The server gives the exact time (from an external time
 * server) once every 10 minutes; between requests the clock ticks in the browser with the same offset.
 */
export function TimeWeather() {
  const time = useQuery({
    queryKey: ['info', 'time'],
    queryFn: () => unwrap<CurrentTime>(api.info.GET('/api/v1/time')),
    refetchInterval: TEN_MINUTES,
    staleTime: TEN_MINUTES,
  });
  const weather = useQuery({
    queryKey: ['info', 'weather'],
    queryFn: () => unwrap<Weather>(api.info.GET('/api/v1/weather')),
    refetchInterval: TEN_MINUTES,
    staleTime: TEN_MINUTES,
  });

  // Difference between the server's (trusted) time and this browser's clock, measured when the answer came.
  const [offset, setOffset] = useState(0);
  useEffect(() => {
    if (time.data?.epochMillis !== undefined) {
      setOffset(time.data.epochMillis - Date.now());
    }
  }, [time.data]);

  const [now, setNow] = useState(() => Date.now());
  useEffect(() => {
    const id = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(id);
  }, []);

  const moment = new Date(now + offset);
  const source = time.data?.source;
  const w = weather.data;

  return (
    <div className="time-weather" aria-label="Toshkent vaqti va ob-havo">
      <span
        className="clock"
        title={source && source !== 'SYSTEM' ? `Vaqt manbasi: ${source}` : 'Vaqt manbasi: server soati'}
      >
        🕒 <strong>{timeFormat.format(moment)}</strong> <small>{dateFormat.format(moment)}</small>
      </span>
      {w && (
        <span
          className="weather"
          title={w.available ? `${w.description}, namlik ${w.humidity}%, shamol ${w.windSpeed} km/soat` : undefined}
        >
          {w.icon} {w.city}{' '}
          {w.available ? <strong>{Math.round(Number(w.temperature))}°C</strong> : <small>{w.description}</small>}
        </span>
      )}
    </div>
  );
}
