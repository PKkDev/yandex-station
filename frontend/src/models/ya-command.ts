import type { ReactNode } from "react";

export interface YaCommand {
  key: string;
  title: string;
  component: ReactNode;
}
