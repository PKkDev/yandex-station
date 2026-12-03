function SimpleCommand({ commandKey }: { commandKey: string }) {
  function onSendCommand() {
    console.log(`command: ${commandKey}`);
  }

  return (
    <>
      <button onClick={onSendCommand}>Отправить</button>
    </>
  );
}

export default SimpleCommand;
