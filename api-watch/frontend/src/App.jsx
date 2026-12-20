

import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { checkBackend } from "./api/testApi";

function LoginPage() {
    const [backendStatus, setBackendStatus] = useState("Checking...");

    useEffect(() => {
        checkBackend()
            .then((response) => {
                setBackendStatus(response);
            })
            .catch((error) => {
                console.error("Backend connection failed:", error);
                setBackendStatus("Backend Connection Failed");
            });
    }, []);

    return (
        <div>
            <h1>API Watch - Login Page</h1>
            <h2>Backend Status: {backendStatus}</h2>
        </div>
    );
}

function RegisterPage() {
    return <h1>API Watch - Register Page</h1>;
}

function DashboardPage() {
    return <h1>API Watch - Dashboard</h1>;
}

function ProjectsPage() {
    return <h1>API Watch - Projects</h1>;
}

function AlertsPage() {
    return <h1>API Watch - Alerts</h1>;
}

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Navigate to="/login" replace />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/projects" element={<ProjectsPage />} />
                <Route path="/alerts" element={<AlertsPage />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
