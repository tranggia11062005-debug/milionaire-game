import { useState } from "react";
import Button from "../../components/common/Button.jsx";
import EmptyState from "../../components/common/EmptyState.jsx";
import Loading from "../../components/common/Loading.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import Stat from "../../components/common/Stat.jsx";
import Layout from "../../components/layout/Layout.jsx";
import { useAuth } from "../../context/auth.js";
import { money } from "../../lib/api.js";
import { useLoad } from "../../lib/useLoad.js";
import "./History.css";

const periods = [
  ["week", "Tuần"],
  ["month", "Tháng"],
  ["all", "Tất cả"],
];

export default function RankingsPage() {
  const [period, setPeriod] = useState("week");
  const { user } = useAuth();
  const { data, error, loading, reload } = useLoad("/rankings?period=" + period);
  const rankings = data?.data;

  return (
    <Layout>
      <PageHeading title="Bảng xếp hạng" description="Vinh danh những người chơi có thành tích xuất sắc." />
      <div className="actions" role="group" aria-label="Khoảng thời gian xếp hạng">
        {periods.map(([value, label]) => (
          <Button
            key={value}
            type="button"
            variant={period === value ? "" : "outline"}
            aria-pressed={period === value}
            onClick={() => setPeriod(value)}
          >
            {label}
          </Button>
        ))}
      </div>
      {loading && <Loading />}
      <RetryNotice error={error} onRetry={reload} />
      {rankings?.length === 0 && <EmptyState title="Chưa có lượt chơi hoàn thành trong khoảng thời gian này." />}
      {rankings?.length > 0 && (
        <>
          <div className="stats history-stats">
            {rankings.slice(0, 3).map((row) => (
              <Stat key={row.userId} label={"HẠNG " + row.rank} value={row.fullName} detail={money(row.money)} />
            ))}
          </div>
          <div className="panel history-table">
            <table aria-label="Bảng xếp hạng người chơi">
              <thead>
                <tr>
                  <th scope="col">Hạng</th>
                  <th scope="col">Người chơi</th>
                  <th scope="col">Mức cao nhất</th>
                  <th scope="col">Tiền thưởng</th>
                </tr>
              </thead>
              <tbody>
                {rankings.map((row) => {
                  const isCurrentUser = row.userId === user?.userId;
                  return (
                    <tr key={row.userId} className={isCurrentUser ? "my-rank" : undefined}>
                      <th scope="row">{row.rank}</th>
                      <td>{row.fullName}{isCurrentUser && " (Bạn)"}</td>
                      <td>Câu {row.level}</td>
                      <td className="history-money">{money(row.money)}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </>
      )}
    </Layout>
  );
}
