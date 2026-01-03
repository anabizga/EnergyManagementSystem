import {apiFetch} from "@/app/utils/fetcher";

const BASE_URL = `${process.env.NEXT_PUBLIC_API_URL}/consumption`;

export async function getMonitoringDataByDeviceIdAndDate(id, date) {
    return apiFetch(`${BASE_URL}/device/${id}?date=${date}`);
}