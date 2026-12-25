
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function Groups() {
    const navigate = useNavigate();

    const [groups, setGroups] = useState([]);
    const [loading, setLoading] = useState(true);
    const [groupName, setGroupName] = useState("");
    const [editingId, setEditingId] = useState(null);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [saving, setSaving] = useState(false);

    const loadGroups = async () => {
        try {
            const response = await api.get("/groups");
            setGroups(response.data);
        } catch (err) {
            setError("Unable to load groups. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const verifyAdmin = async () => {
            try {
                const savedUser = JSON.parse(localStorage.getItem("user"));

                if (!savedUser || savedUser.role !== "ROLE_ADMIN") {
                    navigate("/");
                    return;
                }

                await api.get("/auth/test");
                loadGroups();
            } catch (err) {
                localStorage.removeItem("user");
                navigate("/");
            }
        };

        verifyAdmin();
    }, [navigate]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");

        const name = groupName.trim();

        if (!name) {
            setError("Group name is required.");
            return;
        }

        setSaving(true);

        try {
            if (editingId) {
                await api.put(`/groups/${editingId}`, {
                    groupName: name
                });
                setMessage("Group updated successfully!");
            } else {
                await api.post("/groups", {
                    groupName: name
                });
                setMessage("Group created successfully!");
            }

            setGroupName("");
            setEditingId(null);
            await loadGroups();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to save group. Please try again."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleEdit = (group) => {
        setEditingId(group.groupId);
        setGroupName(group.groupName);
        setError("");
        setMessage("");
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    const handleDeactivate = async (id) => {
        if (!window.confirm("Are you sure you want to deactivate this group?")) {
            return;
        }

        setError("");
        setMessage("");

        try {
            await api.delete(`/groups/${id}`);
            setMessage("Group deactivated successfully!");
            await loadGroups();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to deactivate group."
            );
        }
    };

    const handleActivate = async (id) => {
        setError("");
        setMessage("");

        try {
            await api.patch(`/groups/${id}/activate`);
            setMessage("Group activated successfully!");
            await loadGroups();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to activate group."
            );
        }
    };

    const cancelEdit = () => {
        setEditingId(null);
        setGroupName("");
        setError("");
    };

    return (
        <div className="dashboard-container">
            <header className="dashboard-header">
                <div>
                    <h1>Group Management</h1>
                    <p>Code-B Inventory Management System</p>
                </div>

                <button
                    className="logout-button"
                    onClick={() => navigate("/dashboard")}
                >
                    Back to Dashboard
                </button>
            </header>

            <main className="dashboard-content">
                <section className="admin-card">
                    <h2>{editingId ? "Update Group" : "Add New Group"}</h2>
                    <p>Create and manage inventory groups.</p>

                    {error && <div className="error-message">{error}</div>}
                    {message && <div className="success-message">{message}</div>}

                    <form onSubmit={handleSubmit} className="user-form">
                        <label>Group Name</label>
                        <input
                            type="text"
                            value={groupName}
                            onChange={(e) => setGroupName(e.target.value)}
                            placeholder="Enter group name"
                            maxLength="255"
                            required
                        />

                        <button type="submit" disabled={saving}>
                            {saving
                                ? "Saving..."
                                : editingId
                                    ? "Update Group"
                                    : "Add Group"}
                        </button>

                        {editingId && (
                            <button
                                type="button"
                                className="cancel-button"
                                onClick={cancelEdit}
                            >
                                Cancel
                            </button>
                        )}
                    </form>
                </section>

                <section className="welcome-card">
                    <h2>All Groups</h2>
                    <p>View, update, activate and deactivate groups.</p>

                    {loading ? (
                        <p>Loading groups...</p>
                    ) : groups.length === 0 ? (
                        <p>No groups have been created yet.</p>
                    ) : (
                        <div className="groups-table-wrapper">
                            <table className="groups-table">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Group Name</th>
                                        <th>Status</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {groups.map((group) => (
                                        <tr key={group.groupId}>
                                            <td>{group.groupId}</td>
                                            <td>{group.groupName}</td>
                                            <td>
                                                <span className={
                                                    group.isActive
                                                        ? "status-active"
                                                        : "status-inactive"
                                                }>
                                                    {group.isActive
                                                        ? "Active"
                                                        : "Inactive"}
                                                </span>
                                            </td>
                                            <td className="group-actions">
                                                <button
                                                    onClick={() => handleEdit(group)}
                                                >
                                                    Edit
                                                </button>

                                                {group.isActive ? (
                                                    <button
                                                        className="deactivate-button"
                                                        onClick={() =>
                                                            handleDeactivate(group.groupId)
                                                        }
                                                    >
                                                        Deactivate
                                                    </button>
                                                ) : (
                                                    <button
                                                        className="activate-button"
                                                        onClick={() =>
                                                            handleActivate(group.groupId)
                                                        }
                                                    >
                                                        Activate
                                                    </button>
                                                )}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </section>
            </main>
        </div>
    );
}

export default Groups;
