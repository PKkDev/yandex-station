import type { ComponentType } from "react";

export type CommandKey =
  | "devices"
  | "say"
  | "cmd"
  | "volume"
  | "play"
  | "stop"
  | "next"
  | "prev"
  | "status";

export interface CommandProps {
  commandKey: CommandKey;
}

export interface YaCommand {
  key: CommandKey;
  title: string;
  component: ComponentType<CommandProps> | null;
}
