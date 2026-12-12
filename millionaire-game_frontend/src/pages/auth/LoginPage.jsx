import { useState } from "react";
import { message } from "../../lib/api";
import { useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/auth";
import AuthLayout from "../../components/layout/AuthLayout";
import LoginForm from "../../components/auth/LoginForm";
export default function LoginPage() {
  const { login } = useAuth();
  const go = useNavigate();
  const { state } = useLocation();
  const [values, setValues] = useState({ remember: false });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(
    state?.passwordChanged ? "Đã đổi mật khẩu. Hãy đăng nhập lại." : "",
  );
  const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    setBusy(true);
    try {
      const user = await login(values);
      const playerPath = state?.from === "/lobby" || state?.from === "/history" ||
        /^\/(play|result|history)\/[1-9]\d*$/.test(state?.from ?? "");
      const destination =
        user.role === "ADMIN" && state?.from !== "/profile"
          ? "/admin/users"
          : user.role === "PLAYER" && playerPath
            ? state.from
            : "/profile";
      go(destination, { replace: true });
    } catch (e) {
      setError(message(e));
    } finally {
      setBusy(false);
    }
  }
  return (
    <AuthLayout>
      <LoginForm
        values={values}
        setValues={setValues}
        error={error}
        success={success}
        busy={busy}
        onSubmit={submit}
      />
    </AuthLayout>
  );
}
