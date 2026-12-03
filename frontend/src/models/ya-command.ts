import type { ComponentType } from "react";

export interface YaCommand {
  key: string;
  title: string;
  component: ComponentType<{ commandKey: string }> | null;
}
