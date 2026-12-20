
import axiosClient from "./axiosClient";

// Fetch dashboard summary for the logged-in user
export const getDashboardSummary = async () => {

    const response = await axiosClient.get(
        "/api/v1/dashboard/summary"
    );

    return response.data;
};
