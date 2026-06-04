// Shared axios client for the REST API.
import axios from "axios";
import { API_BASE_FALLBACK, API_HEADERS } from "../constants/api";
import { AUTH_SCHEMES } from "../constants/auth";
import { getStoredAccessToken, saveJwtTokensFromHeaders } from "./authStorage";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? API_BASE_FALLBACK,
  withCredentials: true,
});

apiClient.interceptors.request.use((config) => {
  const nextConfig = { ...config };
  const token = getStoredAccessToken();

  if (token && !nextConfig.headers?.[API_HEADERS.authorization]) {
    nextConfig.headers = {
      ...nextConfig.headers,
      [API_HEADERS.authorization]: `${AUTH_SCHEMES.bearer} ${token}`,
    };
  }

  return nextConfig;
});

apiClient.interceptors.response.use((response) => {
  saveJwtTokensFromHeaders(response.headers);

  return response;
});

export default apiClient;
