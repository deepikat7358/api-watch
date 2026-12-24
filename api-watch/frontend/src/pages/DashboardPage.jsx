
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

                                   {/* Welcome Banner */}

            <div className="dashboard-welcome">

                <svg className="welcome-waves" viewBox="0 0 1000 110" preserveAspectRatio="none" aria-hidden="true">
                    <path
                        d="M0 65 C180 5 300 120 500 65 S820 15 1000 55 L1000 110 L0 110 Z"
                        fill="white"
                        opacity="0.12"
                    />
                    <path
                        d="M0 85 C220 35 350 110 580 75 S850 45 1000 80 L1000 110 L0 110 Z"
                        fill="white"
                        opacity="0.10"
                    />
                </svg>

                <div className="welcome-shield">
                    <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <path
                            d="M12 2.8L19 5.7V11.2C19 15.7 16.1 19.2 12 21.2C7.9 19.2 5 15.7 5 11.2V5.7L12 2.8Z"
                            fill="#0A66F5"
                        />
                        <path
                            d="M8.5 12.1L10.8 14.4L15.8 9.4"
                            stroke="white"
                            strokeWidth="2"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                        />
                    </svg>
                </div>

                <div className="welcome-content">
                    <h2>Welcome back, {user?.name || "there"}!</h2>
                    <p>Here's what's happening with your APIs today.</p>
                </div>

                <div className="welcome-chart-icon">
                    <svg viewBox="0 0 64 64" fill="none" aria-hidden="true">
                        <path
                            d="M10 52V12M10 52H56"
                            stroke="currentColor"
                            strokeWidth="3"
                            strokeLinecap="round"
                        />
                        <rect x="17" y="32" width="9" height="20" rx="2" fill="currentColor"/>
                        <rect x="31" y="21" width="9" height="31" rx="2" fill="currentColor"/>
                        <rect x="45" y="10" width="9" height="42" rx="2" fill="currentColor"/>
                    </svg>
                </div>

            </div>

            {/* Statistics Cards */}

            <div className="statistics-grid">
                {statistics.map((item) => (
                    <div
                        className={`stat-card stat-card-${item.color}`}
                        key={item.title}
                    >
                        <svg
                            className={`stat-card-wave stat-card-wave-${item.color}`}
                            viewBox="0 0 200 40"
                            preserveAspectRatio="none"
                            aria-hidden="true"
                        >
                            <path
                                d="M0 28 C35 10 65 12 100 24 C135 36 165 8 200 14 L200 40 L0 40 Z"
                                fill="currentColor"
                                fillOpacity="0.10"
                            />
                            <path
                                d="M0 34 C40 22 70 40 110 32 C150 24 175 22 200 30 L200 40 L0 40 Z"
                                fill="currentColor"
                                fillOpacity="0.14"
                            />
                        </svg>

                        <div className={`stat-icon ${item.color}`}>
                            {item.color === "orange" ? (
                                <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                                    <path
                                        d="M3 17L9 11L13 15L21 6"
                                        stroke="currentColor"
                                        strokeWidth="2.2"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                    />
                                    <path
                                        d="M15 6H21V12"
                                        stroke="currentColor"
                                        strokeWidth="2.2"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                    />
                                </svg>
                            ) : (
                                item.icon
                            )}
                        </div>

                        <div className="stat-details">
                            <p>{item.title}</p>
                            <h2>{loading ? "..." : item.value}</h2>
                        </div>
                    </div>
                ))}
            </div>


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
