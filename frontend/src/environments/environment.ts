// ── Local development environment ─────────────────────────────────────────────
// Angular CLI replaces this file with environment.prod.ts on production builds.
export const environment = {
  production: false,

  // API Gateway base URL.
  // In dev mode the Angular dev server proxies /api → http://localhost:8080/api
  // via proxy.conf.json, so relative URLs work without CORS issues.
  apiUrl: '/api/v1',

  keycloak: {
    url:      'http://localhost:8180',
    realm:    'fintrack',
    clientId: 'fintrack-app'
  }
};
