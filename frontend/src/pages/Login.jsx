
import { useState } from "react";
import { Link } from "react-router-dom";
import {
  Mail,
  Lock,
  Eye,
  EyeOff,
  UserRound,
  ArrowRight,
  ShieldCheck
} from "lucide-react";
import { loginUser } from "../services/userService";
import { errorMessage } from "../services/workspaceService";
import "../styles/Login.css";

function Login({ onLogin }) {
  const [formData, setFormData] = useState({
    email: "",
    password: "",
    role: ""
  });

  const [errors, setErrors] = useState({});
  const [touched, setTouched] = useState({});
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [apiError, setApiError] = useState("");

  // Validate individual form fields
  const validateField = (name, value) => {
    switch (name) {
      case "email":
        if (!value.trim()) {
          return "Email address is required";
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
          return "Please enter a valid email address";
        }
        return "";

      case "password":
        if (!value) {
          return "Password is required";
        }
        if (value.length < 8) {
          return "Password must contain at least 8 characters";
        }
        return "";

      case "role":
        if (!value) {
          return "Please select your role";
        }
        return "";

      default:
        return "";
    }
  };

  // Check whether the complete form is valid
  const isFormValid = Object.keys(formData).every(
    (field) => !validateField(field, formData[field])
  );

  // Handle input changes
  const handleChange = (event) => {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value
    }));

    if (touched[name]) {
      setErrors((previous) => ({
        ...previous,
        [name]: validateField(name, value)
      }));
    }

    setApiError("");
  };

  // Handle field blur
  const handleBlur = (event) => {
    const { name, value } = event.target;

    setTouched((previous) => ({
      ...previous,
      [name]: true
    }));

    setErrors((previous) => ({
      ...previous,
      [name]: validateField(name, value)
    }));
  };

  // Handle login submission
  const handleSubmit = async (event) => {
    event.preventDefault();
    if (loading) return;

    const newErrors = {};

    Object.keys(formData).forEach((field) => {
      newErrors[field] = validateField(
        field,
        formData[field]
      );
    });

    setErrors(newErrors);
    setTouched({
      email: true,
      password: true,
      role: true
    });

    if (Object.values(newErrors).some((error) => error)) {
      return;
    }

    setLoading(true);
    setApiError("");
    try {
      const user = await loginUser({ ...formData, email: formData.email.trim() });
      onLogin(user);
    } catch (error) {
      setApiError(errorMessage(error));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">

      {/* Left branding section */}
      <div className="login-branding">

        <div className="brand-logo">
          <div className="brand-symbol">I</div>
          <span>ISSUE<span className="brand-highlight">TRACK</span></span>
        </div>

        <div className="branding-content">
          <p className="branding-label">
            PROJECT MANAGEMENT PLATFORM
          </p>

          <h1>
            Bring clarity
            <br />
            to every <span>issue.</span>
          </h1>

          <p className="branding-description">
            Track progress, manage projects and collaborate
            with your team through one unified workspace.
          </p>
        </div>

        <div className="branding-footer">
          <ShieldCheck size={17} />
          <span>Secure workspace for your team</span>
        </div>

        <div className="branding-decoration decoration-one"></div>
        <div className="branding-decoration decoration-two"></div>

      </div>

      {/* Right login section */}
      <div className="login-content">

        <div className="login-form-container">

          <div className="mobile-brand">
            <div className="brand-symbol">I</div>
            <span>ISSUE<span className="brand-highlight">TRACK</span></span>
          </div>

          <div className="login-heading">
            <span className="welcome-label">WELCOME BACK</span>
            <h2>Sign in to your account</h2>
            <p>
              Enter your credentials to access your workspace.
            </p>
          </div>

          <form onSubmit={handleSubmit} noValidate>

            {/* Email field */}
            <div className="form-group">

              <label htmlFor="email">Email address</label>

              <div className={`input-wrapper ${
                touched.email && errors.email ? "input-error" : ""
              }`}>

                <Mail size={19} className="input-icon" />

                <input
                  type="email"
                  id="email"
                  name="email"
                  placeholder="name@company.com"
                  value={formData.email}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  autoComplete="email"
                />

              </div>

              {touched.email && errors.email && (
                <span className="error-message">
                  {errors.email}
                </span>
              )}

            </div>

            {/* Password field */}
            <div className="form-group">

              <div className="label-row">
                <label htmlFor="password">Password</label>
              </div>

              <div className={`input-wrapper ${
                touched.password && errors.password ? "input-error" : ""
              }`}>

                <Lock size={19} className="input-icon" />

                <input
                  type={showPassword ? "text" : "password"}
                  id="password"
                  name="password"
                  placeholder="Enter your password"
                  value={formData.password}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  autoComplete="current-password"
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
                    <EyeOff size={19} />
                  ) : (
                    <Eye size={19} />
                  )}
                </button>

              </div>

              {touched.password && errors.password && (
                <span className="error-message">
                  {errors.password}
                </span>
              )}

            </div>

            {/* Role field */}
            <div className="form-group">

              <label htmlFor="role">Login as</label>

              <div className={`input-wrapper role-wrapper ${
                touched.role && errors.role ? "input-error" : ""
              }`}>

                <UserRound size={19} className="input-icon" />

                <select
                  id="role"
                  name="role"
                  value={formData.role}
                  onChange={handleChange}
                  onBlur={handleBlur}
                >
                  <option value="" disabled>
                    Select your role
                  </option>

                  <option value="PROJECT_OWNER">
                    Project Owner
                  </option>

                  <option value="ASSIGNEE">
                    Assignee
                  </option>

                </select>

              </div>

              {touched.role && errors.role && (
                <span className="error-message">
                  {errors.role}
                </span>
              )}

            </div>

            {/* Login button */}
            <button
              type="submit"
              className="login-button"
              disabled={!isFormValid || loading}
            >
              <span>{loading ? "Signing in…" : "Sign In"}</span>
              <ArrowRight size={19} />
            </button>

            {apiError && <p className="error-message" role="alert">{apiError}</p>}

          </form>

          <div className="signup-prompt">
            Don't have an account?
            <Link to="/signup">Create an account</Link>
          </div>

          <div className="login-terms">
            IssueTrack · Project & Issue Management
          </div>

        </div>

      </div>

    </div>
  );
}

export default Login;

