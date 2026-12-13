import { useState } from "react";
import styles from "./App.module.scss";
import ArgumentCommand from "./components/argument-command";
import SimpleCommand from "./components/simple-command";
import type { YaCommand } from "./models/ya-command";

function App() {
  const commands: YaCommand[] = [
    { title: "Устройства", key: "devices", component: SimpleCommand },
    { title: "Повтори", key: "say", component: ArgumentCommand },
    { title: "Команда", key: "cmd", component: ArgumentCommand },
    { title: "Громкость", key: "volume", component: ArgumentCommand },
    { title: "Запуск", key: "play", component: SimpleCommand },
    { title: "Стоп", key: "stop", component: SimpleCommand },
    { title: "Дальше", key: "next", component: SimpleCommand },
    { title: "Назад", key: "prev", component: SimpleCommand },
    { title: "Статус", key: "status", component: SimpleCommand },
  ];

  const [commandKey, setCommandKey] = useState("say");
  const selected = commands.find((command) => command.key === commandKey);
  const ViewComponent = selected?.component;

  return (
    <main className={styles.page}>
      <div className={styles.panel}>
        <label className={styles.label} htmlFor="station-command">
          Команда станции
        </label>
        <div className={styles.selectField}>
          <select
            id="station-command"
            className={styles.select}
            value={commandKey}
            onChange={(event) => setCommandKey(event.currentTarget.value)}>
            {commands.map((command) => (
              <option value={command.key} key={command.key}>
                {command.title}
              </option>
            ))}
          </select>
        </div>

        {selected && ViewComponent && (
          <ViewComponent key={selected.key} commandKey={selected.key} />
        )}
      </div>
    </main>
  );
}

export default App;
