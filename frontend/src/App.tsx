import "./App.css";

import { useState } from "react";
import ArgumentCommand from "./components/argument-command";
import SimpleCommand from "./components/simple-command";
import type { YaCommand } from "./models/ya-command";

function App() {
  console.log("Render App");

  // prettier-ignore
  const commands: YaCommand[] = [
    { title: "Устройства", key: "devices", component: null },
    { title: "Повтори", key: "say", component: <ArgumentCommand key="say" commandKey="say"/> },
    { title: "Команда", key: "cmd", component: <ArgumentCommand key="cmd" commandKey="cmd"/> },
    { title: "Громкость", key: "volume", component: null },
    { title: "Запуск", key: "play", component: <SimpleCommand key="play" commandKey="play" /> },
    { title: "Стоп", key: "stop", component: <SimpleCommand key="stop" commandKey="stop" /> },
    { title: "Дальше", key: "next", component: <SimpleCommand key="next" commandKey="next" /> },
    { title: "Назад", key: "prev", component: <SimpleCommand key="prev" commandKey="prev" /> },
    { title: "Статус", key: "status", component: null },
  ];

  const [commandKey, setCommandKey] = useState<string | undefined>("say");

  const viewComponent = commands.find((x) => x.key == commandKey)?.component;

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

      {!!commandKey && viewComponent}
    </>
  );
}

export default App;
