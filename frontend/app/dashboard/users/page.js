"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useUser } from "@/app/context/UserContext";
import Cookies from "js-cookie";
import {
    getAllUsers,
    updateUser,
    deleteUser,
} from "@/app/utils/api/users";
import { changeRole, register } from "@/app/utils/api/auth";
import {
    UserPlus,
    Edit,
    Trash2,
    Shield,
    X,
    Save,
} from "lucide-react";

export default function UsersPage() {
    const { user } = useUser();
    const router = useRouter();
    const [isClient, setIsClient] = useState(false);
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);

    const [showAddModal, setShowAddModal] = useState(false);
    const [showEditModal, setShowEditModal] = useState(false);
    const [showRoleModal, setShowRoleModal] = useState(false);

    const [selectedUser, setSelectedUser] = useState(null);
    const [newUser, setNewUser] = useState({
        name: "",
        username: "",
        email: "",
        age: "",
        address: "",
        password: "",
        role: "CLIENT",
    });

    useEffect(() => setIsClient(true), []);

    useEffect(() => {
        if (!isClient) return;

        const token = Cookies.get("token");
        if (!token) {
            router.replace("/login");
            return;
        }
        if (user && user.role !== "ADMIN") {
            router.replace("/dashboard");
            return;
        }

        const fetchUsers = async () => {
            try {
                const data = await getAllUsers();
                console.log(data);
                setUsers(data);
            } finally {
                setLoading(false);
            }
        };

        fetchUsers();
    }, [isClient, user, router]);

    const handleDelete = async (id) => {
        if (!confirm("Are you sure you want to delete this user?")) return;
        await deleteUser(id);
        setUsers(users.filter((u) => u.id !== id));
    };

    const handleAddUser = async () => {
        try {
            if (!newUser.name.trim()) {
                alert("Please enter the user's full name.");
                return;
            }

            if (!newUser.username.trim()) {
                alert("Please enter a username.");
                return;
            }

            if (!newUser.email.trim()) {
                alert("Please enter an email address.");
                return;
            }

            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(newUser.email)) {
                alert("Please enter a valid email address.");
                return;
            }

            if (!newUser.age || isNaN(newUser.age) || newUser.age < 10 || newUser.age > 120) {
                alert("Please enter a valid age between 10 and 120.");
                return;
            }

            if (!newUser.address.trim()) {
                alert("Please enter the user's address.");
                return;
            }

            if (!newUser.password) {
                alert("Please enter a password.");
                return;
            }

            if (newUser.password.length < 8 || !/[A-Za-z]/.test(newUser.password)) {
                alert("Password must be at least 8 characters long and contain at least one letter.");
                return;
            }

            const created = await register(newUser);

            console.log(created);

            setUsers([...users, created]);

            setNewUser({
                name: "",
                username: "",
                email: "",
                age: "",
                address: "",
                password: "",
                role: "CLIENT",
            });
            setShowAddModal(false);

            alert("User added successfully!");
        } catch (err) {
            console.error("Add user error:", err);

            let errorMessage = err?.message || "";
            errorMessage = errorMessage.toLowerCase();

            if (errorMessage.includes("user already exists")) {
                alert("A user with this username or email already exists.");
            } else if (errorMessage.includes("password")) {
                alert("Password must be at least 8 characters long and contain at least one letter.");
            } else if (errorMessage.includes("email")) {
                alert("Please enter a valid email address.");
            } else if (errorMessage.includes("username")) {
                alert("Username already exists or is invalid.");
            } else if (errorMessage.includes("methodargumentnotvalidexception")) {
                alert("One or more fields are invalid. Please check your input.");
            } else {
                alert("Failed to add user. Please check your input and try again.");
            }
            return;
        }
    };

    const handleEditUser = async () => {
        try {
            if (!selectedUser.name.trim()) {
                alert("Please enter the user's full name.");
                return;
            }

            if (!selectedUser.email.trim()) {
                alert("Please enter an email address.");
                return;
            }

            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(selectedUser.email)) {
                alert("Please enter a valid email address.");
                return;
            }

            if (!selectedUser.age || isNaN(selectedUser.age) || selectedUser.age < 10 || selectedUser.age > 120) {
                alert("Please enter a valid age between 10 and 120.");
                return;
            }

            if (!selectedUser.address.trim()) {
                alert("Please enter the user's address.");
                return;
            }

            const updated = await updateUser(selectedUser.id, selectedUser);

            setUsers(users.map((u) =>
                u.id === selectedUser.id
                    ? { ...u, ...updated, username: u.username, role: u.role }
                    : u
            ));
            setShowEditModal(false);

            alert("User updated successfully!");
        } catch (err) {
            console.error("Edit user error:", err);

            let errorMessage = err?.message || "";
            errorMessage = errorMessage.toLowerCase();

            if (errorMessage.includes("email")) {
                alert("Invalid or duplicate email address.");
            } else if (errorMessage.includes("username")) {
                alert("Username cannot be changed or is invalid.");
            } else if (errorMessage.includes("methodargumentnotvalidexception")) {
                alert("One or more fields are invalid. Please check your input.");
            } else {
                alert("Failed to update user. Please try again.");
            }
        }
    };

    const handleChangeRole = async () => {
        const newRole = selectedUser.role === "ADMIN" ? "CLIENT" : "ADMIN";
        await changeRole(selectedUser.credentialId, newRole);
        setUsers(
            users.map((u) =>
                u.id === selectedUser.id ? { ...u, role: newRole } : u
            )
        );
        setShowRoleModal(false);
    };

    if (!isClient || loading)
        return (
            <div className="flex justify-center items-center h-[70vh] text-gray-600">
                <p className="text-lg font-medium animate-pulse">Loading users...</p>
            </div>
        );

    return (
        <div className="p-8 text-gray-800">
            <div className="flex items-center justify-between mb-10">
                <h1 className="text-4xl font-bold">
                    Manage{" "}
                    <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
            Users
          </span>
                </h1>
                <button
                    onClick={() => setShowAddModal(true)}
                    className="flex items-center gap-2 bg-gradient-to-r from-blue-600 to-purple-600 text-white px-6 py-3 rounded-xl shadow-md hover:shadow-lg hover:from-blue-700 hover:to-purple-700 transition-all duration-200 font-semibold"
                >
                    <UserPlus size={20} />
                    Add User
                </button>
            </div>

            <div className="overflow-x-auto bg-white/80 border border-blue-200 rounded-2xl shadow-lg max-w-6xl mx-auto backdrop-blur-sm">
                <table className="min-w-full text-left text-gray-700">
                    <thead className="bg-blue-100/80 text-blue-900 font-semibold uppercase text-sm tracking-wide">
                    <tr>
                        <th className="px-6 py-4">Name</th>
                        <th className="px-6 py-4">Username</th>
                        <th className="px-6 py-4">Email</th>
                        <th className="px-6 py-4">Address</th>
                        <th className="px-6 py-4">Age</th>
                        <th className="px-6 py-4">Role</th>
                        <th className="px-6 py-4 text-center">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {users.map((u, index) => (
                        <tr
                            key={u.id || `${u.username}-${index}`}
                            className={`border-t ${
                                index % 2 === 0 ? "bg-blue-50/40" : "bg-white/60"
                            } hover:bg-blue-100/50 transition`}
                        >
                            <td className="px-6 py-3">{u.name}</td>
                            <td className="px-6 py-3">{u.username}</td>
                            <td className="px-6 py-3">{u.email}</td>
                            <td className="px-6 py-3">{u.address}</td>
                            <td className="px-6 py-3">{u.age}</td>
                            <td className="px-6 py-3">
                  <span
                      className={`px-3 py-1 rounded-full text-sm font-medium ${
                          u.role === "ADMIN"
                              ? "bg-purple-100 text-purple-700"
                              : "bg-blue-100 text-blue-700"
                      }`}
                  >
                    {u.role}
                  </span>
                            </td>
                            <td className="px-6 py-3 flex justify-center gap-4">
                                <button
                                    onClick={() => {
                                        setSelectedUser(u);
                                        setShowEditModal(true);
                                    }}
                                    className="text-blue-600 hover:text-blue-800 flex items-center gap-1"
                                    title="Edit"
                                >
                                    <Edit size={18}/> Edit
                                </button>
                                <button
                                    onClick={() => {
                                        setSelectedUser(u);
                                        setShowRoleModal(true);
                                    }}
                                    className="text-purple-600 hover:text-purple-800 flex items-center gap-1"
                                    title="Change Role"
                                >
                                    <Shield size={18}/> Role
                                </button>
                                <button
                                    onClick={() => handleDelete(u.id)}
                                    className="text-red-600 hover:text-red-800 flex items-center gap-1"
                                    title="Delete"
                                >
                                    <Trash2 size={18}/> Delete
                                </button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>


            {showAddModal && (
                <Modal title="Add New User" onClose={() => setShowAddModal(false)}>
                    <UserForm
                        data={newUser}
                        setData={setNewUser}
                        onSave={handleAddUser}
                        buttonLabel="Add User"
                    />
                </Modal>
            )}

            {showEditModal && selectedUser && (
                <Modal title="Edit User" onClose={() => setShowEditModal(false)}>
                    <UserForm
                        data={selectedUser}
                        setData={setSelectedUser}
                        onSave={handleEditUser}
                        buttonLabel="Save Changes"
                    />
                </Modal>
            )}

            {showRoleModal && selectedUser && (
                <Modal
                    title={`Change Role for ${selectedUser.username}`} onClose={() => setShowRoleModal(false)}>
                    <p className="text-gray-700 text-lg mb-4">
                        Current role:{" "}
                        <span className="font-semibold">{selectedUser.role}</span>
                    </p>
                    <p className="mb-6">
                        Change role to{" "}
                        <span className="font-semibold">
              {selectedUser.role === "ADMIN" ? "CLIENT" : "ADMIN"}?
            </span>
                    </p>
                    <div className="flex justify-end gap-4">
                        <button
                            onClick={() => setShowRoleModal(false)}
                            className="px-4 py-2 rounded-lg text-gray-600 hover:text-gray-800"
                        >
                            Cancel
                        </button>
                        <button
                            onClick={handleChangeRole}
                            className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
                        >
                            Confirm
                        </button>
                    </div>
                </Modal>
            )}
        </div>
    );
}

function Modal({ title, children, onClose }) {
    return (
        <div
            className="fixed inset-0 z-[9999] bg-black/50 backdrop-blur-sm flex justify-center items-center"
            style={{ position: "fixed" }}
        >
            <div
                className="bg-white w-full max-w-md rounded-2xl shadow-2xl p-6 relative animate-fadeIn border border-gray-200"
                style={{
                    zIndex: 10000,
                    boxShadow: "0 8px 30px rgba(0,0,0,0.2)",
                }}
            >
                <button
                    onClick={onClose}
                    className="absolute top-3 right-3 text-gray-400 hover:text-gray-600 transition"
                >
                    <X size={20} />
                </button>

                <h3 className="text-xl font-semibold mb-4 text-gray-800 text-center border-b border-gray-200 pb-2">
                    {title}
                </h3>

                <div className="max-h-[70vh] overflow-y-auto pr-1">{children}</div>
            </div>
        </div>
    );
}

function UserForm({ data, setData, onSave, buttonLabel }) {
    const isEditing = buttonLabel.toLowerCase().includes("save");
    const fields = isEditing
        ? [
            { key: "name", label: "Full Name" },
            { key: "email", label: "Email" },
            { key: "age", label: "Age" },
            { key: "address", label: "Address" },
        ]
        : [
            { key: "name", label: "Full Name" },
            { key: "username", label: "Username" },
            { key: "email", label: "Email" },
            { key: "age", label: "Age" },
            { key: "address", label: "Address" },
            { key: "password", label: "Password", type: "password" },
        ];

    return (
        <form
            onSubmit={(e) => {
                e.preventDefault();
                onSave();
            }}
            className="flex flex-col gap-4"
        >
            {fields.map(({ key, label, type }) => (
                <div key={key} className="flex flex-col">
                    <label className="text-gray-600 text-sm font-medium mb-1">
                        {label}
                    </label>
                    <input
                        type={type || "text"}
                        placeholder={label}
                        value={data[key] || ""}
                        onChange={(e) => setData({ ...data, [key]: e.target.value })}
                        className="w-full p-3 rounded-lg border border-gray-300 focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
                    />
                </div>
            ))}

            <div className="flex justify-end mt-6">
                <button
                    type="submit"
                    className="px-6 py-2.5 bg-gradient-to-r from-blue-600 to-purple-600 text-white rounded-lg hover:from-blue-700 hover:to-purple-700 transition shadow-md font-semibold"
                >
                    {buttonLabel}
                </button>
            </div>
        </form>
    );
}
