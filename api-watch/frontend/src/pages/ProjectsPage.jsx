
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import "./ProjectsPage.css";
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

            <div className="projects-page-decoration projects-decoration-one"></div>
            <div className="projects-page-decoration projects-decoration-two"></div>

            <div className="projects-page-content">

                <div className="dashboard-header projects-header">
                    <div className="projects-heading">
                        <div className="projects-title-icon">
                            <svg viewBox="0 0 24 24" fill="none">
                                <path
                                    d="M3 7.5A2.5 2.5 0 0 1 5.5 5H10l2 2h6.5A2.5 2.5 0 0 1 21 9.5v8a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 17.5v-10Z"
                                    stroke="currentColor"
                                    strokeWidth="1.8"
                                    strokeLinejoin="round"
                                />
                                <path
                                    d="M3.5 10h17"
                                    stroke="currentColor"
                                    strokeWidth="1.8"
                                />
                            </svg>
                        </div>

                        <div>
                            <h1>Projects</h1>
                            <p>Create projects and monitor your APIs.</p>
                        </div>
                    </div>
                </div>

                {message && (
                    <div className="project-message">
                        <span className="project-alert-icon">✓</span>
                        {message}
                    </div>
                )}

                {error && (
                    <div className="project-error">
                        <span className="project-alert-icon">!</span>
                        {error}
                    </div>
                )}

                <section className="project-section">

                    <div className="project-section-heading">
                        <div className="project-section-icon">
                            <svg viewBox="0 0 24 24" fill="none">
                                <path
                                    d="M12 5v14M5 12h14"
                                    stroke="currentColor"
                                    strokeWidth="2.2"
                                    strokeLinecap="round"
                                />
                            </svg>
                        </div>

                        <div>
                            <h2>Create New Project</h2>
                            <span className="project-heading-underline"></span>
                        </div>
                    </div>

                    <form onSubmit={handleProjectSubmit}>

                        <div className="project-input-group">
                            <span className="project-input-icon">
                                <svg viewBox="0 0 24 24" fill="none">
                                    <path
                                        d="M6 3.5h8l4 4V20H6V3.5Z"
                                        stroke="currentColor"
                                        strokeWidth="1.7"
                                        strokeLinejoin="round"
                                    />
                                    <path
                                        d="M14 3.5V8h4M9 12h6M9 15.5h6"
                                        stroke="currentColor"
                                        strokeWidth="1.7"
                                        strokeLinecap="round"
                                    />
                                </svg>
                            </span>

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
                        </div>

                        <div className="project-input-group project-textarea-group">
                            <span className="project-input-icon">
                                <svg viewBox="0 0 24 24" fill="none">
                                    <path
                                        d="M5 5h14M5 9h14M5 13h9M5 17h7"
                                        stroke="currentColor"
                                        strokeWidth="1.8"
                                        strokeLinecap="round"
                                    />
                                </svg>
                            </span>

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
                        </div>

                        <button
                            className="project-primary-button"
                            type="submit"
                            disabled={saving}
                        >
                            <svg viewBox="0 0 24 24" fill="none">
                                <path
                                    d="m21 3-7.2 18-3.8-7-7-3.8L21 3Z"
                                    stroke="currentColor"
                                    strokeWidth="1.8"
                                    strokeLinejoin="round"
                                />
                                <path
                                    d="m10 14 5-5"
                                    stroke="currentColor"
                                    strokeWidth="1.8"
                                    strokeLinecap="round"
                                />
                            </svg>
                            {saving ? "Creating..." : "Create Project"}
                        </button>

                    </form>

                </section>

                <section className="project-section">

                    <div className="project-section-heading">
                        <div className="project-section-icon">
                            <svg viewBox="0 0 24 24" fill="none">
                                <path
                                    d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z"
                                    stroke="currentColor"
                                    strokeWidth="1.7"
                                    strokeLinejoin="round"
                                />
                                <path
                                    d="m4.5 7.7 7.5 4.2 7.5-4.2M12 12v8.5M8 5.2l8 4.5"
                                    stroke="currentColor"
                                    strokeWidth="1.7"
                                    strokeLinejoin="round"
                                />
                            </svg>
                        </div>

                        <div>
                            <h2>My Projects</h2>
                            <span className="project-heading-underline"></span>
                        </div>
                    </div>

                    {loading ? (
                        <p>Loading projects...</p>
                    ) : projects.length === 0 ? (
                        <p>No projects yet. Create your first project.</p>
                    ) : (
                        <>
                            <select
                                className="project-dropdown"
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
                                    <div className="selected-project-icon">
                                        <svg viewBox="0 0 24 24" fill="none">
                                            <path
                                                d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z"
                                                stroke="currentColor"
                                                strokeWidth="1.7"
                                                strokeLinejoin="round"
                                            />
                                            <path
                                                d="m4.5 7.7 7.5 4.2 7.5-4.2M12 12v9"
                                                stroke="currentColor"
                                                strokeWidth="1.7"
                                                strokeLinejoin="round"
                                            />
                                        </svg>
                                    </div>

                                    <div className="selected-project-details">
                                        <h3>{selectedProject.name}</h3>
                                        <p>
                                            {selectedProject.description ||
                                                "No description"}
                                        </p>
                                    </div>
                                </div>
                            )}
                        </>
                    )}

                </section>

                {selectedProject && (
                    <>
                        <section className="project-section">

                            <div className="project-section-heading">
                                <div className="project-section-icon">
                                    <svg viewBox="0 0 24 24" fill="none">
                                        <path
                                            d="M12 5v14M5 12h14"
                                            stroke="currentColor"
                                            strokeWidth="2"
                                            strokeLinecap="round"
                                        />
                                    </svg>
                                </div>

                                <div>
                                    <h2>Add Monitored API</h2>
                                    <span className="project-heading-underline"></span>
                                </div>
                            </div>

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

                                <button
                                    className="project-primary-button"
                                    type="submit"
                                    disabled={saving}
                                >
                                    {saving ? "Adding..." : "Add Monitored API"}
                                </button>

                            </form>

                        </section>

                        <section className="project-section">

                            <div className="project-section-heading">
                                <div className="project-section-icon">
                                    <svg viewBox="0 0 24 24" fill="none">
                                        <path
                                            d="M4 6h16M4 12h16M4 18h16"
                                            stroke="currentColor"
                                            strokeWidth="1.8"
                                            strokeLinecap="round"
                                        />
                                        <circle cx="8" cy="6" r="1.5" fill="currentColor" />
                                        <circle cx="15" cy="12" r="1.5" fill="currentColor" />
                                        <circle cx="10" cy="18" r="1.5" fill="currentColor" />
                                    </svg>
                                </div>

                                <div>
                                    <h2>Monitored APIs</h2>
                                    <span className="project-heading-underline"></span>
                                </div>
                            </div>

                            {apis.length === 0 ? (
                                <p>No monitored APIs in this project yet.</p>
                            ) : (
                                <div className="api-list">

                                    {apis.map((api) => (

                                        <div className="api-item" key={api.id}>

                                            <div className="api-item-details">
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
        </div>
    );
}

export default ProjectsPage;
