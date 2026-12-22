
import {
    ResponsiveContainer,
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip
} from "recharts";

import { useTheme } from "../context/ThemeContext";

function ResponseTimeChart({ history }) {

    const { theme } = useTheme();
    const isLight = theme === "light";

    const chartColors = {
        grid: isLight ? "#dbe7f5" : "#263247",
        text: isLight ? "#64748b" : "#94a3b8",
        tooltipBg: isLight ? "#ffffff" : "#172033",
        tooltipBorder: isLight ? "#dce7f5" : "#263247",
        tooltipText: isLight ? "#172554" : "#f8fafc",
        line: isLight ? "#2563eb" : "#818cf8"
    };

    const chartData = [...history]
        .filter((item) => item.responseTimeMs !== null)
        .reverse()
        .map((item) => ({
            time: new Date(item.checkedAt).toLocaleTimeString(
                [],
                {
                    hour: "2-digit",
                    minute: "2-digit"
                }
            ),
            responseTime: item.responseTimeMs,
            status: item.status
        }));

    return (
        <div className="response-chart-section">

            <div className="response-chart-header">
                <div>
                    <h2>Response Time Overview</h2>
                    <p>API response time across recent health checks</p>
                </div>

                <span>Last 10 checks</span>
            </div>

            {chartData.length === 0 ? (

                <div className="chart-empty">
                    No response-time data available yet.
                </div>

            ) : (

                <ResponsiveContainer width="100%" height={300}>
                    <LineChart
                        data={chartData}
                        margin={{
                            top: 15,
                            right: 20,
                            left: 5,
                            bottom: 5
                        }}
                    >
                        <CartesianGrid
                            strokeDasharray="3 3"
                            stroke={chartColors.grid}
                        />

                        <XAxis
                            dataKey="time"
                            stroke={chartColors.text}
                            tick={{
                                fontSize: 12,
                                fill: chartColors.text
                            }}
                        />

                        <YAxis
                            stroke={chartColors.text}
                            tick={{
                                fontSize: 12,
                                fill: chartColors.text
                            }}
                            label={{
                                value: "Milliseconds",
                                angle: -90,
                                position: "insideLeft",
                                fill: chartColors.text
                            }}
                        />

                        <Tooltip
                            contentStyle={{
                                background: chartColors.tooltipBg,
                                border: `1px solid ${chartColors.tooltipBorder}`,
                                borderRadius: "10px",
                                color: chartColors.tooltipText,
                                boxShadow: isLight
                                    ? "0 5px 18px rgba(37,99,235,0.10)"
                                    : "0 5px 18px rgba(0,0,0,0.25)"
                            }}
                            itemStyle={{
                                color: chartColors.line
                            }}
                            labelStyle={{
                                color: chartColors.tooltipText
                            }}
                            formatter={(value) => [
                                `${value} ms`,
                                "Response Time"
                            ]}
                        />

                        <Line
                            type="monotone"
                            dataKey="responseTime"
                            stroke={chartColors.line}
                            strokeWidth={3}
                            dot={{
                                r: 4,
                                fill: chartColors.line,
                                strokeWidth: 0
                            }}
                            activeDot={{
                                r: 7,
                                fill: chartColors.line,
                                stroke: isLight ? "#ffffff" : "#172033",
                                strokeWidth: 2
                            }}
                        />

                    </LineChart>
                </ResponsiveContainer>

            )}

        </div>
    );
}

export default ResponseTimeChart;
