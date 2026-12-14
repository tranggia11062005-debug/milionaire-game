import { useState } from "react";
import ReportDates from "../../components/admin/reports/ReportDates.jsx";
import { reportDates } from "../../components/admin/reports/reportDates.js";
import Button from "../../components/common/Button.jsx";
import Loading from "../../components/common/Loading.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import Stat from "../../components/common/Stat.jsx";
import AdminLayout from "../../components/layout/AdminLayout.jsx";
import { money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { outcomeLabel } from "../player/gameHistory.js";
import "./AdminReports.css";

export default function DashboardPage() {
  const [dates, setDates] = useState({ from: "", to: "" });
  const params = new URLSearchParams(reportDates(dates));
  const { data, loading, error, reload } = useLoad("/admin/statistics?" + params);
  const statistics = data?.data;

  return (
    <AdminLayout>
      <PageHeading title="Tổng quan hệ thống" description="Theo dõi người chơi, nội dung và kết quả phiên chơi." />
      <div className="report-filters">
        <ReportDates {...dates} onChange={(name, value) => setDates((previous) => ({ ...previous, [name]: value }))} />
        <Button type="button" variant="outline" onClick={() => setDates({ from: "", to: "" })}>
          Tất cả thời gian
        </Button>
      </div>
      {loading && <Loading />}
      <RetryNotice error={error} onRetry={reload} />
      {statistics && (
        <>
          <div className="stats report-stats">
            <Stat label="Người dùng" value={statistics.totalUsers} />
            <Stat label="Câu hỏi đang bật" value={statistics.totalQuestions} />
            <Stat label="Phiên chơi" value={statistics.totalSessions} />
            <Stat
              label="Tỉ lệ trả lời đúng"
              value={statistics.correctRate + "%"}
              detail={statistics.correctAnswers + " / " + statistics.totalAnswers + " câu"}
            />
          </div>
          <section className="panel report-breakdown">
            <h2>Trạng thái phiên chơi</h2>
            {Object.entries(statistics.statuses).map(([status, count]) => (
              <div className="report-metric" key={status}>
                <span>{outcomeLabel(status)}</span>
                <progress aria-label={outcomeLabel(status)} value={count} max={statistics.totalSessions || 1} />
                <strong>{count}</strong>
              </div>
            ))}
            <p>Tiền thưởng cao nhất: <strong>{money(statistics.highestPrize)}</strong></p>
          </section>
        </>
      )}
    </AdminLayout>
  );
}
