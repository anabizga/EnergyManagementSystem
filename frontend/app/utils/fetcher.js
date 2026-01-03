"use client";

import Cookies from "js-cookie";

export async function apiFetch(url, options = {}) {
    const token = typeof window !== "undefined" ? Cookies.get("token") : null;
    console.log("TOKEEEEN", token);
		
    const headers = {
        "Content-Type": "application/json",
        ...(token && {Authorization: `Bearer ${token}`}),
        ...options.headers,
    };

    const response = await fetch(url, {...options, 
        headers,
    });

    let data = null;
    const contentType = response.headers.get("content-type");
    if (contentType && contentType.includes("application/json")) {
        data = await response.json();
    } else {
        data = await response.text();
    }

    if (!response.ok) {
        const message = data?.message || data?.error || "Request failed";
        const details = Array.isArray(data?.details)
            ? data.details.join(", ")
            : data?.details || "";
        const fullError = details ? `${message}: ${details}` : message;
        throw new Error(fullError);
    }

    return data;
}
