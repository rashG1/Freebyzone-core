import "server-only";
import { readMine } from "@/lib/api/read";
import { adminUserType, listOf, roomType, shopType, summaryType, type Room, type Shop } from "@/lib/api/types";

const EMPTY = { items: [], more: false };

export const getSummary = () => readMine("admin/summary", summaryType);

export async function getShops(status: Shop["status"], page = 0) {
  return (await readMine(`admin/shops?status=${status}&page=${page}`, listOf(shopType))) ?? EMPTY;
}

export async function getWaitingRooms(page = 0) {
  return (await readMine(`admin/rooms/waiting?page=${page}`, listOf(roomType))) ?? EMPTY;
}

export async function getRoomsByStatus(status: Room["status"], page = 0) {
  return (await readMine(`admin/rooms?status=${status}&page=${page}`, listOf(roomType))) ?? EMPTY;
}

export async function getUsers(search: string, page = 0) {
  const query = new URLSearchParams({ search, page: String(page) });
  return (await readMine(`auth/admin/users?${query}`, listOf(adminUserType))) ?? EMPTY;
}
