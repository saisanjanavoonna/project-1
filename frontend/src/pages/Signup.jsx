
import React, { useState } from "react";
import { Link } from "react-router-dom";
import {
  UserRound,
  Mail,
  Lock,
  Eye,
  EyeOff,
  Image,
  ArrowRight,
  ShieldCheck
} from "lucide-react";

import { registerUser } from "../services/userService";
import "../styles/Signup.css";

function Signup() {

  const [formData, setFormData] = useState({
    name: "",
    email: "",
    password: "",
    profileImage: "",
    role: ""
  });

  const [errors, setErrors] = useState({});
  const [touched, setTouched] = useState({});
  const [showPassword, setShowPassword] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [loading, setLoading] = useState(false);
  const [apiError, setApiError] = useState("");

  // Validate individual fields
  const validateField = (name, value) => {

    switch (name) {

      case "name":
        if (!value.trim()) {
          return "Name is required";
        }
        return "";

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

      case "profileImage":
        if (!value.trim()) {
          return "Profile image URL is required";
        }

        try {
          const imageUrl = new URL(value);

          if (
            imageUrl.protocol !== "http:" &&
            imageUrl.protocol !== "https:"
          ) {
            return "Please enter a valid image URL";
          }

        } catch {
          return "Please enter a valid image URL";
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

  // Check whether all fields are valid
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

    setSubmitted(false);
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

  // Handle form submission and backend integration
  const handleSubmit = async (event) => {

    event.preventDefault();

    const newErrors = {};

    Object.keys(formData).forEach((field) => {
      newErrors[field] = validateField(
        field,
        formData[field]
      );
    });

    setErrors(newErrors);

    setTouched({
      name: true,
      email: true,
      password: true,
      profileImage: true,
      role: true
    });

    if (Object.values(newErrors).some((error) => error)) {
      return;
    }

    setLoading(true);
    setApiError("");
    setSubmitted(false);

    try {

      // Map frontend data to backend SignUpRequest
      const userData = {
        name: formData.name.trim(),
        email: formData.email.trim(),
        password: formData.password,
        profile: formData.profileImage,
        role: formData.role
      };

      // Call User Service through API Gateway
      const response = await registerUser(userData);

      console.log("User registered successfully:", response);

      setSubmitted(true);

    } catch (error) {

      console.error("Signup error:", error);

      const responseData = error.response?.data;

      const message =
        typeof responseData === "string"
          ? responseData
          : responseData?.message ||
            responseData?.error ||
            (error.response?.status === 409
              ? "This email is already registered."
              : error.response?.status === 400
                ? "Invalid registration details. Please check your inputs."
                : "Unable to create your account. Please try again.");

      setApiError(message);

    } finally {
      setLoading(false);
    }
  };

  return (

    <div className="signup-page">

      {/* Left branding section */}
      <div className="signup-branding">

        <div className="signup-brand-logo">
          <div className="signup-brand-symbol">I</div>

          <span>
            ISSUE<span className="signup-brand-highlight">TRACK</span>
          </span>
        </div>

        <div className="signup-branding-content">

          <p className="signup-branding-label">
            YOUR WORKSPACE STARTS HERE
          </p>

          <h1>
            Work smarter.
            <br />
            Stay <span>in control.</span>
          </h1>

          <p className="signup-branding-description">
            Bring your projects, people and issues together.
            Create your account and get started with a
            more organized workflow.
          </p>

        </div>

        <div className="signup-branding-footer">
          <ShieldCheck size={17} />
          <span>A better way to manage your work</span>
        </div>

        <div className="signup-decoration signup-decoration-one"></div>
        <div className="signup-decoration signup-decoration-two"></div>

      </div>

      {/* Right signup form */}
      <div className="signup-content">

        <div className="signup-form-container">

          <div className="signup-mobile-brand">
            <div className="signup-brand-symbol">I</div>

            <span>
              ISSUE<span className="signup-brand-highlight">TRACK</span>
            </span>
          </div>

          <div className="signup-heading">

            <span className="signup-welcome-label">
              GET STARTED
            </span>

            <h2>Create your account</h2>

            <p>
              Enter your details to create your workspace account.
            </p>

          </div>

          <form onSubmit={handleSubmit} noValidate>

            {/* Name */}
            <div className="signup-form-group">

              <label htmlFor="name">Full name</label>

              <div className={`signup-input-wrapper ${
                touched.name && errors.name ? "signup-input-error" : ""
              }`}>

                <UserRound size={19} className="signup-input-icon" />

                <input
                  type="text"
                  id="name"
                  name="name"
                  placeholder="Enter your full name"
                  value={formData.name}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  autoComplete="name"
                />

              </div>

              {touched.name && errors.name && (
                <span className="signup-error-message">
                  {errors.name}
                </span>
              )}

            </div>

            {/* Email */}
            <div className="signup-form-group">

              <label htmlFor="signup-email">Email address</label>

              <div className={`signup-input-wrapper ${
                touched.email && errors.email ? "signup-input-error" : ""
              }`}>

                <Mail size={19} className="signup-input-icon" />

                <input
                  type="email"
                  id="signup-email"
                  name="email"
                  placeholder="name@company.com"
                  value={formData.email}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  autoComplete="email"
                />

              </div>

              {touched.email && errors.email && (
                <span className="signup-error-message">
                  {errors.email}
                </span>
              )}

            </div>

            {/* Password */}
            <div className="signup-form-group">

              <label htmlFor="signup-password">Password</label>

              <div className={`signup-input-wrapper ${
                touched.password && errors.password
                  ? "signup-input-error" : ""
              }`}>

                <Lock size={19} className="signup-input-icon" />

                <input
                  type={showPassword ? "text" : "password"}
                  id="signup-password"
                  name="password"
                  placeholder="Create a password"
                  value={formData.password}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  autoComplete="new-password"
                />

                <button
                  type="button"
                  className="signup-password-toggle"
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
                <span className="signup-error-message">
                  {errors.password}
                </span>
              )}

            </div>

            {/* Profile Image URL */}
            <div className="signup-form-group">

              <label htmlFor="profileImage">Profile image URL</label>

              <div className={`signup-input-wrapper ${
                touched.profileImage && errors.profileImage
                  ? "signup-input-error" : ""
              }`}>

                <Image size={19} className="signup-input-icon" />

                <input
                  type="url"
                  id="profileImage"
                  name="profileImage"
                  placeholder="https://example.com/profile.jpg"
                  value={formData.profileImage}
                  onChange={handleChange}
                  onBlur={handleBlur}
                />

              </div>

              {touched.profileImage && errors.profileImage && (
                <span className="signup-error-message">
                  {errors.profileImage}
                </span>
              )}

              {!errors.profileImage && formData.profileImage && (
                <div className="signup-image-preview">

                  <img
                    src={formData.profileImage}
                    alt="Profile preview"
                    onError={(event) => {
                      event.currentTarget.style.display = "none";
                    }}
                    onLoad={(event) => {
                      event.currentTarget.style.display = "block";
                    }}
                  />

                  <span>Profile image preview</span>

                </div>
              )}

            </div>

            {/* Role */}
            <div className="signup-form-group">

              <label htmlFor="signup-role">Register as</label>

              <div className={`signup-input-wrapper ${
                touched.role && errors.role ? "signup-input-error" : ""
              }`}>

                <UserRound size={19} className="signup-input-icon" />

                <select
                  id="signup-role"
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
                <span className="signup-error-message">
                  {errors.role}
                </span>
              )}

            </div>

            {/* Signup button */}
            <button
              type="submit"
              className="signup-button"
              disabled={!isFormValid || loading}
            >

              <span>
                {loading ? "Creating Account..." : "Create Account"}
              </span>

              {!loading && <ArrowRight size={19} />}

            </button>

            {/* Backend error */}
            {apiError && (
              <p className="signup-error-message">
                {apiError}
              </p>
            )}

            {/* Success message */}
            {submitted && (
              <p className="signup-success-message">
                Account created successfully! You can now sign in.
              </p>
            )}

          </form>

          <div className="signup-login-prompt">

            Already have an account?

            <Link to="/">
              Sign in
            </Link>

          </div>

          <div className="signup-terms">
            IssueTrack · Project & Issue Management
          </div>

        </div>

      </div>

    </div>
  );
}

export default Signup;
