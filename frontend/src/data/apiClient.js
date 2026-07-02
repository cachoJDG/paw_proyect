// Shared axios client for the REST API.
import axios from "axios";
import { resolveApiBase } from "../constants/api";

const apiClient = axios.create({
  baseURL: resolveApiBase(),
  withCredentials: true,
});

export default apiClient;
