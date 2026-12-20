
import axiosClient from "./axiosClient";

export const getProjects = async () => {
    const response = await axiosClient.get("/api/projects");
    return response.data;
};

export const createProject = async (projectData) => {
    const response = await axiosClient.post(
        "/api/projects",
        projectData
    );
    return response.data;
};

export const getMonitoredApis = async (projectId) => {
    const response = await axiosClient.get(
        `/api/projects/${projectId}/apis`
    );
    return response.data;
};

export const createMonitoredApi = async (projectId, apiData) => {
    const response = await axiosClient.post(
        `/api/projects/${projectId}/apis`,
        apiData
    );
    return response.data;
};

export const probeMonitoredApi = async (apiId) => {
    const response = await axiosClient.post(
        `/api/apis/${apiId}/probe`
    );
    return response.data;
};

export const getHealthCheckHistory = async (apiId) => {
    const response = await axiosClient.get(
        `/api/apis/${apiId}/checks`,
        {
            params: {
                page: 0,
                size: 10
            }
        }
    );

    return response.data;
};
