
import { useEffect, useState } from "react";
import { getAlerts } from "../api/alertApi";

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

    const getEventClass = (eventType) => {
        return eventType?.toLowerCase() === "down"
            ? "alert-down"
            : "alert-recovery";
    };

    const downCount = alerts.filter(
        (alert) => alert.eventType === "DOWN"
    ).length;

    const recoveryCount = alerts.filter(
        (alert) => alert.eventType === "RECOVERY"
    ).length;

    if (loading) {
        return (
            <div className="projects-page">
                <p>Loading alerts...</p>
            </div>
        );
    }

    return (
        <div className="projects-page">

            <div className="dashboard-header">
                <div>
                    <h1>Alerts</h1>
                    <p>Monitor API downtime and recovery events.</p>
                </div>

                <button
                    type="button"
                    onClick={loadAlerts}
                    disabled={loading}
                >
                    Refresh Alerts
                </button>
            </div>

            {error && (
                <div className="project-error">
                    {error}
                </div>
            )}

            <div className="alert-summary">

                <div className="alert-summary-card">
                    <span>Total Events</span>
                    <h2>{alerts.length}</h2>
                </div>

                <div className="alert-summary-card">
                    <span>DOWN Events</span>
                    <h2>{downCount}</h2>
                </div>

                <div className="alert-summary-card">
                    <span>RECOVERY Events</span>
                    <h2>{recoveryCount}</h2>
                </div>

            </div>

            <section className="project-section">

                <h2>Alert History</h2>

                {alerts.length === 0 ? (
                    <p>No alerts recorded yet. Your APIs are being monitored.</p>
                ) : (
                    <div className="alert-list">

                        {alerts.map((alert) => {

                            const isRecovery =
                                alert.eventType === "RECOVERY";

                            return (
                                <div
                                    className="alert-item"
                                    key={alert.id}
                                >

                                    <div className="alert-item-header">

                                        <div>
                                            <span className={getEventClass(alert.eventType)}>
                                                {alert.eventType}
                                            </span>

                                            <h3>{alert.apiName}</h3>
                                        </div>

                                        <span className="alert-delivery-status">
                                            {alert.deliveryStatus || "Not available"}
                                        </span>

                                    </div>

                                    <p className="alert-api-url">
                                        {alert.apiUrl}
                                    </p>

                                    <div className="alert-details">

                                        <div>
                                            <span>
                                                {isRecovery ? "Recovered At" : "Started At"}
                                            </span>

                                            <strong>
                                                {formatDate(alert.startedAt)}
                                            </strong>
                                        </div>

                                        {!isRecovery && (
                                            <div>
                                                <span>Resolved At</span>

                                                <strong>
                                                    {formatDate(alert.resolvedAt)}
                                                </strong>
                                            </div>
                                        )}

                                        <div>
                                            <span>Downtime</span>

                                            <strong>
                                                {formatDowntime(alert.downtimeSeconds)}
                                            </strong>
                                        </div>

                                    </div>

                                </div>
                            );
                        })}

                    </div>
                )}

            </section>

        </div>
    );
}

export default AlertsPage;
