import { useState } from "react";
import { Link } from "react-router-dom";
import ReportDates from "../../components/admin/reports/ReportDates.jsx";
import { reportDates } from "../../components/admin/reports/reportDates.js";
import EmptyState from "../../components/common/EmptyState.jsx";
import Field from "../../components/common/Field.jsx";
import Loading from "../../components/common/Loading.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Pagination from "../../components/common/Pagination.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import AdminLayout from "../../components/layout/AdminLayout.jsx";
import { date, money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { outcomeLabel } from "../player/gameHistory.js";
import "./AdminReports.css";

const statuses = ["IN_PROGRESS", "WIN", "LOSE", "STOP"];

export default function AdminHistoryPage() {
  const [filters, setFilters] = useState({ search: "", status: "", from: "", to: "" });
  const [page, setPage] = useState(0);
  const params = new URLSearchParams({ page, size: 20, search: filters.search, status: filters.status, ...reportDates(filters) });
  const { data, error, loading, reload } = useLoad("/admin/game-history?" + params);
  const history = data?.data;

  function filter(name, value) {
    setFilters((previous) => ({ ...previous, [name]: value }));
    setPage(0);
  }

  return (
    <AdminLayout>
      <PageHeading title="Lịch sử phiên chơi" />
      <div className="report-filters">
        <Field label="Tìm người chơi" value={filters.search} onChange={(event) => filter("search", event.target.value)} />
        <label className="field">
          <span>Trạng thái</span>
          <select value={filters.status} onChange={(event) => filter("status", event.target.value)}>
            <option value="">Tất cả trạng thái</option>
            {statuses.map((status) => <option key={status} value={status}>{outcomeLabel(status)}</option>)}
          </select>
        </label>
        <ReportDates from={filters.from} to={filters.to} onChange={filter} />
      </div>
      {loading && <Loading />}
      <RetryNotice error={error} onRetry={reload} />
      {history?.content.length === 0 && <EmptyState title="Không tìm thấy phiên chơi" />}
      {history?.content.length > 0 && (
        <div className="panel report-table">
          <table aria-label="Lịch sử phiên chơi toàn hệ thống">
            <thead>
              <tr>
                <th scope="col">Phiên</th>
                <th scope="col">Người chơi</th>
                <th scope="col">Bắt đầu</th>
                <th scope="col">Câu đúng</th>
                <th scope="col">Tiền thưởng</th>
                <th scope="col">Trạng thái</th>
                <th scope="col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {history.content.map((session) => (
                <tr key={session.sessionId}>
                  <td>#{session.sessionId}</td>
                  <td>{session.username}</td>
                  <td>{date(session.startTime)}</td>
                  <td>{session.correctCount}</td>
                  <td>{money(session.totalMoney)}</td>
                  <td>{outcomeLabel(session.status)}</td>
                  <td><Link to={String(session.sessionId)}>Chi tiết</Link></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {history && (history.totalPages > 1 || page > 0) && (
        <Pagination page={history.number} total={history.totalPages} onChange={setPage} />
      )}
    </AdminLayout>
  );
}
