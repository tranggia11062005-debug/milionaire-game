import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/auth";
import AuthLayout from "../../components/layout/AuthLayout";
import LoginForm from "../../components/auth/LoginForm";
import useFormSubmission from "../../hooks/useFormSubmission.js";
import { isPlayerReturnPath } from "../../routers/gamePaths.js";
export default function LoginPage() {
  const { login } = useAuth();
  const go = useNavigate();
  const { state } = useLocation();
  const [values, setValues] = useState({ remember: false });
  const { error, success, busy, submit } = useFormSubmission({
    initialSuccess: state?.passwordChanged ? "Đã đổi mật khẩu. Hãy đăng nhập lại." : "",
  });
  function signIn(event) {
    return submit(event, async () => {
      const user = await login(values);
      const from = state?.from;
      let destination = user.role === "ADMIN" ? "/admin" : "/profile";
      if (from === "/rankings" || from === "/profile" || (user.role === "PLAYER" && isPlayerReturnPath(from))) {
        destination = from;
      }
      go(destination, { replace: true });
    });
  }
  return (
    <AuthLayout>
      <LoginForm
        values={values}
        setValues={setValues}
        error={error}
        success={success}
        busy={busy}
        onSubmit={signIn}
      />
    </AuthLayout>
  );
}
