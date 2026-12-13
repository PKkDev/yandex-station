import axios from "axios";
import type { CommandKey } from "../models/ya-command";

export interface DeviceSummary {
  id: string;
  name: string;
}

const http = axios.create({ baseURL: "/api" });

export async function executeCommand(
  command: CommandKey,
  argument?: string,
): Promise<DeviceSummary[] | undefined> {
  if (command === "devices") {
    const { data } = await http.get<DeviceSummary[]>("/devices");
    return data;
  }

  await http.post("/send", {
    command: command.toUpperCase(),
    arguments: argument ?? null,
  });
}

export function getCommandError(error: unknown): string {
  if (axios.isAxiosError<{ detail?: unknown }>(error)) {
    const detail = error.response?.data?.detail;
    if (typeof detail === "string" && detail.trim()) {
      return detail;
    }

    return error.response
      ? `Ошибка API (${error.response.status}).`
      : "Не удалось связаться с бэкендом.";
  }

  return "Не удалось выполнить команду.";
}
