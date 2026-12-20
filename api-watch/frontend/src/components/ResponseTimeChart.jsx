
import {
    ResponsiveContainer,
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip
} from "recharts";

function ResponseTimeChart({ history }) {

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
                            stroke="#263247"
                        />

                        <XAxis
                            dataKey="time"
                            stroke="#94a3b8"
                            tick={{ fontSize: 12 }}
                        />

                        <YAxis
                            stroke="#94a3b8"
                            tick={{ fontSize: 12 }}
                            label={{
                                value: "Milliseconds",
                                angle: -90,
                                position: "insideLeft",
                                fill: "#94a3b8"
                            }}
                        />

                        <Tooltip
                            contentStyle={{
                                background: "#172033",
                                border: "1px solid #263247",
                                borderRadius: "8px",
                                color: "#f8fafc"
                            }}
                            formatter={(value) => [
                                `${value} ms`,
                                "Response Time"
                            ]}
                        />

                        <Line
                            type="monotone"
                            dataKey="responseTime"
                            stroke="#818cf8"
                            strokeWidth={3}
                            dot={{
                                r: 4,
                                fill: "#818cf8"
                            }}
                            activeDot={{ r: 7 }}
                        />

                    </LineChart>
                </ResponsiveContainer>

            )}

        </div>
    );
}

export default ResponseTimeChart;
