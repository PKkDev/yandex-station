import { useState } from "react";
import { executeCommand } from "../api/station-api";
import type { CommandProps } from "../models/ya-command";
import CommandForm from "./command-form";
import styles from "./command-form.module.scss";

const fields = {
  say: { label: "Текст для озвучивания", initial: "Привет, привет" },
  cmd: { label: "Фраза для Алисы", initial: "" },
  volume: { label: "Громкость, %", initial: "50" },
};

function ArgumentCommand({ commandKey }: CommandProps) {
  const isVolume = commandKey === "volume";
  const field = isVolume
    ? fields.volume
    : commandKey === "cmd"
      ? fields.cmd
      : fields.say;
  const [value, setValue] = useState(field.initial);

  function send() {
    const argument = isVolume ? String(Number(value) / 100) : value;
    return executeCommand(commandKey, argument);
  }

  return (
    <CommandForm execute={send} canSubmit={value.trim().length > 0}>
      <label className={styles.field}>
        <span>{field.label}</span>
        <input
          className={styles.input}
          value={value}
          type={isVolume ? "number" : "text"}
          min={isVolume ? 0 : undefined}
          max={isVolume ? 100 : undefined}
          required
          onChange={(event) => setValue(event.currentTarget.value)}
        />
      </label>
    </CommandForm>
  );
}

export default ArgumentCommand;
