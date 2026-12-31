
import React, { useEffect, useState, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

const emptyForm = {
    companyName: "",
    gstnNumber: "",
    groupId: ""
};

function Chains() {
    const navigate = useNavigate();

    const [chains, setChains] = useState([]);
    const [groups, setGroups] = useState([]);
    const [form, setForm] = useState(emptyForm);
    const [editingId, setEditingId] = useState(null);
    const [filterGroup, setFilterGroup] = useState("");
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const loadChains = useCallback(async () => {
        try {
            const params = filterGroup
                ? { groupId: Number(filterGroup) }
                : {};

            const response = await api.get("/chains", { params });
            setChains(response.data);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to load companies."
            );
        } finally {
            setLoading(false);
        }
    }, [filterGroup]);

    const loadGroups = async () => {
        try {
            const response = await api.get("/groups/active");
            setGroups(response.data);
        } catch (err) {
            setError("Unable to load active groups.");
        }
    };

    useEffect(() => {
        const verifyAdmin = async () => {
            try {
                const savedUser = JSON.parse(
                    localStorage.getItem("user")
                );

                if (!savedUser || savedUser.role !== "ROLE_ADMIN") {
                    navigate("/");
                    return;
                }

                await api.get("/auth/test");
                await Promise.all([loadGroups(), loadChains()]);
            } catch (err) {
                localStorage.removeItem("user");
                navigate("/");
            }
        };

        verifyAdmin();
    }, [navigate, loadChains]);

    const handleChange = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

    const resetForm = () => {
        setForm(emptyForm);
        setEditingId(null);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");

        const companyName = form.companyName.trim();
        const gstnNumber = form.gstnNumber.trim().toUpperCase();

        if (!companyName || !gstnNumber || !form.groupId) {
            setError("Please complete all fields.");
            return;
        }

        setSaving(true);

        try {
            const payload = {
                companyName,
                gstnNumber,
                groupId: Number(form.groupId)
            };

            if (editingId) {
                await api.put(`/chains/${editingId}`, payload);
            } else {
                await api.post("/chains", payload);
            }

            resetForm();

            // Return to the Chain dashboard and display the saved record.
            setFilterGroup("");
            setMessage(
                editingId
                    ? "Company updated successfully!"
                    : "Company added successfully!"
            );

            const response = await api.get("/chains");
            setChains(response.data);
            window.scrollTo({ top: 0, behavior: "smooth" });

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to save company. Please check the details."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleEdit = (chain) => {
        setEditingId(chain.chainId);
        setForm({
            companyName: chain.companyName,
            gstnNumber: chain.gstnNumber,
            groupId: String(chain.group.groupId)
        });

        setError("");
        setMessage("");
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    const handleDelete = async (chain) => {
        const confirmed = window.confirm(
            `Are you sure you want to deactivate ${chain.companyName}?`
        );

        if (!confirmed) return;

        setError("");
        setMessage("");

        try {
            await api.delete(`/chains/${chain.chainId}`);
            setMessage("Company deactivated successfully.");

            if (editingId === chain.chainId) {
                resetForm();
            }

            await loadChains();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to deactivate company."
            );
        }
    };

    const handleCancel = () => {
        resetForm();
        setError("");
        setMessage("");
    };

    return (
        <div className="dashboard-container">
            <header className="dashboard-header">
                <div>
                    <h1>Chain / Company Management</h1>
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
                    <h2>{editingId ? "Update Company" : "Add New Company"}</h2>
                    <p>Register a company and link it to a customer group.</p>

                    {error && <div className="error-message">{error}</div>}
                    {message && <div className="success-message">{message}</div>}

                    <form onSubmit={handleSubmit} className="user-form">

                        <label>Company Name</label>
                        <input
                            type="text"
                            name="companyName"
                            value={form.companyName}
                            onChange={handleChange}
                            placeholder="Enter company name"
                            maxLength="255"
                            required
                        />

                        <label>GSTN Number</label>
                        <input
                            type="text"
                            name="gstnNumber"
                            value={form.gstnNumber}
                            onChange={handleChange}
                            placeholder="Enter 15-character GSTIN"
                            maxLength="15"
                            minLength="15"
                            style={{ textTransform: "uppercase" }}
                            required
                        />

                        <label>Group Name</label>
                        <select
                            name="groupId"
                            value={form.groupId}
                            onChange={handleChange}
                            required
                        >
                            <option value="">Select an active group</option>

                            {groups.map((group) => (
                                <option
                                    key={group.groupId}
                                    value={group.groupId}
                                >
                                    {group.groupName}
                                </option>
                            ))}
                        </select>

                        {groups.length === 0 && (
                            <p className="form-hint">
                                No active groups found. Create or activate a
                                group before adding a company.
                            </p>
                        )}

                        <button
                            type="submit"
                            disabled={saving || groups.length === 0}
                        >
                            {saving
                                ? "Saving..."
                                : editingId
                                    ? "Update Company"
                                    : "Add Company"}
                        </button>

                        {editingId && (
                            <button
                                type="button"
                                className="cancel-button"
                                onClick={handleCancel}
                            >
                                Cancel Edit
                            </button>
                        )}
                    </form>
                </section>

                <section className="welcome-card">
                    <h2>Company Dashboard</h2>
                    <p>View and manage registered companies.</p>

                    <div className="filter-container">
                        <label htmlFor="groupFilter">Filter by Group</label>

                        <select
                            id="groupFilter"
                            value={filterGroup}
                            onChange={(e) => setFilterGroup(e.target.value)}
                        >
                            <option value="">All Groups</option>

                            {groups.map((group) => (
                                <option
                                    key={group.groupId}
                                    value={group.groupId}
                                >
                                    {group.groupName}
                                </option>
                            ))}
                        </select>
                    </div>

                    {loading ? (
                        <p>Loading companies...</p>
                    ) : chains.length === 0 ? (
                        <p>No companies found for the selected filter.</p>
                    ) : (
                        <div className="groups-table-wrapper">
                            <table className="groups-table chains-table">
                                <thead>
                                    <tr>
                                        <th>Chain ID</th>
                                        <th>Company Name</th>
                                        <th>GSTN</th>
                                        <th>Group Name</th>
                                        <th>Status</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {chains.map((chain) => (
                                        <tr key={chain.chainId}>
                                            <td>{chain.chainId}</td>
                                            <td>{chain.companyName}</td>
                                            <td>{chain.gstnNumber}</td>
                                            <td>{chain.group?.groupName}</td>
                                            <td>
                                                <span className={
                                                    chain.isActive
                                                        ? "status-active"
                                                        : "status-inactive"
                                                }>
                                                    {chain.isActive
                                                        ? "Active"
                                                        : "Inactive"}
                                                </span>
                                            </td>
                                            <td className="group-actions">
                                                {chain.isActive && (
                                                    <>
                                                        <button
                                                            onClick={() =>
                                                                handleEdit(chain)
                                                            }
                                                        >
                                                            Edit
                                                        </button>

                                                        <button
                                                            className="deactivate-button"
                                                            onClick={() =>
                                                                handleDelete(chain)
                                                            }
                                                        >
                                                            Delete
                                                        </button>
                                                    </>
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

export default Chains;
