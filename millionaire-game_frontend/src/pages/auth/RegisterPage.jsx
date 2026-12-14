import { useState } from "react";
import { api } from "../../lib/api";
import AuthLayout from "../../components/layout/AuthLayout";
import RegisterForm from "../../components/auth/RegisterForm";
import useFormSubmission, {
  passwordConfirmationError,
} from "../../hooks/useFormSubmission.js";
export default function RegisterPage() {
  const [values, setValues] = useState({});
  const { error, success, busy, submit } = useFormSubmission();
  function register(event) {
    return submit(
      event,
      async () => {
        await api.post("/auth/register", values);
        return "Đăng ký thành công. Bạn có thể đăng nhập ngay.";
      },
      passwordConfirmationError(values.password, values.confirm),
    );
  }
  return (
    <AuthLayout>
      <RegisterForm
        values={values}
        setValues={setValues}
        error={error}
        success={success}
        busy={busy}
        onSubmit={register}
      />
    </AuthLayout>
  );
}
