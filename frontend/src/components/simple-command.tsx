import styles from "./command-form.module.scss";

function SimpleCommand({ commandKey }: { commandKey: string }) {
  function onSendCommand() {
    console.log(`command: ${commandKey}`);
  }

  return (
    <div className={styles.form}>
      <button className={styles.button} type="button" onClick={onSendCommand}>
        Отправить
      </button>
    </div>
  );
}

export default SimpleCommand;
