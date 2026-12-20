
import axiosClient from "./axiosClient";

// Register a new user
export const registerUser = async (userData) => {
    const response = await axiosClient.post(
        "/api/auth/register",
        userData
    );

    return response.data;
};

// Login existing user
export const loginUser = async (loginData) => {
    const response = await axiosClient.post(
        "/api/auth/login",
        loginData
    );

    return response.data;
};
