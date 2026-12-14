import { useState } from "react";
import AdminLayout from "../../components/layout/AdminLayout.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Field from "../../components/common/Field.jsx";
import EmptyState from "../../components/common/EmptyState.jsx";
import Loading from "../../components/common/Loading.jsx";
import Notice from "../../components/common/Notice.jsx";
import UserTable from "../../components/admin/users/UserTable.jsx";
import UserEditForm from "../../components/admin/users/UserEditForm.jsx";
import UserRoleDialog from "../../components/admin/users/UserRoleDialog.jsx";
import { useAuth } from "../../context/auth";
import { api } from "../../lib/api";
import useFormSubmission from "../../hooks/useFormSubmission.js";
import { useLoad } from "../../lib/useLoad";
import "./UsersPage.css";

export default function UsersPage() {
  const { user, setUser } = useAuth();
  const [filters, setFilters] = useState({ search: "", role: "", status: "" });
  const [page, setPage] = useState(0);
  const [edit, setEdit] = useState(null);
  const [roleAccount, setRoleAccount] = useState(null);
  const { error: problem, success, busy, submit, run, clearFeedback, clearError } =
    useFormSubmission({ keepSuccess: true });
  const params = new URLSearchParams({ page, ...filters });
  if (!filters.status) params.delete("status");
  const { data, error, loading, reload } = useLoad("/users?" + params);
  const userPage = data?.data;

  function filter(event) {
    const { name, value } = event.target;
    setFilters((current) => ({ ...current, [name]: value }));
    setPage(0);
  }

  function startEdit(account) {
    setEdit({ ...account, phone: account.phone ?? "" });
    clearFeedback();
  }

  function saveUser(event) {
    return submit(event, async () => {
      const { data } = await api.put("/users/" + edit.userId, {
        fullName: edit.fullName,
        email: edit.email,
        phone: edit.phone,
        status: edit.status,
      });
      if (data.data.userId === user.userId) setUser(data.data);
      setEdit(null);
      setPage(0);
      reload();
      return data.message;
    });
  }

  function changeStatus(account) {
    const action = account.status ? "Khóa" : "Mở khóa";
    if (!window.confirm(action + " tài khoản " + account.username + "?")) return;

    clearFeedback();
    return run(async () => {
      const { data } = await api.patch("/users/" + account.userId + "/status", {
        status: !account.status,
      });
      setPage(0);
      reload();
      return data.message;
    });
  }

  function saveRole(role) {
    return run(async () => {
      const { data } = await api.patch("/users/" + roleAccount.userId + "/role", { role });
      setRoleAccount(null);
      setPage(0);
      reload();
      return data.message;
    });
  }

  return (
    <AdminLayout>
      <PageHeading title="Quản lý người dùng" />
      {edit && (
        <UserEditForm
          edit={edit}
          setEdit={setEdit}
          onSubmit={saveUser}
          onCancel={() => {
            setEdit(null);
            clearError();
          }}
          busy={busy}
          problem={problem}
        />
      )}
      {roleAccount && (
        <UserRoleDialog
          account={roleAccount}
          onSubmit={saveRole}
          onClose={() => {
            setRoleAccount(null);
            clearError();
          }}
          busy={busy}
          problem={problem}
        />
      )}
      <div className="user-filters">
        <Field
          label="Tìm người dùng"
          name="search"
          placeholder="Tên, tài khoản hoặc email"
          value={filters.search}
          maxLength={100}
          onChange={filter}
        />
        <label className="field">
          <span>Vai trò</span>
          <select name="role" value={filters.role} onChange={filter}>
            <option value="">Tất cả</option>
            <option value="ADMIN">Quản trị viên</option>
            <option value="PLAYER">Người chơi</option>
          </select>
        </label>
        <label className="field">
          <span>Trạng thái</span>
          <select name="status" value={filters.status} onChange={filter}>
            <option value="">Tất cả</option>
            <option value="true">Hoạt động</option>
            <option value="false">Đã khóa</option>
          </select>
        </label>
      </div>
      <Notice>{error}</Notice>
      {!edit && !roleAccount && <Notice>{problem}</Notice>}
      <Notice type="success">{success}</Notice>
      {loading && <Loading />}
      {userPage?.users.length === 0 && (
        <EmptyState title="Không tìm thấy người dùng">
          Thử một từ khóa hoặc bộ lọc khác.
        </EmptyState>
      )}
      {userPage?.users.length > 0 && (
        <UserTable
          data={userPage}
          onPageChange={setPage}
          onEdit={startEdit}
          onStatusChange={changeStatus}
          onRoleChange={(account) => {
            clearFeedback();
            setRoleAccount(account);
          }}
          currentUserId={user.userId}
          busy={busy || Boolean(edit) || Boolean(roleAccount)}
        />
      )}
    </AdminLayout>
  );
}
