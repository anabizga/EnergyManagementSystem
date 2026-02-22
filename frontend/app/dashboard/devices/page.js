"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useUser } from "@/app/context/UserContext";
import ClientDevicesSection from "@/components/ui/ClientDevicesSection";
import AdminDevicesSection from "@/components/ui/AdminDevicesSection";
import useOverconsumptionNotifications from "@/components/ui/Hooks";
import Cookies from "js-cookie";

export default function DevicesPage() {
    const { user } = useUser();
    const router = useRouter();
    const [isClient, setIsClient] = useState(false);

    useOverconsumptionNotifications(user?.id);

    useEffect(() => {
        // eslint-disable-next-line react-hooks/set-state-in-effect
        setIsClient(true);
    }, []);

    useEffect(() => {
        if (!isClient) return;
        const token = Cookies.get("token");

        if (!token) {
            router.replace("/login");
            return;
        }
    }, [isClient, user, router]);

    if (!isClient) return null;

    if (!user) {
        return (
            <div className="flex justify-center items-center h-screen text-gray-600">
                <p className="text-lg font-medium animate-pulse">
                    Checking access...
                </p>
            </div>
        );
    }

    if (user.role === "CLIENT") {
        return <ClientDevicesSection />;
    }

    if (user.role === "ADMIN") {
        return <AdminDevicesSection />;
    }

    return (
        <div className="flex justify-center items-center h-[70vh] text-gray-600">
            <p className="text-lg font-semibold">
                You are not authorized to view this page.
            </p>
        </div>
    );
}
