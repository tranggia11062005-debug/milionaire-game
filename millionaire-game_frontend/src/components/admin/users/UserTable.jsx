import Button from "../../common/Button.jsx";
import Pagination from "../../common/Pagination.jsx";

export default function UserTable({
  data,
  onPageChange,
  onEdit,
  onStatusChange,
  onRoleChange,
  currentUserId,
  busy,
}) {
  return (
    <div className="panel user-results">
      <div className="user-table">
        <table aria-label="Danh sách người dùng">
          <thead>
            <tr>
              <th scope="col">Tài khoản</th>
              <th scope="col">Họ tên / email</th>
              <th scope="col">Vai trò</th>
              <th scope="col">Trạng thái</th>
              <th scope="col">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {data.users.map((account) => (
              <tr key={account.userId}>
                <td>{account.username}</td>
                <td>
                  {account.fullName}
                  <small>{account.email}</small>
                </td>
                <td>{account.role}</td>
                <td>{account.status ? "Hoạt động" : "Đã khóa"}</td>
                <td>
                  <div className="actions">
                    <Button
                      variant="outline small"
                      disabled={busy}
                      onClick={() => onEdit(account)}
                    >
                      Sửa
                    </Button>
                    {account.role !== "ADMIN" && (
                      <Button
                        variant="outline small"
                        disabled={busy}
                        onClick={() => onStatusChange(account)}
                      >
                        {account.status ? "Khóa" : "Mở khóa"}
                      </Button>
                    )}
                    {onRoleChange && account.userId !== currentUserId && (
                      <Button
                        type="button"
                        variant="outline small"
                        disabled={busy}
                        onClick={() => onRoleChange(account)}
                      >
                        Đổi vai trò
                      </Button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {data.totalPages > 1 && (
        <Pagination
          page={data.page}
          total={data.totalPages}
          onChange={onPageChange}
        />
      )}
    </div>
  );
}
