import "./App.css";

import { useState } from "react";
import ArgumentCommand from "./components/argument-command";
import SimpleCommand from "./components/simple-command";
import type { YaCommand } from "./models/ya-command";

function App() {
  console.log("Render App");

  // prettier-ignore
  const commands: YaCommand[] = [
    { title: "Устройства", key: "devices", component: SimpleCommand },
    { title: "Повтори", key: "say", component: ArgumentCommand },
    { title: "Команда", key: "cmd", component: ArgumentCommand },
    { title: "Громкость", key: "volume", component: SimpleCommand },
    { title: "Запуск", key: "play", component: SimpleCommand },
    { title: "Стоп", key: "stop", component: SimpleCommand },
    { title: "Дальше", key: "next", component: SimpleCommand },
    { title: "Назад", key: "prev", component: SimpleCommand },
    { title: "Статус", key: "status", component: SimpleCommand },
  ];

  const [commandKey, setCommandKey] = useState<string | undefined>("say");

  const ViewComponent = commands.find((x) => x.key == commandKey)?.component;

  function onSetCommandKey(key: string): void {
    setCommandKey(key);
  }

  return (
    <>
      <select
        value={commandKey}
        onChange={(event) => onSetCommandKey(event.currentTarget.value)}
      >
        {commands.map((command) => (
          <option value={command.key} key={command.key}>
            {command.title}
          </option>
        ))}
      </select>

      {!!commandKey && !!ViewComponent && (
        <ViewComponent key={commandKey} commandKey={commandKey} />
      )}
    </>
  );
}

export default App;
