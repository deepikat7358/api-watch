
import { useEffect, useState } from "react";
import "./DashboardPage.css";

import { useAuth } from "../context/AuthContext";

import { getDashboardSummary } from "../api/dashboardApi";
import { getAlerts } from "../api/alertApi";

import {
    getProjects,
    getMonitoredApis,
    getHealthCheckHistory
} from "../api/projectApi";

import ResponseTimeChart from "../components/ResponseTimeChart";

function formatDate(value) {
    if (!value) return "N/A";

    return new Date(value).toLocaleString();
}

function formatDowntime(seconds) {
    if (seconds === null || seconds === undefined) {
        return "N/A";
    }

    if (seconds < 60) {
        return `${seconds} seconds`;
    }

    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;

    return `${minutes}m ${remainingSeconds}s`;
}

function DashboardPage() {

    const { user } = useAuth();

    const [summary, setSummary] = useState({
        totalApis: 0,
        upCount: 0,
        downCount: 0,
        slowCount: 0,
        uptimePercentage: 0
    });

    const [alerts, setAlerts] = useState([]);
    const [history, setHistory] = useState([]);
    const [activity, setActivity] = useState([]);

    const [loading, setLoading] = useState(true);
    const [chartLoading, setChartLoading] = useState(true);

    const [error, setError] = useState("");
    const [incidentError, setIncidentError] = useState("");

    const [lastUpdated, setLastUpdated] = useState(null);

    // Refresh dashboard data every 30 seconds.
    useEffect(() => {

        let cancelled = false;

        const fetchLiveData = async () => {

            try {

                const data = await getDashboardSummary();

                if (!cancelled) {
                    setSummary(data);
                    setError("");
                }

            } catch (err) {

                console.error("Dashboard API Error:", err);

                if (!cancelled) {
                    setError(
                        "Unable to load dashboard statistics."
                    );
                }

            } finally {

                if (!cancelled) {
                    setLoading(false);
                }

            }

            try {

                const alertData = await getAlerts();

                if (!cancelled) {
                    setAlerts(alertData);
                    setIncidentError("");
                }

            } catch (err) {

                console.error("Alerts API Error:", err);

                if (!cancelled) {
                    setIncidentError(
                        "Unable to load recent incidents."
                    );
                }

            }

            if (!cancelled) {
                setLastUpdated(new Date());
            }
        };

        fetchLiveData();

        const refreshInterval = setInterval(
            fetchLiveData,
            30000
        );

        return () => {
            cancelled = true;
            clearInterval(refreshInterval);
        };

    }, []);

    // Load chart and recent API activity history.
    useEffect(() => {

        let cancelled = false;

        const fetchHistory = async () => {

            try {

                const projects = await getProjects();

                const apiLists = await Promise.all(
                    projects.map((project) =>
                        getMonitoredApis(project.id)
                    )
                );

                const allApis = apiLists.flat();

                const historyPages = await Promise.all(
                    allApis.map((api) =>
                        getHealthCheckHistory(api.id)
                    )
                );

                const allHistory = historyPages.flatMap(
                    (page, index) =>
                        (page.content || []).map((check) => ({
                            ...check,
                            apiName: allApis[index].name
                        }))
                );

                const latestHistory = allHistory
                    .sort(
                        (a, b) =>
                            new Date(b.checkedAt) -
                            new Date(a.checkedAt)
                    )
                    .slice(0, 10);

                if (!cancelled) {
                    setHistory(latestHistory);
                    setActivity(latestHistory);
                }

            } catch (err) {

                console.error(
                    "Dashboard History Error:",
                    err
                );

                if (!cancelled) {
                    setHistory([]);
                    setActivity([]);
                }

            } finally {

                if (!cancelled) {
                    setChartLoading(false);
                }

            }
        };

        fetchHistory();

        return () => {
            cancelled = true;
        };

    }, []);

    const statistics = [
        {
            title: "Total Monitored APIs",
            value: summary.totalApis,
            icon: "#",
            color: "blue"
        },
        {
            title: "APIs UP",
            value: summary.upCount,
            icon: "+",
            color: "green"
        },
        {
            title: "APIs DOWN",
            value: summary.downCount,
            icon: "!",
            color: "red"
        },
        {
            title: "Slow APIs",
            value: summary.slowCount,
            icon: "~",
            color: "orange"
        },
        {
            title: "24-Hour Uptime",
            value: `${Number(
                summary.uptimePercentage ?? 0
            ).toFixed(2)}%`,
            icon: "%",
            color: "purple"
        }
    ];

    return (
        <div className="dashboard-page">

            {/* Dashboard Header */}

            <div className="dashboard-header">

                <div>
                    <h1>Dashboard</h1>

                    <p>
                        Monitor and manage your APIs in real time.
                    </p>

                    <div className="live-update-info">
                        <span className="live-indicator"></span>
                        Live · Refreshes every 30 seconds

                        {lastUpdated && (
                            <span>
                                Last updated:{" "}
                                {lastUpdated.toLocaleTimeString()}
                            </span>
                        )}
                    </div>
                </div>

                <div className="dashboard-user">

                    <div className="user-avatar">
                        {user?.name?.charAt(0).toUpperCase()}
                    </div>

                    <div>
                        <h4>{user?.name}</h4>
                        <span>{user?.role}</span>
                    </div>

                </div>

            </div>

            {/* Welcome Section */}

            <div className="dashboard-welcome">

                <h2>Welcome back, {user?.name}!</h2>

                <p>
                    Here's what's happening with your APIs today.
                </p>

            </div>

            {/* Statistics */}

            <div className="statistics-grid">

                {statistics.map((item) => (

                    <div
                        className="stat-card"
                        key={item.title}
                    >

                        <div className={`stat-icon ${item.color}`}>
                            {item.icon}
                        </div>

                        <div className="stat-details">

                            <p>{item.title}</p>

                            <h2>
                                {loading ? "..." : item.value}
                            </h2>

                        </div>

                    </div>

                ))}

            </div>

            {error && (
                <p className="dashboard-error">
                    {error}
                </p>
            )}

            {/* Response Time Chart */}

            <div className="dashboard-chart-container">

                {chartLoading ? (

                    <div className="response-chart-section">
                        Loading response-time history...
                    </div>

                ) : (

                    <ResponseTimeChart history={history} />

                )}

            </div>

            {/* Recent Incidents */}

            <div className="recent-incidents-section">

                <div className="recent-incidents-header">

                    <div>
                        <h2>Recent Incidents</h2>

                        <p>
                            Downtime and recovery events from your APIs.
                        </p>
                    </div>

                    <span>Latest 5 incidents</span>

                </div>

                {incidentError ? (

                    <div className="incident-empty">
                        {incidentError}
                    </div>

                ) : alerts.length === 0 ? (

                    <div className="incident-empty">
                        No incidents reported yet.
                    </div>

                ) : (

                    <div className="incident-list">

                        {alerts.slice(0, 5).map((alert) => (

                            <div
                                className="incident-item"
                                key={alert.id}
                            >

                                <div className="incident-main">

                                    <div>
                                        <h4>{alert.apiName}</h4>

                                        <p>{alert.apiUrl}</p>
                                    </div>

                                    <span
                                        className={`incident-type ${alert.eventType?.toLowerCase()}`}
                                    >
                                        {alert.eventType}
                                    </span>

                                </div>

                                <div className="incident-meta">

                                    <span>
                                        Started: {formatDate(alert.startedAt)}
                                    </span>

                                    <span>
                                        {alert.eventType === "RECOVERY"
                                            ? `Recovered: ${formatDate(alert.startedAt)}`
                                            : alert.resolvedAt
                                                ? `Resolved: ${formatDate(alert.resolvedAt)}`
                                                : "Status: Ongoing"}
                                    </span>

                                    <span>
                                        Downtime: {formatDowntime(
                                            alert.downtimeSeconds
                                        )}
                                    </span>

                                </div>

                            </div>

                        ))}

                    </div>

                )}

            </div>

            {/* Recent API Activity */}

            <div className="recent-activity-section">

                <div className="recent-activity-header">

                    <div>
                        <h2>Recent API Activity</h2>

                        <p>
                            Latest health checks from your monitored APIs.
                        </p>
                    </div>

                    <span>Last 10 checks</span>

                </div>

                {chartLoading ? (

                    <div className="activity-empty">
                        Loading recent activity...
                    </div>

                ) : activity.length === 0 ? (

                    <div className="activity-empty">
                        No API activity available yet.
                    </div>

                ) : (

                    <div className="activity-list">

                        {activity.map((item) => (

                            <div
                                className="activity-item"
                                key={item.id}
                            >

                                <div className="activity-api-info">

                                    <h4>{item.apiName}</h4>

                                    <span>
                                        {formatDate(item.checkedAt)}
                                    </span>

                                </div>

                                <div className="activity-details">

                                    <span
                                        className={`activity-status ${item.status?.toLowerCase()}`}
                                    >
                                        {item.status}
                                    </span>

                                    <span className="activity-response">
                                        {item.responseTimeMs !== null
                                            ? `${item.responseTimeMs} ms`
                                            : "N/A"}
                                    </span>

                                </div>

                            </div>

                        ))}

                    </div>

                )}

            </div>

        </div>
    );
}

export default DashboardPage;
