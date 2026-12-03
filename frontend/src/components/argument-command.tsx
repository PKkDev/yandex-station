import { useState } from "react";

function ArgumentCommand({ commandKey }: { commandKey: string }) {
  const [sayText, setSayText] = useState("Привет, привет");

  function onUpdateSayText(text: string) {
    setSayText(text);
  }

  function onSendCommand() {
    console.log(`command: ${commandKey}, text: ${sayText}`);
  }

  return (
    <>
      <input
        value={sayText}
        type="text"
        onChange={(e) => onUpdateSayText(e.target.value)}
      ></input>

      <button onClick={onSendCommand}>Отправить</button>
    </>
  );
}

export default ArgumentCommand;
