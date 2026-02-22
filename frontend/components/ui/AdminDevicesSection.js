"use client";

import {useEffect, useMemo, useState} from "react";
import {
    getAllDevices,
    createDevice,
    updateDevice,
    deleteDevice,
    assignDeviceToUser,
} from "@/app/utils/api/devices";
import { getAllUsers } from "@/app/utils/api/users";
import {Cpu, Plus, Edit, Trash2, UserPlus, X} from "lucide-react";
import toast from "react-hot-toast";

export default function AdminDevicesSection() {
    const [devices, setDevices] = useState([]);
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [showModal, setShowModal] = useState(false);
    const [showAssignModal, setShowAssignModal] = useState(false);
    const [currentDevice, setCurrentDevice] = useState(null);
    const [formData, setFormData] = useState({
        name: "",
        description: "",
        maxConsumption: "",
    });
    const [selectedUser, setSelectedUser] = useState("");

    const userMap = useMemo(() => {
        const map = {};
        users.forEach((u) => {
            map[u.id] = u.name || "Unknown";
        });
        return map;
    }, [users]);

    useEffect(() => {
        const fetchData = async () => {
            try {
                setLoading(true);
                const [devs, usrs] = await Promise.all([getAllDevices(), getAllUsers()]);
                setDevices(devs || []);
                setUsers(usrs || []);
            } catch (err) {
                console.error("Error loading devices/users:", err);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, []);

    const handleInputChange = (e) =>
        setFormData({ ...formData, [e.target.name]: e.target.value });

    const openAddModal = () => {
        setFormData({ name: "", description: "", maxConsumption: "" });
        setCurrentDevice(null);
        setShowModal(true);
    };

    const openEditModal = (device) => {
        setFormData({
            name: device.name,
            description: device.description,
            maxConsumption: device.maxConsumption,
        });
        setCurrentDevice(device);
        setShowModal(true);
    };

    const openAssignModal = (device) => {
        setCurrentDevice(device);
        setSelectedUser(device.userId || "");
        setShowAssignModal(true);
    };

    const handleSubmit = async () => {
        try {
            const payload = {
                ...formData,
                userId: currentDevice?.userId || null,
            };

            if (currentDevice) {
                await updateDevice(currentDevice.id, payload);
                toast.success("Device updated successfully!");
            } else {
                await createDevice(payload);
                toast.success("Device added successfully!");
            }
            setShowModal(false);
            refresh();
        } catch {
            toast.error("Failed to save device.");
        }
    };


    const handleDelete = async (id) => {
        if (!confirm("Are you sure you want to delete this device?")) return;
        try {
            await deleteDevice(id);
            toast.success("Device deleted!");
            refresh();
        } catch {
            toast.error("Failed to delete device.");
        }
    };

    const handleAssign = async () => {
        try {
            await assignDeviceToUser(currentDevice.id, selectedUser);
            toast.success("Device assigned!");
            setShowAssignModal(false);
            refresh();
        } catch {
            toast.error("Failed to assign device.");
        }
    };

    const refresh = async () => {
        try {
            const devs = await getAllDevices();
            setDevices(devs || []);
        } catch (err) {
            console.error("Refresh error:", err);
        }
    };

    if (loading) {
        return (
            <div className="flex justify-center items-center h-[60vh] text-gray-600">
                <p className="text-lg font-medium animate-pulse">
                    Loading devices...
                </p>
            </div>
        );
    }

    if (error) {
        return (
            <div className="flex flex-col items-center justify-center h-[60vh] text-red-600 font-semibold">
                {error}
            </div>
        );
    }

    return (
        <div className="text-gray-800">
            <div className="flex justify-between items-center mb-8">
                <h1 className="text-4xl font-bold text-gray-900">
                    Manage{" "}
                    <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                        Devices
                    </span>
                </h1>
                <button
                    onClick={openAddModal}
                    className="px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl flex items-center gap-2 shadow transition-all"
                >
                    <Plus size={18} /> Add Device
                </button>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-8">
                {devices.map((device) => (
                    <div
                        key={device.id}
                        className="p-6 bg-white/80 border border-blue-200 rounded-2xl shadow-lg hover:shadow-xl transition-all duration-300 hover:-translate-y-1"
                    >
                        <div className="flex items-center gap-3 mb-3">
                            <div className="p-3 bg-blue-100 text-blue-600 rounded-xl">
                                <Cpu size={22} />
                            </div>
                            <h2 className="text-lg font-bold text-gray-900">
                                {device.name}
                            </h2>
                        </div>

                        <div className="space-y-2 text-gray-700">
                            <p><span className="font-medium">Description:</span> {device.description}</p>
                            <p><span className="font-medium">Max Consumption:</span> {device.maxConsumption} W</p>
                            <p><span className="font-medium">Assigned to:</span>{" "}
                                {device.userId ? device.userName || "Unknown user" : "—"}
                            </p>
                        </div>

                        <div className="flex justify-end gap-3 mt-4">
                            <button
                                onClick={() => openEditModal(device)}
                                className="p-2 rounded-lg bg-yellow-100 text-yellow-700 hover:bg-yellow-200"
                                title="Edit"
                            >
                                <Edit size={18} />
                            </button>
                            <button
                                onClick={() => openAssignModal(device)}
                                className="p-2 rounded-lg bg-green-100 text-green-700 hover:bg-green-200"
                                title="Assign"
                            >
                                <UserPlus size={18} />
                            </button>
                            <button
                                onClick={() => handleDelete(device.id)}
                                className="p-2 rounded-lg bg-red-100 text-red-700 hover:bg-red-200"
                                title="Delete"
                            >
                                <Trash2 size={18} />
                            </button>
                        </div>
                    </div>
                ))}
            </div>

            {showModal && (
                <Modal onClose={() => setShowModal(false)}>
                    <h2 className="text-xl font-semibold mb-4">
                        {currentDevice ? "Edit Device" : "Add Device"}
                    </h2>
                    <div className="space-y-3">
                        <input
                            name="name"
                            placeholder="Device name"
                            value={formData.name}
                            onChange={handleInputChange}
                            className="w-full border rounded-lg p-2"
                        />
                        <input
                            name="description"
                            placeholder="Description"
                            value={formData.description}
                            onChange={handleInputChange}
                            className="w-full border rounded-lg p-2"
                        />
                        <input
                            name="maxConsumption"
                            type="number"
                            placeholder="Max Consumption (W)"
                            value={formData.maxConsumption}
                            onChange={handleInputChange}
                            className="w-full border rounded-lg p-2"
                        />
                        <div className="flex justify-end gap-3 mt-4">
                            <button
                                onClick={() => setShowModal(false)}
                                className="px-4 py-2 border rounded-lg"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleSubmit}
                                className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
                            >
                                Save
                            </button>
                        </div>
                    </div>
                </Modal>
            )}

            {showAssignModal && (
                <Modal onClose={() => setShowAssignModal(false)}>
                    <h2 className="text-xl font-semibold mb-4">
                        Assign Device to User
                    </h2>
                    <select
                        value={selectedUser}
                        onChange={(e) => setSelectedUser(e.target.value)}
                        className="w-full border rounded-lg p-2 mb-4"
                    >
                        <option value="">— Select User —</option>
                        {users.map((u) => (
                            <option key={u.id} value={u.id}>
                                {u.name} ({u.username})
                            </option>
                        ))}
                    </select>
                    <div className="flex justify-end gap-3">
                        <button
                            onClick={() => setShowAssignModal(false)}
                            className="px-4 py-2 border rounded-lg"
                        >
                            Cancel
                        </button>
                        <button
                            onClick={handleAssign}
                            className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700"
                        >
                            Assign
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
