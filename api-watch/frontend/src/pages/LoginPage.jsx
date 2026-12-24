
import { useState, useEffect, useRef } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import "./LoginPage.css";

function LoginPage() {
    const navigate = useNavigate();
    const { login, googleLogin } = useAuth();

    const googleButtonRef = useRef(null);

    const [formData, setFormData] = useState({
        email: "",
        password: ""
    });

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [showPassword, setShowPassword] = useState(false);
    const [googleLoading, setGoogleLoading] = useState(false);

    // Initialize Google Sign-In
    useEffect(() => {
        const initializeGoogleLogin = () => {
            if (!window.google || !googleButtonRef.current) {
                return;
            }

            window.google.accounts.id.initialize({
                client_id: "589792716146-87o7pd1nc7l0eqgdkfq3fmr3odvo3fg1.apps.googleusercontent.com",

                callback: async (response) => {
                    setError("");
                    setGoogleLoading(true);

                    try {
                        await googleLogin(response.credential);
                        navigate("/dashboard");
                    } catch (err) {
                        setError(
                            err.response?.data?.message ||
                            "Google login failed. Please try again."
                        );
                    } finally {
                        setGoogleLoading(false);
                    }
                }
            });

            window.google.accounts.id.renderButton(
                googleButtonRef.current,
                {
                    theme: "outline",
                    size: "large",
                    text: "continue_with",
                    shape: "rectangular",
                    width: 320
                }
            );
        };

        const timer = setInterval(() => {
            if (window.google && googleButtonRef.current) {
                clearInterval(timer);
                initializeGoogleLogin();
            }
        }, 200);

        return () => clearInterval(timer);
    }, [googleLogin, navigate]);

    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        setError("");
        setLoading(true);

        try {
            await login(formData);
            navigate("/dashboard");
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data ||
                "Invalid email or password"
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">
            <div className="login-card">

                {/* LEFT HERO SECTION */}
                <section className="login-hero">

                    <div className="login-brand">
                        <img src="/api-lens-icon.png" alt="API Lens logo" />
                        <span>API Lens</span>
                    </div>

                    <p className="login-tagline">
                        Monitor · Analyze · Stay Ahead
                    </p>

                    <div className="login-hero-content">
                        <h1>Welcome Back!</h1>

                        <p>
                            Sign in to your account and keep your APIs secure.
                        </p>

                        <img
                            src="/hero.png"
                            alt="API monitoring illustration"
                            className="login-hero-image"
                        />
                    </div>

                    <div className="login-wave login-wave-one"></div>
                    <div className="login-wave login-wave-two"></div>

                </section>

                {/* RIGHT LOGIN SECTION */}
                <section className="login-form-section">

                    <div className="login-form-container">

                        <h2>Login</h2>

                        <p className="login-subtitle">
                            Access your API Lens dashboard
                        </p>

                        <form onSubmit={handleSubmit}>

                            {/* EMAIL */}
                            <div className="login-field">

                                <label htmlFor="email">
                                    Email Address
                                </label>

                                <div className="login-input-wrapper">

                                    <span className="login-input-icon">
                                        <svg viewBox="0 0 24 24">
                                            <rect x="3" y="5" width="18" height="14" rx="2" />
                                            <path d="m3 7 9 6 9-6" />
                                        </svg>
                                    </span>

                                    <input
                                        id="email"
                                        type="email"
                                        name="email"
                                        value={formData.email}
                                        onChange={handleChange}
                                        placeholder="Enter your email"
                                        required
                                    />

                                </div>
                            </div>

                            {/* PASSWORD */}
                            <div className="login-field">

                                <label htmlFor="password">
                                    Password
                                </label>

                                <div className="login-input-wrapper">

                                    <span className="login-input-icon">
                                        <svg viewBox="0 0 24 24">
                                            <rect x="4" y="10" width="16" height="11" rx="2" />
                                            <path d="M8 10V7a4 4 0 0 1 8 0v3" />
                                        </svg>
                                    </span>

                                    <input
                                        id="password"
                                        type={showPassword ? "text" : "password"}
                                        name="password"
                                        value={formData.password}
                                        onChange={handleChange}
                                        placeholder="Enter your password"
                                        required
                                    />

                                    <button
                                        type="button"
                                        className="password-toggle"
                                        onClick={() => setShowPassword(!showPassword)}
                                        aria-label={
                                            showPassword ? "Hide password" : "Show password"
                                        }
                                    >
                                        {showPassword ? (
                                            <svg viewBox="0 0 24 24">
                                                <path d="M3 3l18 18" />
                                                <path d="M10.6 10.6a2 2 0 0 0 2.8 2.8" />
                                                <path d="M9.9 5.2A11 11 0 0 1 12 5c5 0 9 5 9 7a10 10 0 0 1-3 3.8" />
                                                <path d="M6.2 6.2C3.7 7.7 2 10.1 2 12c0 2 4 7 10 7 1.2 0 2.3-.2 3.3-.6" />
                                            </svg>
                                        ) : (
                                            <svg viewBox="0 0 24 24">
                                                <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7-10-7-10-7Z" />
                                                <circle cx="12" cy="12" r="3" />
                                            </svg>
                                        )}
                                    </button>

                                </div>
                            </div>

                            {/* ERROR MESSAGE */}
                            {error && (
                                <div className="login-error" role="alert">
                                    <span>!</span>
                                    {typeof error === "string"
                                        ? error
                                        : "Login failed. Please check your credentials."}
                                </div>
                            )}

                            {/* SIGN IN BUTTON */}
                            <button
                                type="submit"
                                className="login-submit-button"
                                disabled={loading || googleLoading}
                            >
                                {loading ? (
                                    <>
                                        <span className="login-spinner"></span>
                                        Signing in...
                                    </>
                                ) : (
                                    <>
                                        Sign In <span>→</span>
                                    </>
                                )}
                            </button>

                        </form>

                        {/* DIVIDER */}
                        <div className="login-divider">
                            <span></span>
                            <p>or</p>
                            <span></span>
                        </div>

                        {/* GOOGLE LOGIN */}
                        <div
                            ref={googleButtonRef}
                            className="google-login-button"
                        />

                        {googleLoading && (
                            <p className="login-subtitle">
                                Signing in with Google...
                            </p>
                        )}

                        {/* REGISTER LINK */}
                        <p className="login-register-text">
                            Don't have an account?{" "}
                            <Link to="/register">Register</Link>
                        </p>

                    </div>
                </section>

            </div>
        </div>
    );
}

export default LoginPage;
