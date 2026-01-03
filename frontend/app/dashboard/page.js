"use client";

import {useUser} from "@/app/context/UserContext";
import {useRouter} from "next/navigation";
import {useEffect} from "react";
import Cookies from "js-cookie";

export default function DashboardPage() {
    const router = useRouter();

    useEffect(() => {
        const token = Cookies.get("token");

        if (!token) {
            router.replace("/login");
            return;
        }
    }, [router]);

    const cards = [
        { title: "Total Devices", value: "124" },
        { title: "Active Users", value: "42" },
        { title: "Power Usage", value: "73%" },
    ];

    return (
        <div>
            <h1 className="text-4xl font-bold text-gray-900 mb-8">
                Welcome to your{" "}
                <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                    Dashboard
                </span>
            </h1>

            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-8">
                {cards.map((card) => (
                    <div
                        key={card.title}
                        className="p-6 bg-white/80 border border-blue-200 rounded-2xl shadow-lg hover:shadow-xl transition-all duration-300 hover:-translate-y-1"
                    >
                        <h2 className="text-gray-600 text-sm font-semibold uppercase tracking-wide">
                            {card.title}
                        </h2>
                        <p className="text-3xl font-bold text-blue-700 mt-3">{card.value}</p>
                    </div>
                ))}
            </div>
        </div>
    );
}
