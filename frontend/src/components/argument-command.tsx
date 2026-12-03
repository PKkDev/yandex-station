import { useState } from "react";
import styles from "./command-form.module.scss";

function ArgumentCommand({ commandKey }: { commandKey: string }) {
  const [sayText, setSayText] = useState("Привет, привет");

  function onUpdateSayText(text: string) {
    setSayText(text);
  }

  function onSendCommand() {
    console.log(`command: ${commandKey}, text: ${sayText}`);
  }

  return (
    <div className={styles.form}>
      <label className={styles.field}>
        <span>
          {commandKey === "say" ? "Текст для озвучивания" : "Фраза для Алисы"}
        </span>
        <input
          className={styles.input}
          value={sayText}
          type="text"
          onChange={(e) => onUpdateSayText(e.target.value)}
        />
      </label>
      <button className={styles.button} type="button" onClick={onSendCommand}>
        Отправить
      </button>
    </div>
  );
}

export default ArgumentCommand;
