import axios from "axios";

const apiClient = axios.create({ baseURL: "http://localhost:8080/api" });

apiClient.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("jwt_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

apiClient.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      sessionStorage.removeItem("jwt_token");
      window.location.href = "/login";
    }
    return Promise.reject(err);
  }
);

export default apiClient;
