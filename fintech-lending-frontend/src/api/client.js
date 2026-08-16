import axios from "axios";

// Set VITE_API_BASE_URL in a .env file (see .env.example) when the backend
// is deployed somewhere other than localhost:8080.
const baseURL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";
const TOKEN_KEY = "lending_desk_token";

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

export const client = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});

// Attach the JWT to every outgoing request, if we have one.
client.interceptors.request.use((config) => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Normalizes the error shape returned by the backend's GlobalExceptionHandler
// into a plain message string components can render directly. Also clears
// a stale/expired token on 401s so the app falls back to the login screen.
function unwrap(promise) {
  return promise.catch((err) => {
    if (err?.response?.status === 401) {
      tokenStorage.clear();
    }
    const apiMessage =
      err?.response?.data?.message ||
      err?.response?.data?.details?.join(", ") ||
      err?.message ||
      "Something went wrong talking to the API.";
    throw new Error(apiMessage);
  });
}

export const api = {
  register: (payload) => unwrap(client.post("/api/v1/auth/register", payload)).then((r) => r.data),
  login: (payload) => unwrap(client.post("/api/v1/auth/login", payload)).then((r) => r.data),
  getCurrentUser: () => unwrap(client.get("/api/v1/users/me")).then((r) => r.data),

  applyForLoan: (payload) => unwrap(client.post("/api/v1/loans/apply", payload)).then((r) => r.data),
  getLoan: (id) => unwrap(client.get(`/api/v1/loans/${id}`)).then((r) => r.data),
  getMyLoans: () => unwrap(client.get("/api/v1/loans/me")).then((r) => r.data),

  evaluateLoan: (id) => unwrap(client.post(`/api/v1/loans/${id}/decision`)).then((r) => r.data),
  getDecision: (id) => unwrap(client.get(`/api/v1/loans/${id}/decision`)).then((r) => r.data),

  disburseLoan: (id) => unwrap(client.post(`/api/v1/loans/${id}/disburse`)).then((r) => r.data),
  recordRepayment: (id, payload) =>
    unwrap(client.post(`/api/v1/loans/${id}/repayments`, payload)).then((r) => r.data),
  getTransactions: (id) => unwrap(client.get(`/api/v1/loans/${id}/transactions`)).then((r) => r.data),
};
