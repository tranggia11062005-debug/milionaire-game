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
          {data.map((p) => (
            <tr key={p.level}>
              <td>Câu {p.level}</td>
              <td className="gold">{money(p.money)}</td>
              <td>{[5, 10].includes(p.level) ? "Có" : "—"}</td>
              <td>
                <Button
                  variant="outline small"
                  onClick={() => onEdit(p)}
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
