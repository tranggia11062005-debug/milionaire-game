import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Button from "../../components/common/Button.jsx";
import Loading from "../../components/common/Loading.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { api, message } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import "./Gameplay.css";

export default function LobbyPage() {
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
      <section className="panel play-summary">
        {loading ? (
          <Loading />
        ) : active ? (
          <>
            <h2>Ván đang chơi</h2>
            <p>Bạn đang ở câu {active.currentLevel}.</p>
            <Link className="btn" to={"/play/" + active.sessionId}>
              Tiếp tục ván
            </Link>
          </>
        ) : (
          <>
            <h2>Ván mới</h2>
            <p>15 câu hỏi. Mốc an toàn ở câu 5 và câu 10.</p>
            <Button type="button" disabled={busy} onClick={start}>
              {busy ? "Đang tạo ván…" : "Bắt đầu chơi"}
            </Button>
          </>
        )}
      </section>
    </Layout>
  );
}
