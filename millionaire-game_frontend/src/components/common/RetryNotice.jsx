import Button from "./Button.jsx";
import Notice from "./Notice.jsx";

export default function RetryNotice({ error, onRetry }) {
  if (!error) return null;
  return (
    <>
      <Notice>{error}</Notice>
      <Button type="button" onClick={onRetry}>Tải lại</Button>
    </>
  );
}
