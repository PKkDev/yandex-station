import { executeCommand } from "../api/station-api";
import type { CommandProps } from "../models/ya-command";
import CommandForm from "./command-form";

function SimpleCommand({ commandKey }: CommandProps) {
  return (
    <CommandForm
      execute={() => executeCommand(commandKey)}
      submitLabel={
        commandKey === "devices" ? "Показать устройства" : "Отправить"
      }
    />
  );
}

export default SimpleCommand;
