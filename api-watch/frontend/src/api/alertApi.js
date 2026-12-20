import axiosClient from "./axiosClient";

// Fetch alerts belonging to the logged-in user
export const getAlerts = async () => {

    const response = await axiosClient.get(
        "/api/v1/alerts"
    );

    return response.data;
};
