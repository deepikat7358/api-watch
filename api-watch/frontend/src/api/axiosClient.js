
import axios from "axios";

const axiosClient = axios.create({
    baseURL: "http://localhost:8080",
    timeout: 10000,
    headers: {
        "Content-Type": "application/json"
    }
});

// Attach JWT token to every request when available
axiosClient.interceptors.request.use(
    (config) => {

        const token = localStorage.getItem("apiwatch_token");

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

export default axiosClient;

