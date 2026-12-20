/* ============================================================================
 * CampusCare — Shared Frontend Config
 * File: frontend/js/config.js
 * NOTE: Zero credentials or secrets are ever stored in frontend code.
 * ============================================================================ */

(function () {
  const isBackendOrigin = window.location.port === '8080';
  window.CAMPUSCARE_CONFIG = {
    APP_NAME: 'CampusCare',
    TAGLINE: 'Your Voice, Our Priority.',
    API_BASE_URL: isBackendOrigin ? '/api' : 'http://localhost:8080/api',
    ALLOWED_EMAIL_DOMAIN: 'campuscare.edu',
    MAX_UPLOAD_SIZE_MB: 5
  };
})();
