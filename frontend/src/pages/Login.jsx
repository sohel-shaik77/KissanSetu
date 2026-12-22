
import { Link, useNavigate } from "react-router-dom";
import { useState } from "react";
import {
  Mail,
  LockKeyhole,
  Eye,
  EyeOff,
  UserCircle,
} from "lucide-react";

import farmerPanel from "../assets/farmer-panel.png";
import "../styles/Login.css";

const ROLES = ["Customer", "Seller", "Admin"];

const API_BASE_URL = "http://localhost:8080/api/auth";

const INVALID_RESPONSE_MESSAGE = "Invalid server response.";
const LOGIN_ERROR_MESSAGE = "Login failed. Please try again.";

function Login() {
  const [role, setRole] = useState("Customer");
  const [showPassword, setShowPassword] = useState(false);
  const [remember, setRemember] = useState(false);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleLogin = async (event) => {
    event.preventDefault();

    if (loading) {
      return;
    }

    setError("");

    if (role === "Admin") {
      setError("Admin login is not connected yet.");
      return;
    }

    const trimmedEmail = email.trim();

    if (!trimmedEmail || !password) {
      setError("Please enter your email and password.");
      return;
    }

    setLoading(true);

    try {
      const userRole = role.toLowerCase();
      const endpoint = `${API_BASE_URL}/login/${userRole}`;

      const response = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          email: trimmedEmail,
          password,
        }),
      });

      const responseText = await response.text();

      let data;

      try {
        data = JSON.parse(responseText);
      } catch {
        throw new TypeError(
          responseText || INVALID_RESPONSE_MESSAGE
        );
      }

      if (!response.ok) {
        throw new Error(
          data.message || LOGIN_ERROR_MESSAGE
        );
      }

      if (!data || typeof data !== "object" || Array.isArray(data)) {
        throw new TypeError(INVALID_RESPONSE_MESSAGE);
      }

      window.localStorage.removeItem("customer");
      window.localStorage.removeItem("seller");
      window.sessionStorage.removeItem("customer");
      window.sessionStorage.removeItem("seller");

      const storage = remember
        ? window.localStorage
        : window.sessionStorage;

      storage.setItem(userRole, JSON.stringify(data));

      if (role === "Seller") {
        await navigate("/seller-dashboard");
      } else {
        await navigate("/customer-dashboard");
      }
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Unable to connect to server."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleRoleChange = (selectedRole) => {
    setRole(selectedRole);
    setError("");
    setShowPassword(false);
  };

  const handlePasswordVisibility = () => {
    setShowPassword((previous) => !previous);
  };

  return (
    <div className="login-page">
      <div className="login-container">
        <div className="farmer-panel">
          <img
            src={farmerPanel}
            alt="Farmer working in a green field"
            className="farmer-background"
          />
        </div>

        <div className="login-section">
          <div className="role-tabs">
            {ROLES.map((item) => (
              <button
                key={item}
                type="button"
                className={role === item ? "active" : ""}
                onClick={() => handleRoleChange(item)}
                disabled={loading}
                aria-pressed={role === item}
              >
                {item}
              </button>
            ))}
          </div>

          <div className="welcome-icon">
            <UserCircle size={32} />
          </div>

          <h2>Welcome Back!</h2>

          <p className="login-description">
            Login to continue to Kissan Setu
          </p>

          <form onSubmit={handleLogin}>
            <div className="login-input">
              <Mail size={17} aria-hidden="true" />

              <input
                type="email"
                placeholder="Email Address"
                aria-label="Email Address"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                autoComplete="username"
                maxLength={254}
                required
                disabled={loading}
              />
            </div>

            <div className="login-input password-field">
              <LockKeyhole size={17} aria-hidden="true" />

              <div className="password-input-wrapper">
                <input
                  type={showPassword ? "text" : "password"}
                  placeholder="Password"
                  aria-label="Password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  autoComplete="current-password"
                  maxLength={100}
                  required
                  disabled={loading}
                />
              </div>

              <span className="password-toggle">
                <button
                  type="button"
                  className="eye-button"
                  aria-label={
                    showPassword ? "Hide password" : "Show password"
                  }
                  onClick={handlePasswordVisibility}
                  disabled={loading}
                >
                  {showPassword ? (
                    <EyeOff size={17} />
                  ) : (
                    <Eye size={17} />
                  )}
                </button>
              </span>
            </div>

            <div className="login-options">
              <label className="remember-option">
                <input
                  type="checkbox"
                  checked={remember}
                  onChange={(event) =>
                    setRemember(event.target.checked)
                  }
                  disabled={loading}
                />

                <span>Remember Me</span>
              </label>

              <span>Forgot Password?</span>
            </div>

            {error && (
              <p
                className="login-error"
                role="alert"
                aria-live="polite"
              >
                {error}
              </p>
            )}

            <button
              type="submit"
              className="login-button"
              disabled={loading}
            >
              {loading ? "Logging in..." : "Login"}
            </button>
          </form>

          <p className="register-text">
            Don't have an account?{" "}
            <Link to="/register">Register</Link>
          </p>
        </div>
      </div>
    </div>
  );
}

export default Login;
