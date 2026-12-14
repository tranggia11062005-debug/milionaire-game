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
      const destination =
        user.role === "ADMIN" && state?.from !== "/profile"
          ? "/admin/users"
          : user.role === "PLAYER" && isPlayerReturnPath(state?.from)
            ? state.from
            : "/profile";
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
