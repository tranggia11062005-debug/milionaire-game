import { useState } from "react";
import { Link, Navigate, useParams } from "react-router-dom";
import Button from "../../components/common/Button.jsx";
import Loading from "../../components/common/Loading.jsx";
import Modal from "../../components/common/Modal.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Lifelines from "../../components/game/Lifelines.jsx";
import Layout from "../../components/layout/Layout.jsx";
import useGameSession from "../../hooks/useGameSession.js";
import { money } from "../../lib/api.js";
import { isGameSessionId } from "../../routers/gamePaths.js";
import "./Gameplay.css";

function Game({ id }) {
  const {
    game, selected, setSelected, error, busy, remaining, retry, submit, next,
    stop, lifelines, lifelineList, useLifeline,
  } = useGameSession(id);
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

  const canAnswer = question && !session.answered && !busy && remaining > 0;
  return (
    <Layout>
      <PageHeading title={session ? `Câu ${session.currentLevel} / 15` : "Phiên chơi"} />
      <Notice>{error}</Notice>
      {!session ? (
        error ? (
          <div className="actions">
            <Button type="button" onClick={retry}>Thử lại</Button>
            <Link className="btn outline" to="/lobby">Về sảnh</Link>
          </div>
        ) : <Loading />
      ) : (
        <section className="panel play-question">
          <dl className="play-stats">
            <div>
              <dt>Tiền thưởng hiện tại</dt>
              <dd>{money(session.totalMoney)}</dd>
            </div>
            <div>
              <dt>Mức bảo toàn</dt>
              <dd>{money(session.safeMoney)}</dd>
            </div>
            {remaining != null && (
              <div>
                <dt>Thời gian còn lại</dt>
                <dd>{remaining} giây</dd>
              </div>
            )}
          </dl>
          {question && (
            <>
              <h2>{question.content}</h2>
              <div className="play-answers" role="group" aria-label="Các đáp án">
                {question.answers.map((answer, index) => (
                  <button
                    key={answer.answerId}
                    className={feedback?.correctAnswerId === answer.answerId ? "play-correct" : ""}
                    type="button"
                    aria-pressed={selected === answer.answerId}
                    disabled={!canAnswer}
                    onClick={() => setSelected(answer.answerId)}
                  >
                    <span>{String.fromCharCode(65 + index)}.</span>
                    {answer.answerText}
                  </button>
                ))}
              </div>
            </>
          )}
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
          {session.answered && (
            <Notice type="success">
              Chính xác! {feedback?.explanation}
            </Notice>
          )}
          {remaining === 0 && <p role="status">Đang kiểm tra thời gian với máy chủ…</p>}
          <div className="actions">
            {session.answered ? (
              <Button type="button" disabled={busy} onClick={next}>Câu tiếp theo</Button>
            ) : (
              <Button type="button" disabled={!canAnswer || !selected} onClick={submit}>
                Xác nhận đáp án
              </Button>
            )}
            <Button type="button" variant="outline" disabled={busy || remaining === 0} onClick={() => setConfirmStop(true)}>
              Dừng chơi
            </Button>
          </div>
        </section>
      )}
      {confirmStop && (
        <Modal title="Dừng ván chơi?" busy={busy} onClose={() => setConfirmStop(false)}>
          <Notice>{error}</Notice>
          <p>Máy chủ sẽ chốt kết quả của ván này.</p>
          <Button type="button" onClick={stop} disabled={busy}>Xác nhận dừng</Button>
        </Modal>
      )}
    </Layout>
  );
}

export default function GamePage() {
  const { id } = useParams();
  if (!isGameSessionId(id)) return <Navigate to="/lobby" replace />;
  return <Game key={id} id={id} />;
}
