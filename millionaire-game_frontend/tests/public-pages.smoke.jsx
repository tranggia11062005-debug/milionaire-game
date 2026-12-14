import assert from "node:assert/strict";
import { renderToString } from "react-dom/server";
import { MemoryRouter } from "react-router-dom";
import AppRoutes from "../src/routers/AppRoutes.jsx";
import { AuthContext } from "../src/context/auth.js";
import UserTable from "../src/components/admin/users/UserTable.jsx";
import PrizeTable from "../src/components/admin/prizes/PrizeTable.jsx";
import Lifelines from "../src/components/game/Lifelines.jsx";
import { HistoryList } from "../src/pages/player/HistoryPage.jsx";
import { HistoryAnswers, UsedLifelines } from "../src/pages/player/HistoryDetailPage.jsx";
import { summarizeHistory } from "../src/pages/player/gameHistory.js";
import { articles, filterArticles, getArticle } from "../src/data/articles.js";
import { prizes } from "../src/data/gameGuide.js";
const cases = [
  ["/", "Một giấc mơ triệu phú"],
  ["/login", /<img\b(?=[^>]*\bclass="hero-seal")(?=[^>]*\balt="AI LÀ TRIỆU PHÚ")[^>]*>/],
  ["/guide", "15 mốc tiền thưởng"],
  ["/news", "Tìm bài viết"],
  ["/news/" + articles[0].slug, articles[0].title],
  ["/news/khong-ton-tai", "Không tìm thấy trang"],
  ["/khong-ton-tai", "Không tìm thấy trang"],
];
for (const [route, content] of cases) {
  const html = renderToString(
    <MemoryRouter initialEntries={[route]}>
      <AuthContext.Provider value={{ user: null, loading: false }}>
        <AppRoutes />
      </AuthContext.Provider>
    </MemoryRouter>,
  );
  assert.ok(typeof content === "string" ? html.includes(content) : content.test(html), route);
  assert.ok(html.includes('href="/guide"'));
  assert.ok(html.includes('href="/news"'));
}
const profileHtml = renderToString(
  <MemoryRouter initialEntries={["/profile"]}>
    <AuthContext.Provider
      value={{
        user: {
          username: "player1",
          fullName: "Người chơi",
          email: "player@example.com",
        },
        loading: false,
      }}
    >
      <AppRoutes />
    </AuthContext.Provider>
  </MemoryRouter>,
);
assert.ok(profileHtml.includes("Hồ sơ của tôi"));
assert.ok(profileHtml.includes("Xác nhận mật khẩu mới"));
assert.ok(profileHtml.includes("player@example.com"));

const admin = { userId: 1, fullName: "Quản trị viên", role: "ADMIN" };
const player = { userId: 2, fullName: "Người chơi", role: "PLAYER" };
function renderAdminRoute(user, path = "/admin/users") {
  return renderToString(
    <MemoryRouter initialEntries={[path]}>
      <AuthContext.Provider value={{ user, loading: false }}>
        <AppRoutes />
      </AuthContext.Provider>
    </MemoryRouter>,
  );
}
assert.ok(renderAdminRoute(admin).includes("Quản lý người dùng"));
assert.equal(renderAdminRoute(player), "");
assert.equal(renderAdminRoute(null), "");
assert.ok(renderAdminRoute(admin, "/admin/questions").includes("Quản lý câu hỏi"));
assert.equal(renderAdminRoute(player, "/admin/questions"), "");
assert.ok(renderAdminRoute(admin, "/admin/prizes").includes("Quản lý mốc tiền thưởng"));
assert.equal(renderAdminRoute(player, "/admin/prizes"), "");
assert.equal(renderAdminRoute(null, "/admin/prizes"), "");
for (const [route, heading] of [
  ["/admin", "Tổng quan hệ thống"],
  ["/admin/history", "Lịch sử phiên chơi"],
  ["/admin/history/1", "Chi tiết ván #1"],
]) {
  assert.ok(renderAdminRoute(admin, route).includes(heading));
  assert.equal(renderAdminRoute(player, route), "");
  assert.equal(renderAdminRoute(null, route), "");
}
assert.ok(renderAdminRoute(player, "/rankings").includes('aria-label="Khoảng thời gian xếp hạng"'));
assert.equal(renderAdminRoute(null, "/rankings"), "");

const prizesHtml = renderToString(
  <PrizeTable data={[{ currentLevel: 5, money: 3000000 }]} />,
);
assert.ok(prizesHtml.includes('aria-label="Sửa mốc thưởng câu 5"'));
assert.ok(prizesHtml.includes("3.000.000"));
assert.ok(prizesHtml.includes(">Có</td>"));
for (const [route, heading] of [
  ["/lobby", "Sảnh chơi"],
  ["/play/1", "Phiên chơi"],
  ["/result/1", "Kết quả ván chơi"],
  ["/history", "Lịch sử chơi"],
  ["/history/1", "Chi tiết ván #1"],
]) {
  assert.ok(renderAdminRoute(player, route).includes(heading));
  assert.equal(renderAdminRoute(admin, route), "");
  assert.equal(renderAdminRoute(null, route), "");
}
assert.ok(renderAdminRoute(null, "/").includes('href="/lobby"'));
assert.ok(renderAdminRoute(player, "/lobby").includes('href="/history"'));

const historyHtml = renderToString(
  <MemoryRouter>
    <HistoryList sessions={[
      { sessionId: 24, status: "STOP", correctCount: 3, totalMoney: 1000000 },
    ]} />
  </MemoryRouter>,
).replaceAll("<!-- -->", "");
assert.ok(historyHtml.includes("Ván #24"));
assert.ok(historyHtml.includes("Đã dừng"));
assert.ok(historyHtml.includes("1.000.000"));

