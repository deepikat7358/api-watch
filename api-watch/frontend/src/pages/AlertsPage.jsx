import { useEffect, useState } from "react";
import { getAlerts } from "../api/alertApi";
import "./AlertsPage.css";

function AlertsPage() {
    const [alerts, setAlerts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        loadAlerts();
    }, []);

    const loadAlerts = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getAlerts();
            setAlerts(data);
        } catch (err) {
            console.error("Alerts loading error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to load alerts."
            );
        } finally {
            setLoading(false);
        }
    };

    const formatDate = (dateValue) => {
        if (!dateValue) return "Not available";
        return new Date(dateValue).toLocaleString();
    };

    const formatDowntime = (seconds) => {
        if (seconds == null) return "Ongoing";

        if (seconds < 60) {
            return `${seconds} seconds`;
        }

        const minutes = Math.floor(seconds / 60);
        const remainingSeconds = seconds % 60;

        if (minutes < 60) {
            return remainingSeconds > 0
                ? `${minutes}m ${remainingSeconds}s`
                : `${minutes} minutes`;
        }

        const hours = Math.floor(minutes / 60);
        const remainingMinutes = minutes % 60;

        return `${hours}h ${remainingMinutes}m`;
    };

    const downCount = alerts.filter(
        (alert) => alert.eventType === "DOWN"
    ).length;

    const recoveryCount = alerts.filter(
        (alert) => alert.eventType === "RECOVERY"
    ).length;

    const renderBellIcon = () => (
        <svg viewBox="0 0 24 24" aria-hidden="true">
            <path
                d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
            />
        </svg>
    );

    const renderRefreshIcon = () => (
    <svg
        className="alerts-refresh-icon"
        viewBox="0 0 24 24"
        width="20"
        height="20"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        aria-hidden="true"
    >
        <path
            d="M20 7V3.5M20 7H16.5"
            stroke="currentColor"
            strokeWidth="2.2"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
        <path
            d="M20 7A8.5 8.5 0 1 0 21 13"
            stroke="currentColor"
            strokeWidth="2.2"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
    </svg>
);

    return (
        <div className="alerts-page">

            {/* Page Header */}
            <div className="alerts-header">

                <div className="alerts-heading">
                    <div className="alerts-heading-icon">
                        {renderBellIcon()}
                    </div>

                    <div>
                        <h1>Alerts</h1>
                        <p>
                            Monitor API downtime and recovery events.
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    className={`alerts-refresh-button ${loading ? "is-loading" : ""}`}
                    onClick={loadAlerts}
                    disabled={loading}
                    title="Refresh alerts"
                    aria-label="Refresh alerts"
                >
                    {renderRefreshIcon()}
                </button>

            </div>

            {/* Error Message */}
            {error && (
                <div className="alerts-error" role="alert">
                    {error}
                </div>
            )}

            {/* Summary Cards */}
            <div className="alerts-summary">

                <div className="alerts-summary-card">
                    <div className="alerts-summary-icon total">
                        {renderBellIcon()}
                    </div>

                    <div className="alerts-summary-info">
                        <span>Total Events</span>
                        <h2>{alerts.length}</h2>
                    </div>
                </div>

                <div className="alerts-summary-card">
                    <div className="alerts-summary-icon down">
                        <svg viewBox="0 0 24 24" aria-hidden="true">
                            <path
                                d="M12 5v14m-7-7 7 7 7-7"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="2.5"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                            />
                        </svg>
                    </div>

                    <div className="alerts-summary-info">
                        <span>Down Events</span>
                        <h2>{downCount}</h2>
                    </div>
                </div>

                <div className="alerts-summary-card">
                    <div className="alerts-summary-icon recovery">
                        <svg viewBox="0 0 24 24" aria-hidden="true">
                            <path
                                d="M12 19V5m-7 7 7-7 7 7"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="2.5"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                            />
                        </svg>
                    </div>

                    <div className="alerts-summary-info">
                        <span>Recovery Events</span>
                        <h2>{recoveryCount}</h2>
                    </div>
                </div>

            </div>

            {/* Alert History */}
            <section className="alerts-history-card">

                <div className="alerts-history-heading">
                    <div>
                        <h2>Alert History</h2>
                        <p>Recent API downtime and recovery notifications.</p>
                    </div>

                    <span className="alerts-history-count">
                        {alerts.length} Events
                    </span>
                </div>

                {loading ? (
                    <div className="alerts-loading">
                        <span className="alerts-spinner"></span>
                        <p>Loading alerts...</p>
                    </div>
                ) : alerts.length === 0 ? (
                    <div className="alerts-empty">
                        <div className="alerts-empty-icon">
                            {renderBellIcon()}
                        </div>
                        <h3>No alerts yet</h3>
                        <p>
                            Your API alerts will appear here when downtime
                            or recovery events are detected.
                        </p>
                    </div>
                ) : (
                    <div className="alerts-table-wrapper">
                        <table className="alerts-table">

                            <thead>
                                <tr>
                                    <th>Status</th>
                                    <th>API</th>
                                    <th>Notification</th>
                                    <th>Started at</th>
                                    <th>Resolved at</th>
                                    <th>Downtime</th>
                                </tr>
                            </thead>

                            <tbody>
                                {alerts.map((alert) => {
                                    const isDown =
                                        alert.eventType?.toUpperCase() === "DOWN";

                                    const deliveryStatus =
                                        alert.deliveryStatus?.toUpperCase();

                                    const isSent = deliveryStatus === "SENT";
                                    const isFailed = deliveryStatus === "FAILED";

                                    return (
                                        <tr key={alert.id}>

                                            <td>
                                                <span
                                                    className={`alerts-status-pill ${
                                                        isDown ? "down" : "recovery"
                                                    }`}
                                                >
                                                    {isDown ? "DOWN" : "RECOVERY"}
                                                </span>
                                            </td>

                                            <td>
                                                <div className="alerts-api-name">
                                                    {alert.apiName}
                                                </div>
                                                <div className="alerts-api-url">
                                                    {alert.apiUrl}
                                                </div>
                                            </td>

                                            <td>
                                                <span
                                                    className={`alerts-notification ${
                                                        isSent
                                                            ? "sent"
                                                            : isFailed
                                                            ? "failed"
                                                            : "unavailable"
                                                    }`}
                                                >
                                                    {isSent
                                                        ? "Sent"
                                                        : isFailed
                                                        ? "Failed"
                                                        : "Not available"}
                                                </span>
                                            </td>

                                            <td className="alerts-date">
                                                {formatDate(alert.startedAt)}
                                            </td>

                                            <td className="alerts-date">
                                                {formatDate(alert.resolvedAt)}
                                            </td>

                                            <td>
                                                <span
                                                    className={
                                                        alert.downtimeSeconds == null
                                                            ? "alerts-ongoing"
                                                            : "alerts-downtime"
                                                    }
                                                >
                                                    {formatDowntime(
                                                        alert.downtimeSeconds
                                                    )}
                                                </span>
                                            </td>

                                        </tr>
                                    );
                                })}
                            </tbody>

                        </table>
                    </div>
                )}

            </section>

        </div>
    );
}

export default AlertsPage;