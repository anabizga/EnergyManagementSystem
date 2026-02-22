"use client";
import Sidebar from "@/components/ui/Sidebar";

export default function DashboardLayout({ children }) {
    return (
        <div className="flex min-h-screen bg-gradient-to-br from-blue-100 via-blue-200 to-blue-300 text-gray-800">
            <Sidebar />
            <main className="flex-1 p-10 overflow-y-auto">
                {children}
            </main>
        </div>
    );
}
