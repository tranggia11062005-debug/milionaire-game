import { useState } from "react";
import Button from "../../common/Button.jsx";
import Loading from "../../common/Loading.jsx";
import Modal from "../../common/Modal.jsx";
import Notice from "../../common/Notice.jsx";
import RetryNotice from "../../common/RetryNotice.jsx";
import { useLoad } from "../../../lib/useLoad.js";

const roleLabels = { ADMIN: "Quản trị viên", PLAYER: "Người chơi" };

export default function UserRoleDialog({ account, onSubmit, onClose, busy, problem }) {
  const [selection, setSelection] = useState("");
  const roles = useLoad("/roles");
  const choices = roles.data?.data?.filter(({ roleName }) => roleName !== account.role && Object.hasOwn(roleLabels, roleName)) ?? [];
  const canSubmit = !busy && choices.some(({ roleName }) => roleName === selection);

  return (
    <Modal title={"Đổi vai trò cho " + account.username} busy={busy} onClose={onClose}>
      <p>Vai trò hiện tại: <strong>{roleLabels[account.role] ?? account.role}</strong></p>
      <Notice>{problem}</Notice>
      {roles.loading && <Loading />}
      <RetryNotice error={roles.error} onRetry={roles.reload} />
      {roles.data && choices.length === 0 && <p>Hiện chưa có vai trò khác để chọn.</p>}
      {choices.length > 0 && (
        <form onSubmit={(event) => {
          event.preventDefault();
          if (canSubmit) onSubmit(selection);
        }}>
          <label className="field">
            <span>Vai trò mới</span>
            <select value={selection} onChange={(event) => setSelection(event.target.value)} disabled={busy} required>
              <option value="">Chọn vai trò</option>
              {choices.map(({ roleName }) => <option key={roleName} value={roleName}>{roleLabels[roleName]}</option>)}
            </select>
          </label>
          <Button type="submit" disabled={!canSubmit}>Xác nhận đổi vai trò</Button>
        </form>
      )}
    </Modal>
  );
}
