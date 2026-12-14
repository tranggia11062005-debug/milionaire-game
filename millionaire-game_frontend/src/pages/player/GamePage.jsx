import { useState } from "react";
import { Link, Navigate, useParams } from "react-router-dom";
import Button from "../../components/common/Button.jsx";
import Loading from "../../components/common/Loading.jsx";
import Modal from "../../components/common/Modal.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import Lifelines from "../../components/game/Lifelines.jsx";
import Layout from "../../components/layout/Layout.jsx";
import Logo from "../../components/layout/Logo.jsx";
import useGameSession from "../../hooks/useGameSession.js";
import { money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import { isGameSessionId } from "../../routers/gamePaths.js";
import "./Gameplay.css";

function PrizeLadder({ session, prizes }) {
  const rows = [...(prizes.data?.data ?? [])].sort((a, b) => b.currentLevel - a.currentLevel);
  return (
    <aside className="panel game-prize-ladder">
      <h2>MỨC TIỀN THƯỞNG</h2>
      {prizes.loading && <Loading />}
      <RetryNotice error={prizes.error} onRetry={prizes.reload} />
      {rows.map(({ currentLevel, money: amount }) => {
        const current = currentLevel === session.currentLevel;
        const milestone = [5, 10, 15].includes(currentLevel);
        return (
          <div
            key={currentLevel}
            className={["prize-row", current && "active", milestone && "milestone"].filter(Boolean).join(" ")}
            aria-current={current ? "step" : undefined}
          >
            <span>{currentLevel}</span>
            <b>{money(amount)}</b>
          </div>
        );
      })}
      <small>Tiền thưởng hiện tại: {money(session.totalMoney)}</small>
      <small>Mức thưởng của ván được chốt khi bắt đầu.</small>
    </aside>
  );
}

function Game({ id }) {
  const {
    game, selected, setSelected, error, busy, remaining, retry, submit, next,
    stop, lifelines, lifelineList, useLifeline,
  } = useGameSession(id);
  const prizes = useLoad("/prizes");
  const [confirmStop, setConfirmStop] = useState(false);
  const session = game?.session;
  const question = game?.question;
  const feedback = game?.feedback;

  if (session && session.status !== "IN_PROGRESS") {
    return (
      <Navigate
        to={"/result/" + id}
        state={feedback ? { explanation: feedback.explanation } : null}
        replace
      />
    );
  }

  if (!session) {
    return (
      <Layout>
        <PageHeading title="Phiên chơi" />
        <Notice>{error}</Notice>
        {error ? (
          <div className="actions">
            <Button type="button" onClick={retry}>Thử lại</Button>
            <Link className="btn outline" to="/lobby">Về sảnh</Link>
          </div>
        ) : <Loading />}
      </Layout>
    );
  }

  const canAnswer = question && !session.answered && !busy && remaining > 0;

  return (
    <div className="game-shell">
      <header className="game-header">
        <Button type="button" variant="outline" disabled={busy || remaining === 0} onClick={() => setConfirmStop(true)}>
          Dừng cuộc chơi
        </Button>
        <Logo />
        <span>Phiên #{id}</span>
      </header>
      <main className="game-grid">
        <section className="question-area">
          <Lifelines
            entries={lifelines}
            level={session.currentLevel}
            answers={question?.answers ?? []}
            available={Boolean(canAnswer)}
            loading={lifelineList.loading}
            loadError={lifelineList.error}
            onRetry={lifelineList.reload}
            onUse={useLifeline}
          />
          <Notice>{error}</Notice>
          <div className="between">
            <span className="eyebrow">CÂU HỎI {session.currentLevel} / 15</span>
            {remaining != null && (
              <div
                className={remaining <= 5 ? "timer urgent" : "timer"}
                role="timer"
                aria-label={"Còn " + remaining + " giây"}
              >
                {remaining} GIÂY
              </div>
            )}
          </div>
          {question && (
            <>
              <div className="question-box">
                <h1>{question.content}</h1>
              </div>
              <div className="answers-grid" role="group" aria-label="Các đáp án">
                {question.answers.map((answer, index) => (
                  <button
                    key={answer.answerId}
                    className={[
                      "answer",
                      selected === answer.answerId && "selected",
                      feedback?.correctAnswerId === answer.answerId && "correct",
                    ].filter(Boolean).join(" ")}
                    type="button"
                    aria-pressed={selected === answer.answerId}
                    disabled={!canAnswer}
                    onClick={() => setSelected(answer.answerId)}
                  >
                    <b>{String.fromCharCode(65 + index)}.</b>
                    {answer.answerText}
                  </button>
                ))}
              </div>
            </>
          )}
          {session.answered && (
            <Notice type="success">Chính xác! {feedback?.explanation}</Notice>
          )}
          {remaining === 0 && <p role="status">Đang kiểm tra thời gian với máy chủ.</p>}
          <div className="actions">
            {session.answered ? (
              <Button type="button" disabled={busy} onClick={next}>Câu tiếp theo</Button>
            ) : (
              <Button type="button" disabled={!canAnswer || !selected} onClick={submit}>
                Xác nhận đáp án
              </Button>
            )}
          </div>
          <p className="caption">Mức bảo toàn: {money(session.safeMoney)} • Tiền thưởng trong trò chơi mang tính mô phỏng.</p>
        </section>
        <PrizeLadder session={session} prizes={prizes} />
      </main>
      {confirmStop && (
        <Modal title="Dừng ván chơi?" busy={busy} onClose={() => setConfirmStop(false)}>
          <Notice>{error}</Notice>
          <p>Máy chủ sẽ chốt kết quả của ván này.</p>
          <Button type="button" onClick={stop} disabled={busy}>Xác nhận dừng</Button>
        </Modal>
      )}
    </div>
  );
}

export default function GamePage() {
  const { id } = useParams();
  if (!isGameSessionId(id)) return <Navigate to="/lobby" replace />;
  return <Game key={id} id={id} />;
}
