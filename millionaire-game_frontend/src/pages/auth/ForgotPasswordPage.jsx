import { useState } from "react";
import { api } from "../../lib/api";
import AuthLayout from "../../components/layout/AuthLayout";
import ForgotPasswordForm from "../../components/auth/ForgotPasswordForm";
import useFormSubmission from "../../hooks/useFormSubmission.js";
export default function ForgotPasswordPage() {
  const [values, setValues] = useState({});
  const { error, success, busy, submit } = useFormSubmission();
  function requestReset(event) {
    return submit(event, async () => {
      const { data } = await api.post("/auth/forgot-password", {
        email: values.email,
      });
      return data.message;
    });
  }
  return (
    <AuthLayout>
      <ForgotPasswordForm
        values={values}
        setValues={setValues}
        error={error}
        success={success}
        busy={busy}
        onSubmit={requestReset}
      />
    </AuthLayout>
  );
}
