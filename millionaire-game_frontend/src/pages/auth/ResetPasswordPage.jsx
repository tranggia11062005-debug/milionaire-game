import { useState } from "react";
import { api } from "../../lib/api";
import { useSearchParams } from "react-router-dom";
import AuthLayout from "../../components/layout/AuthLayout";
import ResetPasswordForm from "../../components/auth/ResetPasswordForm";
import useFormSubmission, {
  passwordConfirmationError,
} from "../../hooks/useFormSubmission.js";
export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const [values, setValues] = useState({});
  const { error, success, busy, submit } = useFormSubmission();
  function resetPassword(event) {
    return submit(
      event,
      async () => {
        await api.post("/auth/reset-password", {
          token: params.get("token"),
          password: values.password,
        });
        return "Đặt lại mật khẩu thành công. Vui lòng đăng nhập.";
      },
      passwordConfirmationError(values.password, values.confirm),
    );
  }
  return (
    <AuthLayout>
      <ResetPasswordForm
        values={values}
        setValues={setValues}
        error={error}
        success={success}
        busy={busy}
        onSubmit={resetPassword}
      />
    </AuthLayout>
  );
}
