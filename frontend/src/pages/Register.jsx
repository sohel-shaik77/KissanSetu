
import { useState } from "react";
import { Link } from "react-router-dom";
import {
  User,
  Mail,
  LockKeyhole,
  Phone,
  MapPin,
  Eye,
  EyeOff,
  Tractor
} from "lucide-react";

import "../styles/Register.css";

const API_BASE_URL = "http://localhost:8080/api/auth";

const INITIAL_FORM_DATA = {
  fullName: "",
  email: "",
  phone: "",
  farmName: "",
  location: "",
  password: ""
};

function Register() {
  const [role, setRole] = useState("Customer");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("");

  const [formData, setFormData] = useState(INITIAL_FORM_DATA);

  const handleChange = (event) => {
    const { name, value } = event.target;

    setFormData((previousData) => ({
      ...previousData,
      [name]: value
    }));

    setMessage("");
    setMessageType("");
  };

  const handleRoleChange = (newRole) => {
    setRole(newRole);
    setMessage("");
    setMessageType("");
  };

  const getErrorMessage = (errorText) => {
    if (!errorText) {
      return "Registration failed. Please try again.";
    }

    try {
      const errorData = JSON.parse(errorText);

      if (typeof errorData === "string") {
        return errorData;
      }

      return (
        errorData.detail ||
        errorData.message ||
        errorData.title ||
        errorData.error ||
        "Please check your entered details."
      );
    } catch {
      return errorText;
    }
  };

  const validateForm = (data) => {
    if (!data.fullName) {
      return "Full name is required.";
    }

    if (!data.email) {
      return "Email address is required.";
    }

    if (!/^\d{10}$/.test(data.phone)) {
      return "Phone number must contain exactly 10 digits.";
    }

    if (data.password.length < 8) {
      return "Password must contain at least 8 characters.";
    }

    if (!data.location) {
      return "Location is required.";
    }

    if (role === "Seller" && !data.farmName) {
      return "Farm name is required.";
    }

    return "";
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    if (loading) {
      return;
    }

    setMessage("");
    setMessageType("");

    const trimmedData = {
      ...formData,
      fullName: formData.fullName.trim(),
      email: formData.email.trim(),
      phone: formData.phone.trim(),
      farmName: formData.farmName.trim(),
      location: formData.location.trim()
    };

    const validationMessage = validateForm(trimmedData);

    if (validationMessage) {
      setMessage(validationMessage);
      setMessageType("error");
      return;
    }

    const isCustomer = role === "Customer";

    const endpoint = isCustomer
      ? `${API_BASE_URL}/register/customer`
      : `${API_BASE_URL}/register/seller`;

    const payload = isCustomer
      ? {
          fullName: trimmedData.fullName,
          email: trimmedData.email,
          phone: trimmedData.phone,
          deliveryLocation: trimmedData.location,
          password: trimmedData.password
        }
      : {
          fullName: trimmedData.fullName,
          email: trimmedData.email,
          phone: trimmedData.phone,
          farmName: trimmedData.farmName,
          farmLocation: trimmedData.location,
          password: trimmedData.password
        };

    setLoading(true);

    try {
      const response = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
      });

      const responseText = await response.text();

      if (!response.ok) {
        throw new Error(getErrorMessage(responseText));
      }

      setMessage(
        `${role} account created successfully! You can now log in.`
      );
      setMessageType("success");

      setFormData({ ...INITIAL_FORM_DATA });
      setShowPassword(false);
    } catch (error) {
      setMessage(
        error instanceof Error
          ? error.message
          : "Unable to connect to the server."
      );
      setMessageType("error");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-page">
      <div className="register-container">

        <div className="register-heading">
          <h1>Join Kissan Setu</h1>
          <p>Create your account and get started today.</p>
        </div>

        {/* ROLE SELECTION */}

        <div className="register-roles">
          <button
            type="button"
            className={role === "Customer" ? "active" : ""}
            onClick={() => handleRoleChange("Customer")}
            disabled={loading}
          >
            Customer
          </button>

          <button
            type="button"
            className={role === "Seller" ? "active" : ""}
            onClick={() => handleRoleChange("Seller")}
            disabled={loading}
          >
            <Tractor size={15} />
            Farmer / Seller
          </button>
        </div>

        <form
          className="register-form"
          onSubmit={handleSubmit}
        >

          {/* FULL NAME */}

          <label htmlFor="register-name">Full Name</label>

          <div className="register-input">
            <User size={18} />

            <input
              id="register-name"
              name="fullName"
              type="text"
              placeholder="Enter your full name"
              value={formData.fullName}
              onChange={handleChange}
              autoComplete="name"
              required
              maxLength={100}
            />
          </div>

          {/* EMAIL */}

          <label htmlFor="register-email">Email Address</label>

          <div className="register-input">
            <Mail size={18} />

            <input
              id="register-email"
              name="email"
              type="email"
              placeholder="Enter your email"
              value={formData.email}
              onChange={handleChange}
              autoComplete="email"
              required
              maxLength={254}
            />
          </div>

          {/* PHONE */}

          <label htmlFor="register-phone">Phone Number</label>

          <div className="register-input">
            <Phone size={18} />

            <input
              id="register-phone"
              name="phone"
              type="tel"
              placeholder="Enter your 10-digit phone number"
              value={formData.phone}
              onChange={handleChange}
              autoComplete="tel"
              inputMode="numeric"
              pattern="[0-9]{10}"
              maxLength={10}
              required
              title="Enter exactly 10 digits"
            />
          </div>

          {/* FARM NAME - SELLER ONLY */}

          {role === "Seller" && (
            <>
              <label htmlFor="register-farm">Farm Name</label>

              <div className="register-input">
                <Tractor size={18} />

                <input
                  id="register-farm"
                  name="farmName"
                  type="text"
                  placeholder="Enter your farm name"
                  value={formData.farmName}
                  onChange={handleChange}
                  required
                  maxLength={100}
                />
              </div>
            </>
          )}

          {/* LOCATION */}

          <label htmlFor="register-location">
            {role === "Seller"
              ? "Farm Location"
              : "Delivery Location"}
          </label>

          <div className="register-input">
            <MapPin size={18} />

            <input
              id="register-location"
              name="location"
              type="text"
              placeholder={
                role === "Seller"
                  ? "Enter your farm location"
                  : "Enter your delivery location"
              }
              value={formData.location}
              onChange={handleChange}
              required
              maxLength={200}
            />
          </div>

          {/* PASSWORD */}

          <label htmlFor="register-password">Password</label>

          <div className="register-input">
            <LockKeyhole size={18} />

            <input
              id="register-password"
              name="password"
              type={showPassword ? "text" : "password"}
              placeholder="Create a password"
              value={formData.password}
              onChange={handleChange}
              autoComplete="new-password"
              required
              minLength={8}
              maxLength={100}
            />

            <button
              type="button"
              className="register-eye"
              aria-label={
                showPassword ? "Hide password" : "Show password"
              }
              onClick={() =>
                setShowPassword((previous) => !previous)
              }
            >
              {showPassword ? (
                <EyeOff size={18} />
              ) : (
                <Eye size={18} />
              )}
            </button>
          </div>

          {/* SUCCESS / ERROR MESSAGE */}

          {message && (
            <p
              role="status"
              aria-live="polite"
              style={{
                color: messageType === "success" ? "green" : "red",
                textAlign: "center"
              }}
            >
              {message}
            </p>
          )}

          {/* SUBMIT */}

          <button
            type="submit"
            className="register-button"
            disabled={loading}
          >
            {loading
              ? "Creating Account..."
              : `Create ${role} Account`}
          </button>

        </form>

        <p className="register-login">
          Already have an account? <Link to="/">Login</Link>
        </p>

      </div>
    </div>
  );
}

export default Register;
