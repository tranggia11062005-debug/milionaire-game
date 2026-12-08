import Field from "../common/Field.jsx";
import Button from "../common/Button.jsx";
export default function ProfileForm({ values, setValues, save, busy }) {
  return (
    <form className="panel form" onSubmit={save}>
      <h2>Thông tin cá nhân</h2>
      {[
        ["fullName", "Họ và tên", "text", 100],
        ["email", "Email", "email", 100],
        ["phone", "Số điện thoại", "tel", 12],
      ].map(([name, label, type, maxLength]) => (
        <Field
          key={name}
          label={label}
          type={type}
          maxLength={maxLength}
          value={values[name]}
          required={name !== "phone"}
          onChange={(e) => setValues({ ...values, [name]: e.target.value })}
        />
      ))}
      <Button disabled={busy}>Lưu thay đổi</Button>
    </form>
  );
}
