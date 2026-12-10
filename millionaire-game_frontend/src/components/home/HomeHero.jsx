import { Link } from "react-router-dom";
export default function HomeHero({ user }) {
  const isAdmin = user?.role === "ADMIN";
  return (
    <section className="hero">
      <div>
        <span className="eyebrow">SẴN SÀNG NGỒI VÀO GHẾ NÓNG?</span>
        <h1>
          15 câu hỏi.
          <br />
          Một giấc mơ triệu phú.
        </h1>
        <p>
          Thử thách kiến thức, chinh phục từng cột mốc
          <br />
          và tiến đến phần thưởng 250 triệu đồng.
        </p>
        <div className="actions">
          <Link className="btn" to={isAdmin ? "/admin/users" : "/lobby"}>
            {isAdmin ? "VÀO QUẢN TRỊ" : "CHƠI NGAY"}
          </Link>
          <Link className="btn outline" to="/guide">
            Tìm hiểu luật chơi
          </Link>
        </div>
        <small>15 câu hỏi • Mốc an toàn ở câu 5 và câu 10</small>
      </div>
      <div className="panel hero-award">
        <div className="hero-seal">
          <small>AI LÀ</small>TRIỆU
          <br />
          PHÚ
        </div>
        <strong>250.000.000 đ</strong>
        <small>PHẦN THƯỞNG CAO NHẤT</small>
      </div>
    </section>
  );
}
