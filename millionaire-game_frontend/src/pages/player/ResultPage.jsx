import { Link, Navigate, useLocation, useParams } from "react-router-dom";
import Loading from "../../components/common/Loading.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { isGameSessionId } from "../../routers/gamePaths.js";
import "./Gameplay.css";

const reasons = {
  COMPLETED: "Hoàn thành 15 câu hỏi",
  TIMEOUT: "Hết thời gian trả lời",
  WRONG_ANSWER: "Trả lời sai",
  PLAYER_STOP: "Dừng chơi",
};

function GameResult({ id }) {
  const { state } = useLocation();
  const { data, error, loading } = useLoad("/game-sessions/" + id + "/result");
  const session = data?.data;

  return (
    <Layout>
      <PageHeading title="Kết quả ván chơi" />
      <Notice>{error}</Notice>
      {loading && <Loading />}
      {session && (
        <section className="panel result">
          <span className="eyebrow">
            {session.endReason === "COMPLETED" ? "CHINH PHỤC THÀNH CÔNG" : "PHIÊN CHƠI ĐÃ KẾT THÚC"}
          </span>
          <h2>{session.endReason === "COMPLETED" ? "Bạn là triệu phú!" : "Cảm ơn bạn đã thử sức!"}</h2>
          <strong className="big-money">{money(session.totalMoney)}</strong>
          <p>Trả lời đúng {session.correctCount} / 15 câu · {reasons[session.endReason] ?? "Đã kết thúc"}</p>
          {session.endReason === "WRONG_ANSWER" && state?.explanation && (
            <p>{state.explanation}</p>
          )}
          <div className="actions">
            <Link className="btn" to="/lobby">Về sảnh</Link>
            <Link className="btn outline" to={"/history/" + id}>Xem lại câu trả lời</Link>
          </div>
        </section>
      )}
      {error && <Link className="btn outline" to="/lobby">Về sảnh</Link>}
    </Layout>
  );
}

export default function ResultPage() {
  const { id } = useParams();
  if (!isGameSessionId(id)) return <Navigate to="/lobby" replace />;
  return <GameResult id={id} />;
}
