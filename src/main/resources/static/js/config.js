// Same-origin by default: the frontend is served by the same Spring Boot
// app as the API, so a relative base URL works both locally and once
// deployed to EC2 (no hardcoded host/port to change between environments).
const API_BASE_URL = "";
