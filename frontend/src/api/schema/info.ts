// Generated from /v3/api-docs/info by scripts/generate-api.mjs. Do not edit by hand.
export interface paths {
    "/api/v1/weather": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /** Current weather in Tashkent (Open-Meteo, cached) */
        get: operations["current"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/api/v1/time": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /** Current Uzbekistan time (from an external time server, the system clock as a fallback) */
        get: operations["now"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
}
export type webhooks = Record<string, never>;
export interface components {
    schemas: {
        ApiResponseWeatherResponse: {
            success?: boolean;
            message?: string;
            data?: components["schemas"]["WeatherResponse"];
            errors?: components["schemas"]["FieldErrorDetail"][];
            /** Format: date-time */
            timestamp?: string;
        };
        FieldErrorDetail: {
            field?: string;
            message?: string;
        };
        WeatherResponse: {
            city?: string;
            available?: boolean;
            temperature?: number;
            /** Format: int32 */
            humidity?: number;
            windSpeed?: number;
            /** Format: int32 */
            code?: number;
            description?: string;
            icon?: string;
            /** Format: date-time */
            observedAt?: string;
            source?: string;
        };
        ApiResponseCurrentTimeResponse: {
            success?: boolean;
            message?: string;
            data?: components["schemas"]["CurrentTimeResponse"];
            errors?: components["schemas"]["FieldErrorDetail"][];
            /** Format: date-time */
            timestamp?: string;
        };
        CurrentTimeResponse: {
            zone?: string;
            /** Format: date-time */
            dateTime?: string;
            /** Format: int64 */
            epochMillis?: number;
            source?: string;
            /** Format: date-time */
            syncedAt?: string;
        };
    };
    responses: never;
    parameters: never;
    requestBodies: never;
    headers: never;
    pathItems: never;
}
export type $defs = Record<string, never>;
export interface operations {
    current: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ApiResponseWeatherResponse"];
                };
            };
        };
    };
    now: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ApiResponseCurrentTimeResponse"];
                };
            };
        };
    };
}
