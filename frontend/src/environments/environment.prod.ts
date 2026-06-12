// ── Production environment ────────────────────────────────────────────────────
// Replace these values with real deployment URLs before going live.
export const environment = {
  production: true,

  // In Docker the frontend nginx proxies /api → api-gateway:8080
  apiUrl: '/api/v1',

  keycloak: {
    url:      'http://localhost:8180',
    realm:    'fintrack',
    clientId: 'fintrack-app'
  }
};
