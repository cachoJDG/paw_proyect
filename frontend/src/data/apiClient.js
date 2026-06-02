import axios from "axios";
import { getStoredAccessToken, saveJwtTokensFromHeaders } from "./authStorage";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? "http://localhost:8080",
  withCredentials: true,
});

apiClient.interceptors.request.use((config) => {
  const nextConfig = { ...config };
  const token = getStoredAccessToken();

  if (token && !nextConfig.headers?.Authorization) {
    nextConfig.headers = {
      ...nextConfig.headers,
      Authorization: `Bearer ${token}`,
    };
  }

  if (import.meta.env.DEV) {
    const authorizationHeader =
      nextConfig.headers?.Authorization ?? nextConfig.headers?.authorization ?? null;

    console.info("[api] request", {
      url: nextConfig.url,
      method: nextConfig.method,
      authorizationType: typeof authorizationHeader === "string"
        ? authorizationHeader.split(" ")[0]
        : null,
      hasAuthorization: Boolean(authorizationHeader),
    });
  }

  return nextConfig;
});

apiClient.interceptors.response.use((response) => {
  const savedAccessToken = saveJwtTokensFromHeaders(response.headers);

  if (import.meta.env.DEV) {
    const headerKeys = typeof response.headers?.toJSON === "function"
      ? Object.keys(response.headers.toJSON())
      : Object.keys(response.headers ?? {});

    console.info("[api] response", {
      url: response.config?.url,
      status: response.status,
      headerKeys,
      savedAccessToken: Boolean(savedAccessToken),
    });
  }

  return response;
});

export default apiClient;
