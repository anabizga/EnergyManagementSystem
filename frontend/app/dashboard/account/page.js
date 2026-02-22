"use client";

import { useUser } from "@/app/context/UserContext";
import { Mail, User, MapPin, Calendar, Shield } from "lucide-react";
import {useRouter} from "next/navigation";
import {useEffect} from "react";
import Cookies from "js-cookie";

export default function AccountPage() {
    const { user } = useUser();

    const router = useRouter();

    useEffect(() => {
        const token = Cookies.get("token");

        if (!token) {
            router.replace("/login");
            return;
        }
    }, [router]);

    if (!user) {
        return (
            <div className="flex items-center justify-center h-full text-gray-600">
                <p className="text-lg font-medium animate-pulse">Loading user info...</p>
            </div>
        );
    }

    const fields = [
        { label: "Full Name", value: user.name, icon: <User size={18} /> },
        { label: "Username", value: user.username, icon: <Shield size={18} /> },
        { label: "Email", value: user.email, icon: <Mail size={18} /> },
        { label: "Role", value: user.role, icon: <Shield size={18} /> },
        { label: "Age", value: user.age, icon: <Calendar size={18} /> },
        { label: "Address", value: user.address, icon: <MapPin size={18} /> },
    ];

    return (
        <div className="text-gray-800">
            <h1 className="text-4xl font-bold text-gray-900 mb-8">
                Account{" "}
                <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                    Details
                </span>
            </h1>

            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-8">
                {fields.map((item) => (
                    <div
                        key={item.label}
                        className="p-6 bg-white/80 border border-blue-200 rounded-2xl shadow-lg hover:shadow-xl transition-all duration-300 hover:-translate-y-1"
                    >
                        <div className="flex items-center gap-3 mb-3 text-blue-600">
                            {item.icon}
                            <h2 className="text-sm font-semibold uppercase tracking-wide text-gray-600">
                                {item.label}
                            </h2>
                        </div>
                        <p className="text-xl font-semibold text-gray-900">
                            {item.value || "—"}
                        </p>
                    </div>
                ))}
            </div>
        </div>
    );
}
