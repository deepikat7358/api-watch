
import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useTheme } from "../context/ThemeContext";

function SidebarIcon({ type }) {
    const common = {
        width: 20,
        height: 20,
        viewBox: "0 0 24 24",
        fill: "none",
        stroke: "currentColor",
        strokeWidth: 1.8,
        strokeLinecap: "round",
        strokeLinejoin: "round"
    };

    switch (type) {
        case "dashboard":
            return (
                <svg {...common}>
                    <rect x="3" y="3" width="7" height="7" rx="1" />
                    <rect x="14" y="3" width="7" height="7" rx="1" />
                    <rect x="3" y="14" width="7" height="7" rx="1" />
                    <rect x="14" y="14" width="7" height="7" rx="1" />
                </svg>
            );

        case "projects":
            return (
                <svg {...common}>
                    <path d="M3 7a2 2 0 0 1 2-2h5l2 2h7a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
                    <path d="M3 10h18" />
                </svg>
            );

        case "alerts":
            return (
                <svg {...common}>
                    <path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9" />
                    <path d="M10 21h4" />
                </svg>
            );

        case "logout":
            return (
                <svg {...common}>
                    <path d="M10 17l5-5-5-5" />
                    <path d="M15 12H3" />
                    <path d="M12 3h6a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-6" />
                </svg>
            );

        default:
            return null;
    }
}

function Sidebar() {
    const { logout } = useAuth();
    const { theme, toggleTheme } = useTheme();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login", { replace: true });
    };

    const navigationItems = [
        { name: "Dashboard", path: "/dashboard", icon: "dashboard" },
        { name: "Projects", path: "/projects", icon: "projects" },
        { name: "Alerts", path: "/alerts", icon: "alerts" }
    ];

    return (
        <aside className="sidebar">

        <div className="sidebar-brand">
        <img
        src="/api-lens-icon.png"
        alt="API Lens Logo"
        className="brand-logo"
        />

        <div className="brand-text">
        <h2>API Lens</h2>
        <p>Monitor • Analyze • Alert</p>
        </div>
        </div>

            <div className="sidebar-section">
                <p className="sidebar-heading">MENU</p>

                <nav className="sidebar-navigation">
                    {navigationItems.map((item) => (
                        <NavLink
                            key={item.path}
                            to={item.path}
                            className={({ isActive }) =>
                                isActive
                                    ? "sidebar-link active"
                                    : "sidebar-link"
                            }
                        >
                            <span className="sidebar-icon">
                                <SidebarIcon type={item.icon} />
                            </span>
                            <span>{item.name}</span>
                        </NavLink>
                    ))}
                </nav>
            </div>

            <div className="sidebar-bottom">

                <div className="sidebar-theme-row">
                    <span>
                        {theme === "dark" ? "🌙 Dark Mode" : "⚡ Light Mode"}
                    </span>

                    <button
                        type="button"
                        className={`sidebar-theme-switch ${
                            theme === "light" ? "light" : ""
                        }`}
                        onClick={toggleTheme}
                        role="switch"
                        aria-checked={theme === "light"}
                        aria-label="Toggle light and dark mode"
                    >
                        <span className="sidebar-theme-thumb"></span>
                    </button>
                </div>

                <button
                    className="sidebar-logout"
                    onClick={handleLogout}
                >
                    <SidebarIcon type="logout" />
                    <span>Logout</span>
                </button>

            </div>
        </aside>
    );
}

export default Sidebar;
