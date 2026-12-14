import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Button from "../../components/common/Button.jsx";
import Loading from "../../components/common/Loading.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { api, message } from "../../lib/api.js";
import { useAuth } from "../../context/auth.js";
import { useLoad } from "../../lib/useLoad.js";
import "./Gameplay.css";

export default function LobbyPage() {
  const { user } = useAuth();
  const { data, error, loading, reload } = useLoad("/game-history?page=0&size=1");
  const recent = data?.data?.content?.[0];
  const active = recent?.status === "IN_PROGRESS" ? recent : null;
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
    </Layout>
  );
}
