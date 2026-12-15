import { NavLink } from "react-router-dom";
import Layout from "./Layout.jsx";
import "./AdminLayout.css";

export default function AdminLayout({ children }) {
  return (
    <Layout>
      <div className="admin-layout">
        <nav aria-label="Chức năng quản trị" className="panel sidebar">
          <span className="eyebrow">QUẢN TRỊ</span>
          <NavLink to="/admin" end>
            Tổng quan
          </NavLink>
          <NavLink to="/admin/questions">Câu hỏi & đáp án</NavLink>

          <NavLink to="/admin/import">Import Excel</NavLink>
          <NavLink to="/admin/users">Người chơi</NavLink>
          <NavLink to="/admin/history">Lịch sử chơi</NavLink>
          <NavLink to="/admin/prizes">Mốc tiền thưởng</NavLink>
        </nav>
        <div className="admin-content">{children}</div>
      </div>
    </Layout>
  );
}
