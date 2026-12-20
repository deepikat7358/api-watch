
import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function Sidebar() {

    const { logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login", { replace: true });
    };

    const navigationItems = [
        {
            name: "Dashboard",
            path: "/dashboard",
            icon: "◫"
        },
        {
            name: "Projects",
            path: "/projects",
            icon: "▣"
        },
        {
            name: "Alerts",
            path: "/alerts",
            icon: "♢"
        }
    ];

    return (
        <aside className="sidebar">

            <div className="sidebar-brand">
                <div className="brand-icon">A</div>
                <h2>API Watch</h2>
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
                                {item.icon}
                            </span>

                            <span>{item.name}</span>
                        </NavLink>
                    ))}

                </nav>
            </div>

            <div className="sidebar-bottom">

                <button
                    className="sidebar-logout"
                    onClick={handleLogout}
                >
                    <span>↪</span>
                    Logout
                </button>

            </div>

        </aside>
    );
}

export default Sidebar;
