import Button from "../../common/Button.jsx";
import Field from "../../common/Field.jsx";
import Notice from "../../common/Notice.jsx";

export default function UserEditForm({
  edit,
  setEdit,
  onSubmit,
  onCancel,
  busy,
  problem,
}) {
  return (
    <form className="panel form user-edit" onSubmit={onSubmit}>
      <h2>Sửa thông tin @{edit.username}</h2>
      <Notice>{problem}</Notice>
      {[
        ["fullName", "Họ và tên", "text", 100],
        ["email", "Email", "email", 100],
        ["phone", "Điện thoại", "tel", 12],
      ].map(([name, label, type, maxLength]) => (
        <Field
          key={name}
          label={label}
          type={type}
          required={name !== "phone"}
          value={edit[name]}
          maxLength={maxLength}
          disabled={busy}
          onChange={(event) => setEdit({ ...edit, [name]: event.target.value })}
        />
      ))}
      <div className="actions">
        <Button disabled={busy}>Lưu thông tin</Button>
        <Button
          type="button"
          variant="outline"
          disabled={busy}
          onClick={onCancel}
        >
          Hủy
        </Button>
      </div>
    </form>
  );
}
