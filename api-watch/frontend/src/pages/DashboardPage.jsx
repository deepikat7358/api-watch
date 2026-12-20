

import { useEffect, useState } from "react";

import { useAuth } from "../context/AuthContext";

import { getDashboardSummary } from "../api/dashboardApi";

import {
    getProjects,
    getMonitoredApis,
    getHealthCheckHistory
} from "../api/projectApi";

import ResponseTimeChart from "../components/ResponseTimeChart";

function DashboardPage() {

    const { user } = useAuth();

    const [summary, setSummary] = useState({
        totalApis: 0,
        upCount: 0,
        downCount: 0,
        slowCount: 0
    });

    const [history, setHistory] = useState([]);
    const [activity, setActivity] = useState([]);

    const [loading, setLoading] = useState(true);
    const [chartLoading, setChartLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {

        const fetchDashboardData = async () => {

            try {
                setLoading(true);
                setError("");

                const data = await getDashboardSummary();

                setSummary(data);

            } catch (err) {

                console.error("Dashboard API Error:", err);

                setError(
                    "Unable to load dashboard statistics."
                );

            } finally {
                setLoading(false);
            }

            try {

                setChartLoading(true);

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

                // Attach API names to their health-check records.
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

                setHistory(latestHistory);
                setActivity(latestHistory);

            } catch (err) {

                console.error(
                    "Dashboard History Error:",
                    err
                );

                setHistory([]);
                setActivity([]);

            } finally {
                setChartLoading(false);
            }
        };

        fetchDashboardData();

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
        }
    ];

    return (
        <div className="dashboard-page">

            <div className="dashboard-header">

                <div>
                    <h1>Dashboard</h1>
                    <p>
                        Monitor and manage your APIs in real time.
                    </p>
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

            <div className="dashboard-welcome">

                <h2>Welcome back, {user?.name}!</h2>

                <p>
                    Here's what's happening with your APIs today.
                </p>

            </div>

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
                                        {new Date(
                                            item.checkedAt
                                        ).toLocaleString()}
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



