import Field from "../common/Field.jsx";
import Button from "../common/Button.jsx";
export default function ChangePasswordForm({
  password,
  setPassword,
  change,
  busy,
}) {
  return (
    <form className="panel form" onSubmit={change}>
      <h2>Bảo mật tài khoản</h2>
      <Field
        label="Mật khẩu hiện tại"
        type="password"
        autoComplete="current-password"
        required
        value={password.currentPassword}
        onChange={(e) =>
          setPassword({ ...password, currentPassword: e.target.value })
        }
      />
      <Field
        label="Mật khẩu mới"
        type="password"
        autoComplete="new-password"
        minLength={8}
        maxLength={72}
        required
        value={password.newPassword}
        onChange={(e) =>
          setPassword({ ...password, newPassword: e.target.value })
        }
      />
      <Field
        label="Xác nhận mật khẩu mới"
        type="password"
        autoComplete="new-password"
        minLength={8}
        maxLength={72}
        required
        value={password.confirmPassword}
        onChange={(e) =>
          setPassword({ ...password, confirmPassword: e.target.value })
        }
      />
      <Button disabled={busy}>Đổi mật khẩu</Button>
      <small>Bạn sẽ đăng nhập lại sau khi đổi mật khẩu.</small>
    </form>
  );
}
