
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import {
    getProjects,
    createProject,
    getMonitoredApis,
    createMonitoredApi,
    probeMonitoredApi
} from "../api/projectApi";

function ProjectsPage() {

    const navigate = useNavigate();

    const [projects, setProjects] = useState([]);
    const [selectedProject, setSelectedProject] = useState(null);
    const [apis, setApis] = useState([]);

    const [projectForm, setProjectForm] = useState({
        name: "",
        description: ""
    });

    const [apiForm, setApiForm] = useState({
        name: "",
        url: "",
        httpMethod: "GET",
        intervalSeconds: 60,
        timeoutMs: 5000,
        slowThresholdMs: 2000
    });

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [probingId, setProbingId] = useState(null);

    useEffect(() => {
        loadProjects();
    }, []);

    const loadProjects = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getProjects();
            setProjects(data);

            if (data.length > 0) {
                setSelectedProject(data[0]);
                await loadApis(data[0].id);
            }
        } catch (err) {
            console.error("Project loading error:", err);
            setError("Unable to load projects.");
        } finally {
            setLoading(false);
        }
    };

    const loadApis = async (projectId) => {
        try {
            const data = await getMonitoredApis(projectId);
            setApis(data);
        } catch (err) {
            console.error("API loading error:", err);
            setError("Unable to load monitored APIs.");
        }
    };

    const handleProjectChange = async (event) => {
        const projectId = Number(event.target.value);

        const project = projects.find(
            (item) => item.id === projectId
        );

        if (!project) return;

        setSelectedProject(project);
        setApis([]);
        setMessage("");
        setError("");

        await loadApis(projectId);
    };

    const handleProjectSubmit = async (event) => {
        event.preventDefault();

        try {
            setSaving(true);
            setMessage("");
            setError("");

            const createdProject = await createProject(projectForm);

            setProjects((previous) => [
                ...previous,
                createdProject
            ]);

            setSelectedProject(createdProject);
            setApis([]);

            setProjectForm({
                name: "",
                description: ""
            });

            setMessage("Project created successfully.");
        } catch (err) {
            console.error("Project creation error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to create project."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleApiChange = (event) => {
        const { name, value } = event.target;

        setApiForm((previous) => ({
            ...previous,
            [name]: [
                "intervalSeconds",
                "timeoutMs",
                "slowThresholdMs"
            ].includes(name)
                ? Number(value)
                : value
        }));
    };

    const handleApiSubmit = async (event) => {
        event.preventDefault();

        if (!selectedProject) {
            setError("Please create or select a project first.");
            return;
        }

        try {
            setSaving(true);
            setMessage("");
            setError("");

            await createMonitoredApi(
                selectedProject.id,
                apiForm
            );

            setApiForm({
                name: "",
                url: "",
                httpMethod: "GET",
                intervalSeconds: 60,
                timeoutMs: 5000,
                slowThresholdMs: 2000
            });

            await loadApis(selectedProject.id);

            setMessage("Monitored API added successfully.");
        } catch (err) {
            console.error("API creation error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to add monitored API."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleProbe = async (apiId) => {
        try {
            setProbingId(apiId);
            setError("");
            setMessage("");

            await probeMonitoredApi(apiId);

            await loadApis(selectedProject.id);

            setMessage("API health check completed.");
        } catch (err) {
            console.error("API probe error:", err);
            setError(
                err.response?.data?.message ||
                "Unable to check API health."
            );
        } finally {
            setProbingId(null);
        }
    };

    const handleViewDetails = (apiId) => {
        navigate(`/apis/${apiId}`);
    };

    return (
        <div className="projects-page">

            <div className="dashboard-header">
                <div>
                    <h1>Projects</h1>
                    <p>Create projects and monitor your APIs.</p>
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

                <h2>Create New Project</h2>

                <form onSubmit={handleProjectSubmit}>

                    <input
                        type="text"
                        name="name"
                        placeholder="Project name"
                        value={projectForm.name}
                        onChange={(event) =>
                            setProjectForm({
                                ...projectForm,
                                name: event.target.value
                            })
                        }
                        maxLength={150}
                        required
                    />

                    <textarea
                        name="description"
                        placeholder="Project description"
                        value={projectForm.description}
                        onChange={(event) =>
                            setProjectForm({
                                ...projectForm,
                                description: event.target.value
                            })
                        }
                        maxLength={2000}
                    />

                    <button type="submit" disabled={saving}>
                        {saving ? "Creating..." : "Create Project"}
                    </button>

                </form>

            </section>

            <section className="project-section">

                <h2>My Projects</h2>

                {loading ? (
                    <p>Loading projects...</p>
                ) : projects.length === 0 ? (
                    <p>No projects yet. Create your first project.</p>
                ) : (
                    <>
                        <select
                            value={selectedProject?.id || ""}
                            onChange={handleProjectChange}
                        >
                            {projects.map((project) => (
                                <option
                                    key={project.id}
                                    value={project.id}
                                >
                                    {project.name}
                                </option>
                            ))}
                        </select>

                        {selectedProject && (
                            <div className="selected-project">
                                <h3>{selectedProject.name}</h3>
                                <p>
                                    {selectedProject.description ||
                                        "No description"}
                                </p>
                            </div>
                        )}
                    </>
                )}

            </section>

            {selectedProject && (
                <>
                    <section className="project-section">

                        <h2>Add Monitored API</h2>

                        <form onSubmit={handleApiSubmit}>

                            <input
                                type="text"
                                name="name"
                                placeholder="API name"
                                value={apiForm.name}
                                onChange={handleApiChange}
                                maxLength={150}
                                required
                            />

                            <input
                                type="url"
                                name="url"
                                placeholder="https://example.com/api"
                                value={apiForm.url}
                                onChange={handleApiChange}
                                required
                            />

                            <select
                                name="httpMethod"
                                value={apiForm.httpMethod}
                                onChange={handleApiChange}
                            >
                                {[
                                    "GET",
                                    "POST",
                                    "PUT",
                                    "PATCH",
                                    "DELETE"
                                ].map((method) => (
                                    <option key={method} value={method}>
                                        {method}
                                    </option>
                                ))}
                            </select>

                            <label>Monitoring interval (seconds)</label>
                            <input
                                type="number"
                                name="intervalSeconds"
                                min="30"
                                value={apiForm.intervalSeconds}
                                onChange={handleApiChange}
                                required
                            />

                            <label>Timeout (milliseconds)</label>
                            <input
                                type="number"
                                name="timeoutMs"
                                min="1000"
                                max="30000"
                                value={apiForm.timeoutMs}
                                onChange={handleApiChange}
                                required
                            />

                            <label>Slow threshold (milliseconds)</label>
                            <input
                                type="number"
                                name="slowThresholdMs"
                                min="1"
                                max="30000"
                                value={apiForm.slowThresholdMs}
                                onChange={handleApiChange}
                                required
                            />

                            <button type="submit" disabled={saving}>
                                {saving ? "Adding..." : "Add Monitored API"}
                            </button>

                        </form>

                    </section>

                    <section className="project-section">

                        <h2>Monitored APIs</h2>

                        {apis.length === 0 ? (
                            <p>No monitored APIs in this project yet.</p>
                        ) : (
                            <div className="api-list">

                                {apis.map((api) => (

                                    <div className="api-item" key={api.id}>

                                        <div>
                                            <h3>{api.name}</h3>
                                            <p>{api.url}</p>
                                            <span>
                                                {api.httpMethod} · {api.currentStatus}
                                            </span>
                                        </div>

                                        <div className="api-item-actions">

                                            <button
                                                type="button"
                                                disabled={probingId === api.id}
                                                onClick={() => handleProbe(api.id)}
                                            >
                                                {probingId === api.id
                                                    ? "Checking..."
                                                    : "Check Health"}
                                            </button>

                                            <button
                                                type="button"
                                                onClick={() => handleViewDetails(api.id)}
                                            >
                                                View Details
                                            </button>

                                        </div>

                                    </div>

                                ))}

                            </div>
                        )}

                    </section>
                </>
            )}

        </div>
    );
}

export default ProjectsPage;
