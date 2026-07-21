// Shared axios client for the REST API.
import axios from "axios";
import { API_HEADERS, resolveApiBase } from "../constants/api";
import { resolveApiLanguage } from "../i18n";

const apiClient = axios.create({
  baseURL: resolveApiBase(),
  withCredentials: true,
});

// Advertise the active UI locale on every request so the backend can
// return translated error messages through content negotiation. An
// explicit per-request Accept-Language still wins.
apiClient.interceptors.request.use((config) => {
  if (!config.headers.has(API_HEADERS.acceptLanguage)) {
    config.headers.set(API_HEADERS.acceptLanguage, resolveApiLanguage());
  }

  return config;
});

export default apiClient;
