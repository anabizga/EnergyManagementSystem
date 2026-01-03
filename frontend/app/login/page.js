"use client";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { login } from "@/app/utils/api/auth";
import {jwtDecode} from 'jwt-decode';
import Cookies from "js-cookie";
import { useUser } from "@/app/context/UserContext";
import {getUserByCredentialId} from "@/app/utils/api/users";

export default function LoginPage() {
    const router = useRouter();
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const { setUser } = useUser();

    const handleLogin = async (e) => {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            const data = await login(username, password);
            const token = data.token;

            Cookies.set("token", token, {
                expires: 1,
                secure: true,
                sameSite: "None",
            });

            try {
                const decoded = jwtDecode(token);
                const credentialId = decoded.sub;
                const role = decoded.role;
                const username = decoded.username;

                const userInfo = await getUserByCredentialId(credentialId);
                const mergedUser = {
                    ...userInfo,
                    role,
                    username,
                };

                setUser(mergedUser);
                localStorage.setItem("user", JSON.stringify(mergedUser));
                router.replace('/dashboard');

            } catch (e) {
                console.error('Invalid token:', e);
                localStorage.removeItem('token');
            }
        } catch (err) {
            setError(err.message || "Login failed. Please check your credentials.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <main className="min-h-screen flex flex-col items-center justify-center bg-gradient-to-b from-blue-100 to-blue-300 text-gray-800">
            <div className="bg-white/80 backdrop-blur-md shadow-2xl rounded-2xl p-10 w-full max-w-md">
                <h2 className="text-3xl font-bold text-center text-gray-900 mb-6">
                    Login
                </h2>

                {error && (
                    <p className="text-red-500 text-sm text-center mb-4">{error}</p>
                )}

                <form onSubmit={handleLogin} className="space-y-5">
                    <div>
                        <label className="block text-sm font-medium mb-1 text-gray-700">
                            Username
                        </label>
                        <input
                            type="text"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-400"
                            placeholder="Enter your username"
                            required
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-1 text-gray-700">
                            Password
                        </label>
                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-400"
                            placeholder="Enter your password"
                            required
                        />
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className={`w-full py-2 text-lg font-semibold rounded-lg shadow transition 
              ${
                            loading
                                ? "bg-blue-400 cursor-not-allowed"
                                : "bg-blue-600 hover:bg-blue-700 text-white"
                        }`}
                    >
                        {loading ? "Logging in..." : "Login"}
                    </button>
                </form>
            </div>

            <footer className="mt-12 text-gray-700 text-sm">
                © {new Date().getFullYear()} Smart Devices App — All Rights Reserved
            </footer>
        </main>
    );
}
