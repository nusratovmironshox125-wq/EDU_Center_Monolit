import { afterEach, describe, expect, it, vi } from 'vitest';
import { screen } from '@testing-library/react';
import { TimeWeather } from './TimeWeather';
import { jsonResponse, renderApp } from '../test/render';

describe('TimeWeather', () => {
  afterEach(() => vi.unstubAllGlobals());

  it('shows Tashkent time from the server and the weather', async () => {
    // 2026-12-11T12:18:48Z is 17:18:48 in Tashkent (UTC+5)
    const epochMillis = Date.parse('2026-12-11T12:18:48Z');
    vi.stubGlobal('fetch', vi.fn(async (input: RequestInfo | URL) => {
      const url = input instanceof Request ? input.url : String(input);
      if (url.endsWith('/api/v1/time')) {
        return jsonResponse(200, { data: { zone: 'Asia/Tashkent', epochMillis, source: 'timeapi.io' } });
      }
      return jsonResponse(200, {
        data: { city: 'Toshkent', available: true, temperature: 3.4, humidity: 80, windSpeed: 5,
          description: 'Bulutli', icon: '☁️' },
      });
    }));

    renderApp(<TimeWeather />, '/');

    expect(await screen.findByText('3°C')).toBeInTheDocument();
    expect(await screen.findByText(/17:18:4\d/)).toBeInTheDocument();
    expect(screen.getByText(/Toshkent/)).toBeInTheDocument();
  });

  it('says there is no weather data when the weather server is down', async () => {
    vi.stubGlobal('fetch', vi.fn(async (input: RequestInfo | URL) => {
      const url = input instanceof Request ? input.url : String(input);
      if (url.endsWith('/api/v1/time')) {
        return jsonResponse(200, { data: { zone: 'Asia/Tashkent', epochMillis: Date.now(), source: 'SYSTEM' } });
      }
      return jsonResponse(200, { data: { city: 'Toshkent', available: false, description: "Ma'lumot yo'q", icon: '❔' } });
    }));

    renderApp(<TimeWeather />, '/');

    expect(await screen.findByText("Ma'lumot yo'q")).toBeInTheDocument();
  });
});
