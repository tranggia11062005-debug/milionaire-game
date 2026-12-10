import assert from "node:assert/strict";
import { renderToString } from "react-dom/server";
import { MemoryRouter } from "react-router-dom";
import AppRoutes from "../src/routers/AppRoutes.jsx";
import { AuthContext } from "../src/context/auth.js";
import UserTable from "../src/components/admin/users/UserTable.jsx";
import PrizeTable from "../src/components/admin/prizes/PrizeTable.jsx";
import { articles, filterArticles, getArticle } from "../src/data/articles.js";
import { prizes } from "../src/data/gameGuide.js";
const cases = [
  ["/", "Một giấc mơ triệu phú"],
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
  assert.ok(html.includes(content), route);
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

const prizesHtml = renderToString(
  <PrizeTable data={[{ currentLevel: 5, money: 3000000 }]} />,
);
assert.ok(prizesHtml.includes('aria-label="Sửa mốc thưởng câu 5"'));
assert.ok(prizesHtml.includes("3.000.000"));
assert.ok(prizesHtml.includes(">Có</td>"));

const usersHtml = renderToString(
  <UserTable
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
