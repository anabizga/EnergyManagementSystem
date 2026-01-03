'use client';

import {useEffect} from 'react';
import {useRouter} from 'next/navigation';
import {jwtDecode} from 'jwt-decode';
import Cookies from "js-cookie";

export default function LandingPage() {
    const router = useRouter();

    useEffect(() => {
        const token = Cookies.get("token");
        if (token) {
            try {
                const {role} = jwtDecode(token);
                router.replace('/dashboard');
            } catch (e) {
                console.error('Invalid token:', e);
                localStorage.removeItem('token');
            }
        }
    }, [router]);

    return (
        <main className="min-h-screen flex flex-col items-center justify-center bg-gradient-to-b from-blue-100 to-blue-300 text-gray-800">
            <div className="bg-white/80 backdrop-blur-md shadow-2xl rounded-2xl p-10 w-full max-w-lg text-center">
                <h1 className="text-4xl font-bold mb-4 text-gray-900">Welcome to Smart Devices App</h1>
                <p className="mb-8 text-lg text-gray-600">
                    Manage your devices and users in one intuitive dashboard.
                </p>

                <div className="flex justify-center">
                    <button
                        onClick={() => router.push('/login')}
                        className="px-8 py-3 bg-blue-600 hover:bg-blue-700 text-white rounded-lg font-medium shadow transition"
                    >
                        Get Started
                    </button>
                </div>
            </div>

            <footer className="mt-12 text-gray-700 text-sm">
                © {new Date().getFullYear()} Smart Devices App — All Rights Reserved
            </footer>
        </main>
    );
}