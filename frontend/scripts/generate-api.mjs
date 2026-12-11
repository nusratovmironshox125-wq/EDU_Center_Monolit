// Regenerates the typed API from the backend's OpenAPI groups (backend must be running):
//   npm run api:generate            (backend at http://localhost:8080)
//   API_DOCS_URL=http://host:8080 npm run api:generate
import { writeFileSync } from 'node:fs';
import openapiTS, { astToString } from 'openapi-typescript';

const base = process.env.API_DOCS_URL ?? 'http://localhost:8080';
const modules = ['auth', 'academic', 'learning', 'media', 'billing', 'insight', 'notification', 'info'];

for (const service of modules) {
  const url = new URL(`/v3/api-docs/${service}`, base);
  const ast = await openapiTS(url);
  const banner = `// Generated from ${url.pathname} by scripts/generate-api.mjs. Do not edit by hand.\n`;
  writeFileSync(`src/api/schema/${service}.ts`, banner + astToString(ast));
  console.log(`${service}: src/api/schema/${service}.ts`);
}
