/* EduQuest Frontend Configuration */
window.EDUQUEST_CONFIG = {
    // Automatically works when served from Spring Boot (:8080) or standalone Live Server (:5500 / :3000)
    API_BASE_URL: (window.location.port === '8080' && window.location.protocol.startsWith('http'))
        ? '/api'
        : 'http://localhost:8080/api',
    TOKEN_KEY: 'eduquest_jwt_token',
    USER_KEY: 'eduquest_user_summary',
    LANG_KEY: 'eduquest_language'
};
