import { Link } from "react-router-dom";
import logo from "../../assets/logo-header.png";

export default function Logo() {
  return (
    <Link className="brand" to="/">
      <img className="seal" src={logo} alt="" width={58} height={58} />
      <span>AI LÀ TRIỆU PHÚ</span>
    </Link>
  );
}
