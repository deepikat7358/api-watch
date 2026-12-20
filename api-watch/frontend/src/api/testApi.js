import axiosClient from "./axiosClient";

export const checkBackend = async () => {
    const response = await axiosClient.get("/health");
    return response.data;
};