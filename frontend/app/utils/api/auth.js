import {apiFetch} from "@/app/utils/fetcher";

const BASE_URL = `${process.env.NEXT_PUBLIC_API_URL}/auth`;

export async function login(username, password){
    return apiFetch(`${BASE_URL}/login`, {
        method: "POST",
        body: JSON.stringify({username, password})
    });
}

export async function register(user){
    return apiFetch(`${BASE_URL}/register`, {
        method: "POST",
        body: JSON.stringify(user)
    });
}

export async function changePassword(credentialId, passwords){
    return apiFetch(`${BASE_URL}/credentials/${credentialId}/password`, {
        method: "PATCH",
        body: JSON.stringify(passwords)
    });
}

export async function changeRole(credentialId, role){
    return apiFetch(`${BASE_URL}/credentials/${credentialId}/role`, {
        method: "PATCH",
        body: JSON.stringify({role})
    });
}