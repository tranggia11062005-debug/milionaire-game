import { useState } from "react";
import { message } from "../lib/api.js";

export default function useFormSubmission({ initialSuccess = "", keepSuccess = false } = {}) {
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(initialSuccess);
  const [busy, setBusy] = useState(false);

  async function run(action, validationError = "") {
    setError(validationError);
    if (!keepSuccess) setSuccess("");
    if (validationError) return;

    setBusy(true);
    try {
      setSuccess((await action()) ?? "");
    } catch (requestError) {
      setError(message(requestError));
    } finally {
      setBusy(false);
    }
  }

  function submit(event, action, validationError) {
    event.preventDefault();
    return run(action, validationError);
  }

  function clearFeedback() {
    setError("");
    setSuccess("");
  }

  function clearError() {
    setError("");
  }

  return { error, success, busy, submit, run, clearFeedback, clearError };
}

export function passwordConfirmationError(password, confirmation) {
  return password === confirmation ? "" : "Mật khẩu xác nhận chưa khớp.";
}
