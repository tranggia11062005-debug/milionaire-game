import { Link, useSearchParams } from "react-router-dom";
import EmptyState from "../../components/common/EmptyState.jsx";
import Loading from "../../components/common/Loading.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Pagination from "../../components/common/Pagination.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { date, money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { outcomeLabel } from "./gameHistory.js";
import "./History.css";

const pageSize = 10;

export function HistoryList({ sessions }) {
  return (
    <ul className="history-list" aria-label="Danh sách ván chơi">
      {sessions.map((session) => (
        <li key={session.sessionId} className="panel history-row">
          <div>
            <strong>Ván #{session.sessionId}</strong>
            <span>{date(session.startTime)}</span>
          </div>
          <div>
            <strong>{outcomeLabel(session.status)}</strong>
            <span>Đúng {session.correctCount}/15 câu</span>
          </div>
          <strong>{money(session.totalMoney)}</strong>
          <Link
            className="btn outline small"
            to={String(session.sessionId)}
            aria-label={"Xem chi tiết ván " + session.sessionId}
          >
            Xem chi tiết
          </Link>
        </li>
      ))}
    </ul>
  );
}

export default function HistoryPage() {
  const [params, setParams] = useSearchParams();
  const requested = Number(params.get("page") ?? 1);
  const page = Number.isInteger(requested) && requested > 0 &&
    (requested - 1) * pageSize <= 2147483647 ? requested - 1 : 0;
  const { data, error, loading, reload } = useLoad(
    `/game-history?page=${page}&size=${pageSize}`,
  );
  const history = data?.data;
  const sessions = history?.content ?? [];
  const changePage = (index) => setParams(index === 0 ? {} : { page: index + 1 });

  return (
    <Layout>
      <PageHeading title="Lịch sử chơi" />
      {loading && <Loading />}
      <RetryNotice error={error} onRetry={reload} />
      {history?.totalElements === 0 && (
        <EmptyState title="Bạn chưa có ván chơi nào">
          <Link className="btn" to="/lobby">Vào sảnh chơi</Link>
        </EmptyState>
      )}
      {history?.totalElements > 0 && (
        <>
          {sessions.length > 0 ? <HistoryList sessions={sessions} /> : (
            <EmptyState title="Trang này chưa có ván chơi">
              <Link to="/history">Về trang đầu</Link>
            </EmptyState>
          )}
          {sessions.length > 0 && history.totalPages > 1 && (
            <div className="history-pagination">
              <Pagination page={history.number} total={history.totalPages} onChange={changePage} />
            </div>
          )}
        </>
      )}
    </Layout>
  );
}
