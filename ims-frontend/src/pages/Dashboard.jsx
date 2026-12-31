
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function Dashboard() {
    const navigate = useNavigate();

    const [user, setUser] = useState(null);
    const [checking, setChecking] = useState(true);

    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        passwordHash: "",
        role: "SALES_PERSON"
    });

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [creating, setCreating] = useState(false);

    useEffect(() => {
        const verifySession = async () => {
            try {
                const savedUser = JSON.parse(localStorage.getItem("user"));

                if (!savedUser) {
                    navigate("/");
                    return;
                }

                await api.get("/auth/test");
                setUser(savedUser);
            } catch (err) {
                localStorage.removeItem("user");
                navigate("/");
            } finally {
                setChecking(false);
            }
        };

        verifySession();
    }, [navigate]);

    const handleLogout = async () => {
        try {
            await api.post("/auth/logout");
        } catch (err) {
            console.error("Logout error:", err);
        } finally {
            localStorage.removeItem("user");
            navigate("/");
        }
    };

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleCreateUser = async (e) => {
        e.preventDefault();
        setMessage("");
        setError("");
        setCreating(true);

        try {
            const response = await api.post("/auth/admin/create-user", formData);

            setMessage(response.data.message || "User created successfully!");

            setFormData({
                fullName: "",
                email: "",
                passwordHash: "",
                role: "SALES_PERSON"
            });
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to create user. Please check the details and try again."
            );
        } finally {
            setCreating(false);
        }
    };

    if (checking) {
        return <div className="loading-screen">Loading dashboard...</div>;
    }

    if (!user) {
        return null;
    }

    const isAdmin = user.role === "ROLE_ADMIN";

    return (
        <div className="dashboard-container">

            <header className="dashboard-header">
                <div>
                    <h1>Code-B IMS</h1>
                    <p>Inventory Management System</p>
                </div>

                <button className="logout-button" onClick={handleLogout}>
                    Logout
                </button>
            </header>

            <main className="dashboard-content">

                <section className="welcome-card">
                    <h2>Welcome, {user.fullName}!</h2>
                    <p>
                        You are successfully logged in to the
                        Code-B Inventory Management System.
                    </p>

                    <div className="user-details">
                        <p><strong>Name:</strong> {user.fullName}</p>
                        <p><strong>Email:</strong> {user.username}</p>
                        <p>
                            <strong>Role:</strong>{" "}
                            {isAdmin ? "Administrator" : "Sales Person"}
                        </p>
                    </div>
                </section>

                {isAdmin ? (
                    <section className="admin-card">
                        <h2>Admin Panel</h2>
                        <button
                            type="button"
                            onClick={() => navigate("/groups")}
                            className="groups-navigation-button"
                        >
                            Manage Groups
                        </button>
                        <button
                            type="button"
                            onClick={() => navigate("/chains")}
                            className="groups-navigation-button"
                        >
                            Manage Chains / Companies
                        </button>

                        <p>Create new users and assign their roles.</p>

                        {message && (
                            <div className="success-message">{message}</div>
                        )}

                        {error && (
                            <div className="error-message">{error}</div>
                        )}

                        <form onSubmit={handleCreateUser} className="user-form">

                            <label>Full Name</label>
                            <input
                                type="text"
                                name="fullName"
                                value={formData.fullName}
                                onChange={handleChange}
                                placeholder="Enter full name"
                                required
                            />

                            <label>Email Address</label>
                            <input
                                type="email"
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                placeholder="Enter email address"
                                required
                            />

                            <label>Password</label>
                            <input
                                type="password"
                                name="passwordHash"
                                value={formData.passwordHash}
                                onChange={handleChange}
                                placeholder="Create password"
                                minLength="8"
                                required
                            />

                            <label>User Role</label>
                            <select
                                name="role"
                                value={formData.role}
                                onChange={handleChange}
                            >
                                <option value="SALES_PERSON">Sales Person</option>
                                <option value="ADMIN">Admin</option>
                            </select>

                            <button type="submit" disabled={creating}>
                                {creating ? "Creating User..." : "Create User"}
                            </button>

                        </form>
                    </section>
                ) : (
                    <section className="sales-card">
                        <h2>Sales Person Dashboard</h2>
                        <p>
                            Welcome to your dashboard. You are logged in
                            successfully as a Sales Person.
                        </p>
                    </section>
                )}

            </main>
        </div>
    );
}

export default Dashboard;