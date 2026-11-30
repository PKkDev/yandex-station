import { useState } from "react";
import "./App.css";

function App() {
  console.log("Render App");

  const [sayText, setSayText] = useState("Привет, привет");

  function onSendCommand() {
    console.log(sayText);
  }

  function onUpdateSayText(text: string) {
    setSayText(text);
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

export default App;
