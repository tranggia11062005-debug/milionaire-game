import { money } from "../../../lib/api";
import Button from "../../common/Button.jsx";
export default function PrizeTable({ data, onEdit }) {
  return (
    <div className="panel prize-table">
      <table aria-label="Bảng tiền thưởng">
        <thead>
          <tr>
            <th>Cấp độ</th>
            <th>Tiền thưởng</th>
            <th>Mốc an toàn</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          {data.map((prize) => (
            <tr key={prize.currentLevel}>
              <td>Câu {prize.currentLevel}</td>
              <td>{money(prize.money)}</td>
              <td>{[5, 10].includes(prize.currentLevel) ? "Có" : "—"}</td>
              <td>
                <Button
                  variant="outline small"
                  type="button"
                  aria-label={"Sửa mốc thưởng câu " + prize.currentLevel}
                  onClick={() => onEdit(prize)}
                >
                  Sửa
                </Button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