const answersHtml = renderToString(
  <HistoryAnswers answers={[{
    playerAnswerId: 1,
    level: 2,
    isCorrect: false,
    content: "Câu hỏi số hai",
    chosenAnswerText: "Lựa chọn của người chơi",
    correctAnswer: { answerText: "Lựa chọn chính xác" },
  }]} />,
).replaceAll("<!-- -->", "");
assert.ok(answersHtml.includes("Câu 2 · Sai"));
assert.ok(answersHtml.includes("Lựa chọn của người chơi"));
assert.ok(answersHtml.includes("Lựa chọn chính xác"));

const pagesLoaded = [];
const summary = await summarizeHistory({
  totalPages: 2,
  content: [
    { status: "IN_PROGRESS", correctCount: 11, totalMoney: 40000000 },
    { status: "STOP", correctCount: 4, totalMoney: 2000000 },
  ],
}, async (page) => {
  pagesLoaded.push(page);
  return { content: [{ status: "STOP", correctCount: 7, totalMoney: 10000000 }] };
});
assert.deepEqual(pagesLoaded, [1]);
assert.deepEqual(summary, { highestPrize: 10000000, mostCorrect: 11 });
assert.deepEqual(await summarizeHistory({ totalPages: 0, content: [] }, () => assert.fail()),
  { highestPrize: 0, mostCorrect: 0 });

const usedHelpHtml = renderToString(<UsedLifelines entries={[
  { type: "PHONE", used: true, level: 7 },
  { type: "AUDIENCE", used: true, level: 3 },
  { type: "EXPERT", used: false, level: null },
]} />).replaceAll("<!-- -->", "");
assert.ok(usedHelpHtml.includes("Khán giả · Câu 3"));
assert.ok(usedHelpHtml.includes("Gọi người thân · Câu 7"));
assert.ok(usedHelpHtml.indexOf("Câu 3") < usedHelpHtml.indexOf("Câu 7"));
assert.ok(!usedHelpHtml.includes("Nhà thông thái"));
assert.ok(renderToString(<UsedLifelines entries={[]} />).includes("chưa dùng quyền trợ giúp"));

const lifelineEntries = {
  FIFTY_FIFTY: { used: true, level: 1, result: { eliminatedAnswerIds: [13, 14] } },
  AUDIENCE: { used: true, level: 1, result: { votes: { 11: 64, 12: 28, 13: 8 } } },
  PHONE: { used: true, level: 1, result: { suggestedAnswerId: 11, hint: "Đáp án một" } },
  EXPERT: { used: true, level: 1, result: { suggestedAnswerId: 12, hint: "Đáp án hai" } },
};
const choices = [
  { answerId: 11, answerText: "Đáp án một" },
  { answerId: 12, answerText: "Đáp án hai" },
];
const lifelines = renderToString(
  <Lifelines entries={lifelineEntries} level={1} answers={choices} available />,
).replaceAll("<!-- -->", "");
assert.match(lifelines, /<button[^>]*disabled[^>]*><span class="lifeline-label">50:50<\/span><span class="lifeline-status">Đã dùng<\/span><\/button>/);
assert.ok(lifelines.includes("Đã loại 2 đáp án sai"));
assert.ok(lifelines.includes('aria-label="Đáp án một" value="64"'));
assert.ok(lifelines.includes('aria-label="Các đáp án đã loại" value="8"'));
assert.ok(lifelines.includes("Gợi ý chọn Đáp án một"));
assert.equal(lifelines.match(/Đây là kết quả trợ giúp mô phỏng\./g)?.length, 3);
const nextLifelines = renderToString(
  <Lifelines entries={lifelineEntries} level={2} answers={choices} available />,
).replaceAll("<!-- -->", "");
assert.match(nextLifelines, /<button[^>]*disabled[^>]*><span class="lifeline-label">Khán giả<\/span><span class="lifeline-status">Đã dùng<\/span><\/button>/);
assert.ok(!nextLifelines.includes("<progress"));

const usersHtml = renderToString(
  <UserTable
    currentUserId={admin.userId}
    onRoleChange={() => {}}
    data={{
      users: [
        { ...admin, username: "admin", status: true },
        { ...player, username: "player", status: false },
      ],
      page: 0,
      totalPages: 2,
    }}
  />,
);
assert.ok(usersHtml.replaceAll("<!-- -->", "").includes("Trang 1 / 2"));
assert.equal((usersHtml.match(/>Đổi vai trò<\/button>/g) ?? []).length, 1);
assert.equal((usersHtml.match(/button[^>]*>Mở khóa<\/button>/g) ?? []).length, 1);
assert.equal(new Set(articles.map((a) => a.slug)).size, articles.length);
for (const article of articles) {
  assert.equal(getArticle(article.slug), article);
  assert.ok(article.sections.length > 0);
}
assert.ok(
  filterArticles("tro giup").some(
    (a) => a.slug === "su-dung-bon-quyen-tro-giup",
  ),
);
assert.ok(
  filterArticles("ĐỌC KỸ").some((a) => a.slug === "doc-ky-de-truoc-khi-chot"),
);
assert.equal(filterArticles("khong-co-tu-khoa-nay").length, 0);
assert.ok(
  filterArticles("", "Kinh nghiệm").every((a) => a.category === "Kinh nghiệm"),
);
assert.equal(prizes.length, 15);
assert.equal(prizes[4], 3000000);
assert.equal(prizes[9], 30000000);
assert.equal(prizes[14], 250000000);
console.log(
  "PASS: public routes, profile, admin access, user table and data.",
);
