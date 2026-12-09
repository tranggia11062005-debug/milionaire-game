import { formatMoney } from "../../data/gameGuide.js";
import { usePrizeLadder } from "../../hooks/usePrizeLadder.js";
export default function PrizeLadder() {
  const prizes = usePrizeLadder();
  return (
    <section className="panel public-card" aria-labelledby="prize-title">
      <h2 id="prize-title">15 mốc tiền thưởng</h2>
      <p>Hai mốc an toàn ở câu 5 và câu 10. Câu 15 là đích chiến thắng.</p>
      <ol className="prize-ladder">
        {prizes.map(({ level, money }) => (
          <li
            className={[5, 10, 15].includes(level) ? "milestone" : ""}
            key={level}
          >
            <span>Câu {level}</span>
            <strong>{formatMoney(money)}</strong>
            {[5, 10].includes(level) && <small>Mốc an toàn</small>}
            {level === 15 && <small>Chiến thắng</small>}
          </li>
        ))}
      </ol>
    </section>
  );
}
