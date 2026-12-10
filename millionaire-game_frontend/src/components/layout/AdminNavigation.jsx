import { NavLink } from "react-router-dom";

export default function AdminNavigation() {
  return (
    <nav aria-label="Chức năng quản trị" className="actions">
      <NavLink className="btn outline small" to="/admin/users">
        Người dùng
      </NavLink>
      <NavLink className="btn outline small" to="/admin/questions">
        Câu hỏi
      </NavLink>
      <NavLink className="btn outline small" to="/admin/prizes">
        Mốc thưởng
      </NavLink>
    </nav>
  );
}
