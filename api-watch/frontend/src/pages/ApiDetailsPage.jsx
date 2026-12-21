
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import {
    getMonitoredApiById,
    getHealthCheckHistory,
    probeMonitoredApi,
    updateMonitoredApiActive
} from "../api/projectApi";

import ResponseTimeChart from "../components/ResponseTimeChart";

function ApiDetailsPage() {
    const { apiId } = useParams();
    const navigate = useNavigate();

    const [api, setApi] = useState(null);
    const [history, setHistory] = useState([]);
    const [pageInfo, setPageInfo] = useState(null);

    const [page, setPage] = useState(0);
    const pageSize = 10;

    const [loading, setLoading] = useState(true);
    const [actionLoading, setActionLoading] = useState(false);

    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    useEffect(() => {
        loadApiDetails();
    }, [apiId]);

    useEffect(() => {
        loadHistory();
    }, [apiId, page]);

    const loadApiDetails = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getMonitoredApiById(apiId);
            setApi(data);
        } catch (err) {
            console.error("API details error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to load API details."
            );
        } finally {
            setLoading(false);
        }
    };

    const loadHistory = async () => {
        try {
            const data = await getHealthCheckHistory(
                apiId,
                page,
                pageSize
            );

            setHistory(data.content || []);
            setPageInfo(data);
        } catch (err) {
            console.error("Health history error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to load health check history."
            );
        }
    };

    const handleProbe = async () => {
        try {
            setActionLoading(true);
            setError("");
            setMessage("");

            await probeMonitoredApi(apiId);

            await loadApiDetails();
            await loadHistory();

            setMessage("Health check completed successfully.");
        } catch (err) {
            console.error("Manual health check error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to complete health check."
            );
        } finally {
            setActionLoading(false);
        }
    };

    const handleToggleMonitoring = async () => {
        if (!api) return;

        try {
            setActionLoading(true);
            setError("");
            setMessage("");

            await updateMonitoredApiActive(
                apiId,
                !api.isActive
            );

            await loadApiDetails();

            setMessage(
                api.isActive
                    ? "Monitoring paused successfully."
                    : "Monitoring resumed successfully."
            );
        } catch (err) {
            console.error("Monitoring update error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to update monitoring status."
            );
        } finally {
            setActionLoading(false);
        }
    };

    const formatDate = (dateValue) => {
        if (!dateValue) return "Not available";

        return new Date(dateValue).toLocaleString();
    };

    const getStatusClass = (status) => {
        if (!status) return "status-unknown";

        return `status-${status.toLowerCase()}`;
    };

    if (loading) {
        return (
            <div className="projects-page">
                <p>Loading API details...</p>
            </div>
        );
    }

    if (!api) {
        return (
            <div className="projects-page">
                <p>{error || "API not found."}</p>

                <button onClick={() => navigate("/projects")}>
                    Back to Projects
                </button>
            </div>
        );
    }

    return (
        <div className="projects-page">

            <div className="dashboard-header">
                <div>
                    <button
                        type="button"
                        onClick={() => navigate("/projects")}
                    >
                        ← Back to Projects
                    </button>

                    <h1>{api.name}</h1>
                    <p>API monitoring details and health history</p>
                </div>
            </div>

            {message && (
                <div className="project-message">
                    {message}
                </div>
            )}

            {error && (
                <div className="project-error">
                    {error}
                </div>
            )}

            <section className="project-section">
                <h2>API Overview</h2>

                <p><strong>API URL:</strong> {api.url}</p>
                <p><strong>HTTP Method:</strong> {api.httpMethod}</p>

                <p>
                    <strong>Current Status:</strong>{" "}
                    <span className={getStatusClass(api.currentStatus)}>
                        {api.currentStatus || "UNKNOWN"}
                    </span>
                </p>

                <p>
                    <strong>Monitoring:</strong>{" "}
                    {api.isActive ? "Active" : "Paused"}
                </p>

                <p>
                    <strong>Last Checked:</strong>{" "}
                    {formatDate(api.lastCheckedAt)}
                </p>

                <p>
                    <strong>Next Check:</strong>{" "}
                    {formatDate(api.nextCheckAt)}
                </p>

                <div className="api-details-actions">
                    <button
                        type="button"
                        onClick={handleProbe}
                        disabled={actionLoading}
                    >
                        {actionLoading
                            ? "Please wait..."
                            : "Check Health"}
                    </button>

                    <button
                        type="button"
                        onClick={handleToggleMonitoring}
                        disabled={actionLoading}
                    >
                        {api.isActive
                            ? "Pause Monitoring"
                            : "Resume Monitoring"}
                    </button>
                </div>
            </section>

            <section className="project-section">
                <h2>Monitoring Configuration</h2>

                <p>
                    <strong>Check Interval:</strong>{" "}
                    {api.intervalSeconds} seconds
                </p>

                <p>
                    <strong>Timeout:</strong>{" "}
                    {api.timeoutMs} ms
                </p>

                <p>
                    <strong>Slow Response Threshold:</strong>{" "}
                    {api.slowThresholdMs} ms
                </p>
            </section>

            <section className="project-section">
                <h2>Response Time Overview</h2>

                {history.length > 0 ? (
                    <ResponseTimeChart history={history} />
                ) : (
                    <p>No response-time data available yet.</p>
                )}
            </section>

            <section className="project-section">
                <h2>Health Check History</h2>

                {history.length === 0 ? (
                    <p>No health checks recorded yet.</p>
                ) : (
                    <div className="history-table-wrapper">
                        <table className="history-table">
                            <thead>
                                <tr>
                                    <th>Status</th>
                                    <th>HTTP Code</th>
                                    <th>Response Time</th>
                                    <th>Checked At</th>
                                </tr>
                            </thead>

                            <tbody>
                                {history.map((check) => (
                                    <tr key={check.id}>
                                        <td>
                                            <span className={getStatusClass(check.status)}>
                                                {check.status}
                                            </span>
                                        </td>

                                        <td>
                                            {check.httpStatusCode ?? "—"}
                                        </td>

                                        <td>
                                            {check.responseTimeMs != null
                                                ? `${check.responseTimeMs} ms`
                                                : "—"}
                                        </td>

                                        <td>
                                            {formatDate(check.checkedAt)}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}

                {pageInfo && pageInfo.totalPages > 1 && (
                    <div className="history-pagination">
                        <button
                            type="button"
                            disabled={pageInfo.first}
                            onClick={() => setPage((previous) => previous - 1)}
                        >
                            Previous
                        </button>

                        <span>
                            Page {pageInfo.number + 1} of {pageInfo.totalPages}
                        </span>

                        <button
                            type="button"
                            disabled={pageInfo.last}
                            onClick={() => setPage((previous) => previous + 1)}
                        >
                            Next
                        </button>
                    </div>
                )}
            </section>

        </div>
    );
}

export default ApiDetailsPage;

