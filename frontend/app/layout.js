import "./globals.css";
import UserProviderWrapper from "./providers/Provider";

import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

export const metadata = {
    title: "Smart Devices App",
    description: "Manage smart devices and users efficiently",
};

export default function RootLayout({ children }) {
    return (
        <html lang="en">
        <body>
        <UserProviderWrapper>
            {children}
            <ToastContainer position="top-center" autoClose={5000} />
        </UserProviderWrapper>
        </body>
        </html>
    );
}
