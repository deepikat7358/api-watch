
import { useState, useEffect, useRef } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { registerUser } from "../api/authApi";
import "./Register.css";

function RegisterPage() {
    const navigate = useNavigate();
    const { googleLogin } = useAuth();

    const googleButtonRef = useRef(null);

    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: ""
    });

    const [confirmPassword, setConfirmPassword] = useState("");
    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [googleLoading, setGoogleLoading] = useState(false);

    // GOOGLE SIGN-IN
    useEffect(() => {
        const initializeGoogleLogin = () => {
            if (!window.google || !googleButtonRef.current) {
                return;
            }

            googleButtonRef.current.innerHTML = "";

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
                            "Google registration failed. Please try again."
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

    // FORM INPUT HANDLING
    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
    };

    // REGISTER
    const handleSubmit = async (event) => {
        event.preventDefault();

        setMessage("");
        setError("");

        if (formData.password.length < 8) {
            setError("Password must be at least 8 characters.");
            return;
        }

        if (formData.password !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        setLoading(true);

        try {
            const response = await registerUser(formData);

            setMessage(response);

            setTimeout(() => {
                navigate("/login");
            }, 1500);

        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data ||
                "Registration failed. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="register-page">
            <div className="register-card">

                {/* LEFT BRANDING PANEL */}
                <section className="register-brand-panel">

                    <div className="brand-header">
                        <img
                            src="/api-lens-icon.png"
                            alt="API Lens logo"
                            className="brand-logo"
                        />

                        <div>
                            <h2>API Lens</h2>
                            <p>Monitor · Analyze · Stay Ahead</p>
                        </div>
                    </div>

                    <div className="brand-content">
                        <h1>Join API Lens</h1>
                        <p>
                            Create your account and
                            <br />
                            start monitoring your APIs.
                        </p>
                    </div>

                    <div className="rocket-illustration">
                        <img
                            src="/rocket.svg"
                            alt="Rocket illustration"
                        />
                    </div>

                    <div className="brand-waves">
                        <svg
                            viewBox="0 0 600 180"
                            preserveAspectRatio="none"
                            aria-hidden="true"
                        >
                            <path
                                d="M0 65 C150 5 250 120 390 65 C480 25 530 15 600 0 V180 H0 Z"
                                fill="#BBD2FF"
                            />
                            <path
                                d="M0 105 C130 45 270 150 410 95 C500 60 550 60 600 45 V180 H0 Z"
                                fill="#A6C4FA"
                            />
                            <path
                                d="M0 145 C150 90 270 175 420 130 C500 105 550 105 600 95 V180 H0 Z"
                                fill="#8FB4F5"
                            />
                        </svg>
                    </div>

                </section>

                {/* RIGHT REGISTER PANEL */}
                <section className="register-form-panel">

                    <div className="register-form-content">

                        <h1>Register</h1>

                        <p className="register-subtitle">
                            Create your account
                        </p>

                        <form onSubmit={handleSubmit}>

                            {/* FULL NAME */}
                            <div className="register-input-group">
                                <svg viewBox="0 0 24 24" aria-hidden="true">
                                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                                    <circle cx="12" cy="7" r="4" />
                                </svg>

                                <input
                                    type="text"
                                    name="name"
                                    value={formData.name}
                                    onChange={handleChange}
                                    placeholder="Full Name"
                                    aria-label="Full Name"
                                    required
                                    maxLength={100}
                                />
                            </div>

                            {/* EMAIL */}
                            <div className="register-input-group">
                                <svg viewBox="0 0 24 24" aria-hidden="true">
                                    <rect x="3" y="5" width="18" height="14" rx="2" />
                                    <path d="m3 7 9 6 9-6" />
                                </svg>

                                <input
                                    type="email"
                                    name="email"
                                    value={formData.email}
                                    onChange={handleChange}
                                    placeholder="Email Address"
                                    aria-label="Email Address"
                                    required
                                    maxLength={255}
                                />
                            </div>

                            {/* PASSWORD */}
                            <div className="register-input-group">
                                <svg viewBox="0 0 24 24" aria-hidden="true">
                                    <rect x="4" y="10" width="16" height="11" rx="2" />
                                    <path d="M8 10V7a4 4 0 1 1 8 0v3" />
                                </svg>

                                <input
                                    type={showPassword ? "text" : "password"}
                                    name="password"
                                    value={formData.password}
                                    onChange={handleChange}
                                    placeholder="Password"
                                    aria-label="Password"
                                    required
                                    minLength={8}
                                />

                                <button
                                    type="button"
                                    className="password-toggle"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label={showPassword ? "Hide password" : "Show password"}
                                >
                                    {showPassword ? "Hide" : "Show"}
                                </button>
                            </div>

                            {/* CONFIRM PASSWORD */}
                            <div className="register-input-group">
                                <svg viewBox="0 0 24 24" aria-hidden="true">
                                    <rect x="4" y="10" width="16" height="11" rx="2" />
                                    <path d="M8 10V7a4 4 0 1 1 8 0v3" />
                                </svg>

                                <input
                                    type={showConfirmPassword ? "text" : "password"}
                                    value={confirmPassword}
                                    onChange={(event) => setConfirmPassword(event.target.value)}
                                    placeholder="Confirm Password"
                                    aria-label="Confirm Password"
                                    required
                                />

                                <button
                                    type="button"
                                    className="password-toggle"
                                    onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                                    aria-label={showConfirmPassword ? "Hide confirm password" : "Show confirm password"}
                                >
                                    {showConfirmPassword ? "Hide" : "Show"}
                                </button>
                            </div>

                            {error && (
                                <p className="register-error" role="alert">
                                    {typeof error === "string"
                                        ? error
                                        : "Registration failed. Please try again."}
                                </p>
                            )}

                            {message && (
                                <p className="register-success" role="status">
                                    {message}
                                </p>
                            )}

                            <button
                                type="submit"
                                className="register-submit-button"
                                disabled={loading || googleLoading}
                            >
                                {loading
                                    ? "Creating Account..."
                                    : "Create Account →"}
                            </button>

                        </form>

                        {/* DIVIDER */}
                        <div className="register-divider">
                            <span></span>
                            <p>or</p>
                            <span></span>
                        </div>

                        {/* GOOGLE SIGN-IN */}
                        <div
                            ref={googleButtonRef}
                            className="google-register-button"
                        />

                        {googleLoading && (
                            <p className="register-subtitle">
                                Signing in with Google...
                            </p>
                        )}

                        {/* LOGIN LINK */}
                        <p className="register-login-link">
                            Already have an account?
                            <Link to="/login">Login</Link>
                        </p>

                    </div>
                </section>

            </div>
        </div>
    );
}

export default RegisterPage;
