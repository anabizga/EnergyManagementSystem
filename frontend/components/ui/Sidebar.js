"use client";
import { useRouter, usePathname } from "next/navigation";
import { useUser } from "@/app/context/UserContext";
import {LayoutDashboard, Cpu, Users, UserCircle2, LogOut, Zap, MessageCircleIcon} from "lucide-react";
import {useEffect, useState} from "react";

function Message(props) {
    return null;
}

export default function Sidebar() {
    const router = useRouter();
    const pathname = usePathname();
    const { user, logout } = useUser();

    const handleLogout = () => {
        logout();
        router.push("/login");
    };

    const [isClient, setIsClient] = useState(false);
    // eslint-disable-next-line react-hooks/set-state-in-effect
    useEffect(() => setIsClient(true), []);

    if (!isClient) {
        return (
            <aside className="w-64 bg-gradient-to-b from-blue-50 via-blue-100 to-blue-200 border-r border-blue-200 shadow-sm flex flex-col justify-between" />
        );
    }

    const links = [
        { name: "Devices", icon: <Cpu size={20} />, path: "/dashboard/devices" },
    ];

    if (user?.role === "ADMIN") {
        links.push({
            name: "Users",
            icon: <Users size={20} />,
            path: "/dashboard/users",
        });
        links.push({
            name: "Chat",
            icon: <MessageCircleIcon size={20} />,
            path: "/dashboard/chat-administration/admin",
        });
    }
    if (user?.role === "CLIENT") {
        links.push({
            name: "Energy consumption",
            icon: <Zap size={20} />,
            path: "/dashboard/devices/consumption",
        });
        links.push({
            name: "Customer Support",
            icon: <MessageCircleIcon size={20} />,
            path: "/dashboard/chat",
        });
        links.push({
            name: "Contact Administration",
            icon: <MessageCircleIcon size={20} />,
            path: "/dashboard/chat-administration/client",
        });
    }

    return (
        <aside className="w-64 bg-gradient-to-b from-blue-50 via-blue-100 to-blue-200 border-r border-blue-200 shadow-sm flex flex-col justify-between">
            <div>
                <div className="p-6 border-b border-blue-200 flex flex-col items-center text-center">
                    <h2 className="mt-3 text-lg font-semibold text-gray-800 truncate max-w-[180px]">
                        {user?.name || "User"}
                    </h2>
                    <p className="text-xs font-medium text-blue-700 bg-blue-100 px-3 py-0.5 mt-1 rounded-full uppercase tracking-wide">
                        {user?.role || "Client"}
                    </p>
                </div>

                <div className="p-4 border-b border-blue-200">
                    <button
                        onClick={() => router.push("/dashboard")}
                        className={`flex items-center gap-3 w-full px-4 py-3 text-gray-800 rounded-lg transition-all duration-200 
                            ${
                            pathname === "/dashboard"
                                ? "bg-white shadow text-blue-700 border border-blue-300"
                                : "hover:bg-white/70 hover:text-blue-700"
                        }`}
                    >
                        <div className="p-2 bg-blue-100 text-blue-600 rounded-md">
                            <LayoutDashboard size={20}/>
                        </div>
                        <span className="font-medium">Dashboard</span>
                    </button>
                </div>
                <nav className="flex flex-col flex-1 p-4 mt-2 space-y-1">
                    {links.map((link) => (
                        <button
                            key={link.name}
                            onClick={() => router.push(link.path)}
                            className={`flex items-center gap-3 w-full px-4 py-3 text-gray-800 rounded-lg transition-all duration-200 
                            ${
                                pathname === link.path
                                    ? "bg-white shadow text-blue-700 border border-blue-300"
                                    : "hover:bg-white/70 hover:text-blue-700"
                            }`}
                        >
                            <div className="p-2 bg-blue-100 text-blue-600 rounded-md">
                                {link.icon}
                            </div>
                            <span className="font-medium">{link.name}</span>
                        </button>
                    ))}
                </nav>
            </div>

            <div className="p-5 border-t border-blue-200 bg-white/60 backdrop-blur-md mt-auto flex flex-col gap-2">
                <button
                    onClick={() => router.push("/dashboard/account")}
                    className="flex items-center gap-3 px-4 py-2 text-gray-700 rounded-lg font-medium transition-all hover:bg-white/70"
                >
                    <UserCircle2 size={20} className="text-blue-600"/>
                    <span>Account</span>
                </button>

                <button
                    onClick={handleLogout}
                    className="flex items-center gap-3 px-4 py-2 text-gray-700 rounded-lg font-semibold transition-all hover:bg-red-100 hover:text-red-600"
                >
                    <LogOut size={20}/>
                    <span>Logout</span>
                </button>
            </div>
        </aside>
    );
}
