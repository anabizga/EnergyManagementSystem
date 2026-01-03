"use client";

import { useState, useEffect } from "react";
import { Line, Bar } from "react-chartjs-2";
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    Tooltip,
    Legend,
} from "chart.js";
import { useUser } from "@/app/context/UserContext";
import { getDevicesByUserId } from "@/app/utils/api/devices";
import { getMonitoringDataByDeviceIdAndDate } from "@/app/utils/api/consumption";

import { Calendar, Cpu, BarChart2, LineChart, FolderX } from "lucide-react";

ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    Tooltip,
    Legend
);

export default function ConsumptionPage() {
    const { user } = useUser();

    const [selectedDate, setSelectedDate] = useState(null);
    const [chartType, setChartType] = useState("line");

    const [devices, setDevices] = useState([]);
    const [selectedDevice, setSelectedDevice] = useState(null);

    const [data, setData] = useState([]);

    const [loadingDevices, setLoadingDevices] = useState(true);
    const [loadingData, setLoadingData] = useState(false);
    const [error, setError] = useState(null);

    // Set date on client
    useEffect(() => {
        setSelectedDate(new Date().toISOString().split("T")[0]);
    }, []);

    // Fetch devices
    useEffect(() => {
        if (!user?.id) return;

        const load = async () => {
            try {
                setLoadingDevices(true);
                const res = await getDevicesByUserId(user.id);

                setDevices(res || []);

                if (res && res.length > 0) {
                    setSelectedDevice(res[0].id);
                }
            } catch (e) {
                setError("Failed to load devices.");
            } finally {
                setLoadingDevices(false);
            }
        };

        load();
    }, [user?.id]);

    // Fetch consumption data
    useEffect(() => {
        if (!selectedDevice || !selectedDate) return;

        const load = async () => {
            try {
                setLoadingData(true);
                setError(null);

                const json = await getMonitoringDataByDeviceIdAndDate(
                    selectedDevice,
                    selectedDate
                );

                const sorted = [...json].sort((a, b) => a.hour - b.hour);
                setData(sorted);
            } catch (e) {
                setError("Failed to load consumption data.");
                setData([]);
            } finally {
                setLoadingData(false);
            }
        };

        load();
    }, [selectedDevice, selectedDate]);

    if (loadingDevices || !selectedDate || !selectedDevice) {
        return (
            <div className="flex items-center justify-center h-[60vh] text-gray-600">
                <p className="text-lg font-medium animate-pulse">
                    Loading your consumption data...
                </p>
            </div>
        );
    }

    // No devices
    if (devices.length === 0) {
        return (
            <div className="flex flex-col items-center justify-center min-h-[70vh] text-gray-600">
                <FolderX size={64} className="text-blue-400 mb-4" />
                <h2 className="text-2xl font-semibold mb-2">No Devices Found</h2>
                <p className="text-gray-500 text-center max-w-md">
                    Add a device to monitor energy consumption.
                </p>
            </div>
        );
    }

    const chartOptions = {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                labels: {
                    color: "#1f2937",
                    font: {
                        size: 14,
                        weight: "bold",
                    },
                },
            },
        },
        scales: {
            x: {
                ticks: {
                    color: "#4b5563",
                    font: { size: 13 },
                },
                grid: {
                    color: "rgba(0,0,0,0.05)",
                },
            },
            y: {
                ticks: {
                    color: "#4b5563",
                    font: { size: 13 },
                },
                grid: {
                    color: "rgba(0,0,0,0.05)",
                },
                beginAtZero: false,
            },
        },
    };

    const chartData = {
        labels: data.map((item) => `${item.hour}:00`),
        datasets: [
            {
                label: "Energy Consumption (kWh)",
                data: data.map((item) => item.energyKwh),
                borderColor: "rgba(59,130,246,0.9)",
                backgroundColor: "rgba(59,130,246,0.4)",
                pointBackgroundColor: "rgba(59,130,246,1)",
                pointBorderColor: "#ffffff",
                pointBorderWidth: 2,
                pointRadius: 5,
                borderWidth: 3,
                tension: 0.35,
            },
        ],
    };


    return (
        <div className="text-gray-800">
            <h1 className="text-4xl font-bold text-gray-900 mb-10">
                Energy{" "}
                <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                    Consumption
                </span>
            </h1>

            {/* Filters */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
                {/* Device selector */}
                <div className="p-4 bg-white/80 border border-blue-200 rounded-2xl shadow transition-all">
                    <label className="font-semibold text-gray-700 flex items-center gap-2 mb-2">
                        <Cpu size={18} className="text-blue-500" />
                        Device
                    </label>
                    <select
                        value={selectedDevice}
                        onChange={(e) => setSelectedDevice(e.target.value)}
                        className="w-full border rounded-lg p-2"
                    >
                        {devices.map((d) => (
                            <option key={d.id} value={d.id}>
                                {d.name ?? d.description ?? d.id}
                            </option>
                        ))}
                    </select>
                </div>

                {/* Date selector */}
                <div className="p-4 bg-white/80 border border-blue-200 rounded-2xl shadow transition-all">
                    <label className="font-semibold text-gray-700 flex items-center gap-2 mb-2">
                        <Calendar size={18} className="text-purple-500" />
                        Day
                    </label>
                    <input
                        type="date"
                        value={selectedDate}
                        onChange={(e) => setSelectedDate(e.target.value)}
                        className="w-full border rounded-lg p-2"
                    />
                </div>

                {/* Chart type selector */}
                <div className="p-4 bg-white/80 border border-blue-200 rounded-2xl shadow transition-all">
                    <label className="font-semibold text-gray-700 flex items-center gap-2 mb-2">
                        {chartType === "line" ? (
                            <LineChart size={18} className="text-blue-500" />
                        ) : (
                            <BarChart2 size={18} className="text-purple-500" />
                        )}
                        Chart Type
                    </label>
                    <select
                        value={chartType}
                        onChange={(e) => setChartType(e.target.value)}
                        className="w-full border rounded-lg p-2"
                    >
                        <option value="line">Line Chart</option>
                        <option value="bar">Bar Chart</option>
                    </select>
                </div>
            </div>

            {/* Chart */}
            <div className="bg-white/90 p-6 rounded-2xl shadow-lg border border-blue-200 h-[400px]">
                {loadingData ? (
                    <div className="flex items-center justify-center h-full text-gray-600">
                        <p className="animate-pulse">Loading chart...</p>
                    </div>
                ) : data.length === 0 ? (
                    <p className="text-gray-500 text-center py-10">
                        No consumption data for selected day.
                    </p>
                ) : chartType === "line" ? (
                    <Line data={chartData} options={chartOptions}/>
                ) : (
                    <Bar data={chartData} options={chartOptions}/>
                )}
            </div>
        </div>
    );
}
