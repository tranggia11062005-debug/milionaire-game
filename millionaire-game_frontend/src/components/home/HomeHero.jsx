import { Link } from "react-router-dom";
import logo from "../../assets/logo-home.png";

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
          <Link className="btn" to={isAdmin ? "/admin" : "/lobby"}>
            {isAdmin ? "VÀO QUẢN TRỊ" : "CHƠI NGAY"}
          </Link>
          <Link className="btn outline" to="/guide">
            Tìm hiểu luật chơi
          </Link>
        </div>
        <small>15 câu hỏi • Mốc an toàn ở câu 5 và câu 10</small>
      </div>
      <div className="panel hero-award">
        <img className="hero-seal" src={logo} alt="AI LÀ TRIỆU PHÚ" width={280} height={280} />
        <strong>250.000.000 đ</strong>
        <small>PHẦN THƯỞNG CAO NHẤT</small>
      </div>
    </section>
  );
}
