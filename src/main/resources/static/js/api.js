async function apiRequest(path, options = {}) {
  const token = localStorage.getItem("bankdemo_token");
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (token) {
    headers["Authorization"] = "Bearer " + token;
  }

  const response = await fetch(API_BASE_URL + path, { ...options, headers });

  if (response.status === 401) {
    localStorage.removeItem("bankdemo_token");
    localStorage.removeItem("bankdemo_customer");
    window.location.href = "/index.html";
    throw new Error("Session expired");
  }

  const contentType = response.headers.get("content-type") || "";
  const body = contentType.includes("application/json") ? await response.json() : null;

  if (!response.ok) {
    const message = (body && body.message) || `Request failed (${response.status})`;
    throw new Error(message);
  }

  return body;
}

function requireAuth() {
  if (!localStorage.getItem("bankdemo_token")) {
    window.location.href = "/index.html";
  }
}

function logout() {
  localStorage.removeItem("bankdemo_token");
  localStorage.removeItem("bankdemo_customer");
  window.location.href = "/index.html";
}
