import { apiFetch } from "@/app/utils/fetcher";

const BASE_URL = `${process.env.NEXT_PUBLIC_API_URL}/users`;

export async function getAllUsers() {
    return apiFetch(BASE_URL);
}

export async function getUserById(id) {
    return apiFetch(`${BASE_URL}/${id}`);
}

export async function getUserByCredentialId(credentialId){
    return apiFetch(`${BASE_URL}/byCredential/${credentialId}`);
}

export async function updateUser(id, user) {
    return apiFetch(`${BASE_URL}/${id}`, {
        method: "PUT",
        body: JSON.stringify(user),
    });
}

export async function deleteUser(id) {
    return apiFetch(`${BASE_URL}/${id}`, { method: "DELETE" });
}