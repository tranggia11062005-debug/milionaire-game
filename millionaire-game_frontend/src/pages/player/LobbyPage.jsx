import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Button from "../../components/common/Button.jsx";
import Loading from "../../components/common/Loading.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import Stat from "../../components/common/Stat.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { api, message, money } from "../../lib/api.js";
import { useAuth } from "../../context/auth.js";
import { useLoad } from "../../lib/useLoad.js";
import { summarizeHistory } from "./gameHistory.js";
import "./Gameplay.css";

const historyUrl = "/game-history?size=100&page=";

function LobbyStats({ history }) {
  const [version, setVersion] = useState(0);
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    const controller = new AbortController();
    const { signal } = controller;

    summarizeHistory(history, async (page) => {
      const { data } = await api.get(historyUrl + page, { signal });
      return data.data;
    })
      .then((result) => {
        if (!signal.aborted) setSummary(result);
      })
      .catch((problem) => {
        if (!signal.aborted) setError(message(problem));
      });

    return () => controller.abort();
  }, [history, version]);

  function retry() {
    setError("");
    setVersion((current) => current + 1);
  }

  return (
    <section className="lobby-stats" aria-labelledby="lobby-stats-title">
      <h2 id="lobby-stats-title">Thành tích của bạn</h2>
      {!summary && !error && <Loading />}
      <RetryNotice error={error} onRetry={retry} />
      <div className="stats">
        <Stat label="Số lượt chơi" value={history.totalElements} />
        <Stat label="Kỷ lục tiền thưởng" value={summary ? money(summary.highestPrize) : "–"} />
        <Stat label="Mốc cao nhất" value={summary?.mostCorrect ? "Câu " + summary.mostCorrect : "–"} />
      </div>
    </section>
  );
}

export default function LobbyPage() {
  const { user } = useAuth();
  const { data, error, loading, reload } = useLoad(historyUrl + "0");
  const history = data?.data;
  const active = history?.content.find((session) => session.status === "IN_PROGRESS");
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState("");
  const navigate = useNavigate();

  async function start() {
    if (busy) return;
    setBusy(true);
    setProblem("");
    try {
      const { data: response } = await api.post("/game-sessions");
      navigate("/play/" + response.data.sessionId);
    } catch (error) {
      setProblem(message(error));
      if (error.response?.status === 409) reload();
    } finally {
      setBusy(false);
    }
  }

  return (
    <Layout>
      <PageHeading title="Sảnh chơi" />
      <Notice>{problem || error}</Notice>
      <div className="lobby-grid">
        <section className="panel">
          <span className="eyebrow">{active ? "PHIÊN ĐANG DIỄN RA" : "PHIÊN CHƠI MỚI"}</span>
          <h2>Chinh phục mốc<br />250 triệu đồng</h2>
          <p>15 câu hỏi kiến thức tổng hợp • 4 quyền trợ giúp</p>
          {loading ? (
            <Loading />
          ) : active ? (
            <>
              <p>Bạn đang ở câu {active.currentLevel}.</p>
              <Link className="btn" to={"/play/" + active.sessionId}>Tiếp tục ván</Link>
            </>
          ) : (
            <Button type="button" disabled={busy} onClick={start}>
              {busy ? "Đang tạo ván…" : "VÀO GHẾ NÓNG"}
            </Button>
          )}
        </section>
        {user && (
          <aside className="panel">
            <div className="avatar">{(user.fullName || user.username || "").slice(0, 1)}</div>
            <h2>{user.fullName}</h2>
            <p>@{user.username}</p>
            <Link className="btn outline" to="/profile">Xem hồ sơ</Link>
          </aside>
        )}
      </div>
      {history && <LobbyStats history={history} />}
    </Layout>
  );
}
