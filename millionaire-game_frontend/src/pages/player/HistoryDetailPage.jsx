import { Link, Navigate, useParams } from "react-router-dom";
import Button from "../../components/common/Button.jsx";
import EmptyState from "../../components/common/EmptyState.jsx";
import Loading from "../../components/common/Loading.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { date, money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { outcomeLabel } from "./gameHistory.js";
import "./History.css";

export function HistoryAnswers({ answers }) {
  if (!answers.length) {
    return <EmptyState title="Ván này chưa có đáp án đã chốt" />;
  }
  return (
    <ol className="history-list" aria-label="Câu trả lời đã chốt">
      {answers.map((answer) => (
        <li key={answer.playerAnswerId} className="panel history-answer">
          <p className={answer.isCorrect ? "history-correct" : "history-wrong"}>
            Câu {answer.level} · {answer.isCorrect ? "Đúng" : "Sai"}
          </p>
          <h3>{answer.content}</h3>
          <dl>
            <dt>Bạn đã chọn</dt>
            <dd>{answer.chosenAnswerText ?? "—"}</dd>
            <dt>Đáp án đúng</dt>
            <dd>{answer.correctAnswer?.answerText ?? "—"}</dd>
          </dl>
        </li>
      ))}
    </ol>
  );
}

function HistoryDetail({ id }) {
  const { data, error, loading, reload } = useLoad("/game-history/" + id);
  const detail = data?.data;
  const session = detail?.session;

  return (
    <Layout>
      <PageHeading title={"Chi tiết ván #" + id} />
      <div className="actions">
        <Link className="btn outline" to="/history">Về lịch sử</Link>
        {session?.status === "IN_PROGRESS" && (
          <Link className="btn" to={"/play/" + id}>Tiếp tục ván</Link>
        )}
      </div>
      {loading && <Loading />}
      {error && (
        <>
          <Notice>{error}</Notice>
          <Button type="button" onClick={reload}>Tải lại</Button>
        </>
      )}
      {session && (
        <>
          <dl className="panel history-summary">
            <div><dt>Trạng thái</dt><dd>{outcomeLabel(session.status)}</dd></div>
            <div><dt>Bắt đầu</dt><dd>{date(session.startTime)}</dd></div>
            <div><dt>Trả lời đúng</dt><dd>{session.correctCount}/15</dd></div>
            <div><dt>Tiền thưởng</dt><dd>{money(session.totalMoney)}</dd></div>
          </dl>
          <h2>Các câu đã trả lời</h2>
          <HistoryAnswers answers={detail.answers ?? []} />
        </>
      )}
    </Layout>
  );
}

export default function HistoryDetailPage() {
  const { id } = useParams();
  if (!/^[1-9]\d*$/.test(id ?? "")) return <Navigate to="/history" replace />;
  return <HistoryDetail id={id} />;
}
