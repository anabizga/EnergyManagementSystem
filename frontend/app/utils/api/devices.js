import {apiFetch} from "@/app/utils/fetcher";

const BASE_URL = `${process.env.NEXT_PUBLIC_API_URL}/devices`;

export async function getAllDevices() {
    return apiFetch(BASE_URL);
}

export async function getDeviceById(id) {
    return apiFetch(`${BASE_URL}/${id}`);
}

export async function getDevicesByUserId(userId) {
    return apiFetch(`${BASE_URL}/byUserId/${userId}`);
}

export async function createDevice(device) {
    return apiFetch(BASE_URL, {
        method: "POST",
        body: JSON.stringify(device),
    });
}

export async function updateDevice(id, device) {
    return apiFetch(`${BASE_URL}/${id}`, {
        method: "PUT",
        body: JSON.stringify(device),
    });
}

export async function deleteDevice(id) {
    return apiFetch(`${BASE_URL}/${id}`, {
        method: "DELETE"
    });
}

export async function deleteDevicesByUserId(userId) {
    return apiFetch(`${BASE_URL}/byUserId/${userId}`, {
        method: "DELETE"
    });
}

export async function assignDeviceToUser(deviceId, userId) {
    return apiFetch(`${BASE_URL}/${deviceId}/user`, {
        method: "PATCH",
        body: JSON.stringify(userId),
    });
}
