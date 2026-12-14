import { Link, Navigate, useParams } from "react-router-dom";
import EmptyState from "../../components/common/EmptyState.jsx";
import Loading from "../../components/common/Loading.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import Stat from "../../components/common/Stat.jsx";
import Layout from "../../components/layout/Layout.jsx";
import AdminLayout from "../../components/layout/AdminLayout.jsx";
import { lifelineOptions } from "../../data/gameLifelines.js";
import { date, money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { isGameSessionId } from "../../routers/gamePaths.js";
import { outcomeLabel } from "./gameHistory.js";
import "./History.css";

export function HistoryAnswers({ answers }) {
  if (!answers.length) {
    return <EmptyState title="Ván này chưa có đáp án đã chốt" />;
  }
  return (
    <div className="panel history-table">
      <table aria-label="Câu trả lời đã chốt">
        <thead>
          <tr>
            <th scope="col">Kết quả</th>
            <th scope="col">Nội dung</th>
            <th scope="col">Đã chọn</th>
            <th scope="col">Đáp án đúng</th>
          </tr>
        </thead>
        <tbody>
          {answers.map((answer) => (
            <tr key={answer.playerAnswerId}>
              <th scope="row" className={answer.isCorrect ? "history-correct" : "history-wrong"}>
                Câu {answer.level} · {answer.isCorrect ? "Đúng" : "Sai"}
              </th>
              <td>{answer.content}</td>
              <td>{answer.chosenAnswerText ?? "-"}</td>
              <td>{answer.correctAnswer?.answerText ?? "-"}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export function UsedLifelines({ entries }) {
  const used = entries.filter(({ used }) => used).sort((a, b) => a.level - b.level);
  if (used.length === 0) return <p>Ván này chưa dùng quyền trợ giúp.</p>;

  return (
    <ul>
      {used.map(({ type, level }) => (
        <li key={type}>
          {lifelineOptions.find((option) => option.type === type)?.label ?? type} · Câu {level}
        </li>
      ))}
    </ul>
  );
}

function HistoryLifelines({ id }) {
  const { data, error, loading, reload } = useLoad("/game-sessions/" + id + "/lifelines");

  return (
    <section aria-labelledby="history-lifelines-title">
      <h2 id="history-lifelines-title">Quyền trợ giúp đã dùng</h2>
      {loading && <Loading />}
      <RetryNotice error={error} onRetry={reload} />
      {data && <UsedLifelines entries={data.data} />}
    </section>
  );
}

function HistoryDetail({ id, admin, backPath }) {
  const { data, error, loading, reload } = useLoad("/game-history/" + id);
  const detail = data?.data;
  const session = detail?.session;
  const PageLayout = admin ? AdminLayout : Layout;

  return (
    <PageLayout>
      <PageHeading title={"Chi tiết ván #" + id} />
      <div className="actions">
        <Link className="btn outline" to={backPath}>Về lịch sử</Link>
        {!admin && session?.status === "IN_PROGRESS" && (
          <Link className="btn" to={"/play/" + id}>Tiếp tục ván</Link>
        )}
      </div>
      {loading && <Loading />}
      <RetryNotice error={error} onRetry={reload} />
      {session && (
        <>
          <div className="stats history-stats">
            <Stat label="Trạng thái" value={outcomeLabel(session.status)} detail={date(session.startTime)} />
            <Stat label="Trả lời đúng" value={session.correctCount + " / 15"} />
            <Stat label="Tiền thưởng" value={money(session.totalMoney)} />
          </div>
          <h2>Các câu đã trả lời</h2>
          <HistoryAnswers answers={detail.answers ?? []} />
          {!admin && <HistoryLifelines id={id} />}
        </>
      )}
    </PageLayout>
  );
}

export default function HistoryDetailPage({ admin = false }) {
  const { id } = useParams();
  const backPath = admin ? "/admin/history" : "/history";
  if (!isGameSessionId(id)) return <Navigate to={backPath} replace />;
  return <HistoryDetail id={id} admin={admin} backPath={backPath} />;
}
