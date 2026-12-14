import logo from "../../assets/logo-auth.png";

export default function AuthIntro() {
  return (
    <div className="auth-intro">
      <span className="eyebrow">AI LÀ TRIỆU PHÚ</span>
      <h1>
        Kiến thức mở lối.
        <br />
        Bản lĩnh vươn xa.
      </h1>
      <p>Mỗi câu hỏi là một cơ hội để bạn khám phá điều mới.</p>
      <img className="hero-seal" src={logo} alt="AI LÀ TRIỆU PHÚ" width={210} height={210} />
    </div>
  );
}
