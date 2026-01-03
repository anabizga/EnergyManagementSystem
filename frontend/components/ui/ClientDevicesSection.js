"use client";

import { useEffect, useState } from "react";
import { getDevicesByUserId } from "@/app/utils/api/devices";
import { Cpu, Zap, FileText, FolderX } from "lucide-react";
import { useUser } from "@/app/context/UserContext";

export default function ClientDevicesSection() {
    const { user } = useUser();
    const [devices, setDevices] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        if (!user?.id) return;

        const fetchDevices = async () => {
            try {
                setLoading(true);
                const response = await getDevicesByUserId(user.id);

                if (!response || response.length === 0) {
                    setDevices([]);
                } else {
                    setDevices(response);
                }
            } catch (err) {
                if (err.message?.includes("Resource not found")) {
                    setDevices([]);
                } else {
                    console.error("Failed to fetch devices:", err);
                    setError("We couldn't load your devices. Please try again later.");
                }
            } finally {
                setLoading(false);
            }
        };

        fetchDevices();
    }, [user?.id]);

    if (loading) {
        return (
            <div className="flex items-center justify-center h-[60vh] text-gray-600">
                <p className="text-lg font-medium animate-pulse">
                    Loading your devices...
                </p>
            </div>
        );
    }

    if (error) {
        return (
            <div className="flex flex-col items-center justify-center h-[60vh] text-red-600 font-semibold">
                ⚠️ {error}
            </div>
        );
    }

    if (devices.length === 0) {
        return (
            <div className="flex flex-col items-center justify-center min-h-[70vh] text-gray-600">
                <FolderX size={64} className="text-blue-400 mb-4" />
                <h2 className="text-2xl font-semibold mb-2">No Devices Found</h2>
                <p className="text-gray-500 text-center max-w-md">
                    It looks like you don’t have any devices linked to your account yet.
                    <br />
                    Add a new one to get started!
                </p>
            </div>
        );
    }

    return (
        <div className="text-gray-800">
            <h1 className="text-4xl font-bold text-gray-900 mb-8">
                Your{" "}
                <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                    Devices
                </span>
            </h1>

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
                            <p className="flex items-center gap-2">
                                <FileText size={16} className="text-blue-500" />
                                <span className="font-medium">Description:</span>{" "}
                                {device.description}
                            </p>
                            <p className="flex items-center gap-2">
                                <Zap size={16} className="text-yellow-500" />
                                <span className="font-medium">Max Consumption:</span>{" "}
                                {device.maxConsumption} W
                            </p>
                            <p className="text-sm text-gray-500">
                                Device ID:{" "}
                                <span className="font-mono text-gray-600 text-xs">
                                    {device.id}
                                </span>
                            </p>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}
