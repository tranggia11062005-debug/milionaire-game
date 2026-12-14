import Layout from "../../components/layout/Layout.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import LifelineCards from "../../components/guide/LifelineCards.jsx";
import PrizeLadder from "../../components/guide/PrizeLadder.jsx";
import GuideFaq from "../../components/guide/GuideFaq.jsx";
import GuideCards from "../../components/home/GuideCards.jsx";
import { Link } from "react-router-dom";
export default function GuidePage() {
  return (
    <Layout>
      <div className="public-page">
        <PageHeading
          title="Bạn đã sẵn sàng trở thành triệu phú?"
          description="Nắm luật chơi trước khi bước vào ghế nóng."
        />
        <GuideCards />
        <div className="guide-columns">
          <div className="guide-main">
            <LifelineCards />
            <GuideFaq />
            <div className="actions">
              <Link className="btn" to="/lobby">Tôi đã hiểu, bắt đầu chơi</Link>
              <Link className="btn outline" to="/news">Khám phá góc kiến thức</Link>
            </div>
          </div>
          <PrizeLadder />
        </div>
      </div>
    </Layout>
  );
}
