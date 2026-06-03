import axios from "axios";
import { getStoredAccessToken, saveJwtTokensFromHeaders } from "./authStorage";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? "http://localhost:8080/paw-2025a-07",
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

  return nextConfig;
});

apiClient.interceptors.response.use((response) => {
  saveJwtTokensFromHeaders(response.headers);

  return response;
});

export default apiClient;
