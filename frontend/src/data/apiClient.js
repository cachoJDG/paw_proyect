// Shared axios client for the REST API.
import axios from "axios";
import { API_BASE_FALLBACK } from "../constants/api";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? API_BASE_FALLBACK,
  withCredentials: true,
});

export default apiClient;
