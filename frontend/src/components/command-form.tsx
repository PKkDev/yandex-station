import { useState, type FormEvent, type ReactNode } from "react";
import { getCommandError, type DeviceSummary } from "../api/station-api";
import styles from "./command-form.module.scss";

interface CommandFormProps {
  execute: () => Promise<DeviceSummary[] | undefined>;
  children?: ReactNode;
  canSubmit?: boolean;
  submitLabel?: string;
}

type Submission =
  | { kind: "idle" | "pending" }
  | { kind: "success"; devices?: DeviceSummary[] }
  | { kind: "error"; message: string };

export default function CommandForm({
  execute,
  children,
  canSubmit = true,
  submitLabel = "Отправить",
}: CommandFormProps) {
  const [submission, setSubmission] = useState<Submission>({ kind: "idle" });
  const pending = submission.kind === "pending";

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (pending || !canSubmit) return;

    setSubmission({ kind: "pending" });
    try {
      const devices = await execute();
      setSubmission({ kind: "success", devices });
    } catch (error) {
      setSubmission({ kind: "error", message: getCommandError(error) });
    }
  }

  return (
    <form className={styles.form} onSubmit={submit}>
      {children}
      <button
        className={styles.button}
        type="submit"
        disabled={pending || !canSubmit}>
        {pending ? "Выполняется…" : submitLabel}
      </button>

      {submission.kind === "error" && (
        <p className={styles.error} role="alert">
          {submission.message}
        </p>
      )}

      {submission.kind === "success" && (
        <div className={styles.result} role="status">
          {submission.devices === undefined ? (
            <p>Команда отправлена.</p>
          ) : submission.devices.length === 0 ? (
            <p>Устройства не найдены.</p>
          ) : (
            <ul className={styles.devices}>
              {submission.devices.map((device) => (
                <li key={device.id}>{device.name}</li>
              ))}
            </ul>
          )}
        </div>
      )}
    </form>
  );
}
