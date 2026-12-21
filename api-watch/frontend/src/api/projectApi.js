
import axiosClient from "./axiosClient";

// ================================
// PROJECT APIs
// ================================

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

// ================================
// MONITORED API APIs
// ================================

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

export const getMonitoredApiById = async (apiId) => {
    const response = await axiosClient.get(
        `/api/apis/${apiId}`
    );
    return response.data;
};

export const updateMonitoredApi = async (apiId, apiData) => {
    const response = await axiosClient.put(
        `/api/apis/${apiId}`,
        apiData
    );
    return response.data;
};

export const updateMonitoredApiActive = async (apiId, isActive) => {
    const response = await axiosClient.patch(
        `/api/apis/${apiId}/active`,
        {
            isActive: isActive
        }
    );
    return response.data;
};

export const deleteMonitoredApi = async (apiId) => {
    const response = await axiosClient.delete(
        `/api/apis/${apiId}`
    );
    return response.data;
};

// ================================
// HEALTH CHECK APIs
// ================================

export const probeMonitoredApi = async (apiId) => {
    const response = await axiosClient.post(
        `/api/apis/${apiId}/probe`
    );
    return response.data;
};

export const getHealthCheckHistory = async (
    apiId,
    page = 0,
    size = 10
) => {
    const response = await axiosClient.get(
        `/api/apis/${apiId}/checks`,
        {
            params: {
                page,
                size
            }
        }
    );

    return response.data;
};

// ================================
// UPTIME API
// ================================

export const getApiUptime = async (apiId, from, to) => {
    const response = await axiosClient.get(
        `/api/apis/${apiId}/uptime`,
        {
            params: {
                from,
                to
            }
        }
    );

    return response.data;
};
