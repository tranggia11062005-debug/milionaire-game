import Button from "../common/Button.jsx";
import Notice from "../common/Notice.jsx";
import "./Lifelines.css";

const options = [
  { type: "FIFTY_FIFTY", endpoint: "fifty-fifty", label: "50:50" },
  { type: "AUDIENCE", endpoint: "audience", label: "Hỏi khán giả" },
  { type: "PHONE", endpoint: "phone", label: "Gọi người thân" },
  { type: "EXPERT", endpoint: "expert", label: "Hỏi nhà thông thái" },
];

function AudienceVotes({ votes, answers }) {
  const rows = answers
    .filter(({ answerId }) => Object.hasOwn(votes, answerId))
    .map(({ answerId, answerText }) => ({
      key: answerId,
      label: answerText,
      percent: votes[answerId],
    }));
  const visible = rows.reduce((sum, row) => sum + row.percent, 0);
  const total = Object.values(votes).reduce((sum, percent) => sum + percent, 0);
  if (total > visible) {
    rows.push({ key: "hidden", label: "Các đáp án đã loại", percent: total - visible });
  }
  return (
    <ul className="lifeline-votes">
      {rows.map(({ key, label, percent }) => (
        <li key={key}>
          <span>{label}</span>
          <progress aria-label={label} value={percent} max={100} />
          <span>{percent}%</span>
        </li>
      ))}
    </ul>
  );
}

function LifelineResult({ result, answers }) {
  if (result.eliminatedAnswerIds?.length) {
    return <p>Đã loại {result.eliminatedAnswerIds.length} đáp án sai.</p>;
  }
  if (result.votes) {
    return <AudienceVotes votes={result.votes} answers={answers} />;
  }
  const suggestion = answers.find(({ answerId }) => answerId === result.suggestedAnswerId);
  return (
    <>
      {suggestion && <p>Gợi ý chọn {suggestion.answerText}.</p>}
      {result.hint && result.hint !== suggestion?.answerText && <p>{result.hint}</p>}
    </>
  );
}

export default function Lifelines({
  entries,
  level,
  answers,
  available,
  loading,
  loadError,
  onRetry,
  onUse,
}) {
  return (
    <section className="play-lifelines" aria-label="Quyền trợ giúp" aria-busy={loading}>
      <h3>Quyền trợ giúp</h3>
      <div className="actions">
        {options.map(({ type, endpoint, label }) => {
          const entry = entries[type];
          return (
            <Button
              key={type}
              type="button"
              variant="outline small"
              className={entry?.used ? "used" : ""}
              disabled={!available || loading || Boolean(loadError) || !entry || entry.used ||
                (type === "FIFTY_FIFTY" && answers.length <= 2)}
              onClick={() => onUse(type, endpoint)}
            >
              {label}{entry?.used && " · Đã dùng"}
            </Button>
          );
        })}
      </div>
      {loadError && (
        <>
          <Notice>Không tải được quyền trợ giúp. {loadError}</Notice>
          <Button type="button" variant="outline small" onClick={onRetry}>Tải lại trợ giúp</Button>
        </>
      )}
      <div aria-live="polite">
        {options.map(({ type, label }) => {
          const entry = entries[type];
          if (!entry?.result || entry.level !== level || answers.length === 0) return null;
          return (
            <div className="lifeline-result" key={type}>
              <h4>{label}</h4>
              <LifelineResult result={entry.result} answers={answers} />
            </div>
          );
        })}
      </div>
    </section>
  );
}
