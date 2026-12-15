import { useRef, useState } from "react";
import { Link } from "react-router-dom";
import AdminLayout from "../../components/layout/AdminLayout";
import PageHeading from "../../components/common/PageHeading";
import Notice from "../../components/common/Notice";
import Button from "../../components/common/Button";
import Pagination from "../../components/common/Pagination";
import { useLoad } from "../../lib/useLoad";
import { api, message } from "../../lib/api";
import { parseQuestions } from "../../lib/questionImport";
import "./QuestionImportPage.css";

export default function QuestionImportPage() {
  const catalog = useLoad("/difficulties");
  const levels = catalog.data?.data ?? [];
  const picker = useRef(null);
  const [name, setName] = useState("");
  const [rows, setRows] = useState([]);
  const [busy, setBusy] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [page, setPage] = useState(0);
  const [onlyErrors, setOnlyErrors] = useState(false);
  const [drag, setDrag] = useState(false);
  const invalid = rows.filter((row) => row.errors.length);
  const visible = onlyErrors ? invalid : rows;
  const disabled = !!busy || !levels.length;

  async function choose(files) {
    if (disabled || !files.length) return;
    const file = files[0];
    setSuccess("");
    setRows([]);
    setName("");
    setPage(0);
    setOnlyErrors(false);
    if (
      files.length !== 1 ||
      !/\.xlsx$/i.test(file.name) ||
      file.size > 2 * 1024 * 1024
    ) {
      setError("Chọn một tệp .xlsx không quá 2 MB.");
      return;
    }
    setError("");
    setBusy("read");
    try {
      const { readSheet } = await import("read-excel-file/browser");
      const sheet = await readSheet(file, 1);
      setName(file.name);
      setRows(parseQuestions(sheet, levels));
    } catch (e) {
      setError(
        e.name === "Error" &&
          /^(Sai cấu trúc|Trang tính|Mỗi lần)/.test(e.message)
          ? e.message
          : "Không đọc được tệp. Hãy lưu lại dưới dạng .xlsx theo mẫu.",
      );
    } finally {
      setBusy("");
    }
  }

  async function save() {
    if (disabled || !rows.length || invalid.length) return;
    setBusy("save");
    setError("");
    try {
      const result = await api.post(
        "/questions/import",
        {
          rows: rows.map(({ line, question }) => ({ line, question })),
        },
        { timeout: 60000 },
      );
      setSuccess(result.data.message);
      setRows([]);
      setName("");
    } catch (e) {
      setError(
        e.response
          ? e.response.data?.message ||
              "Nhập thất bại. HTTP " + e.response.status
          : message(e) + " Kiểm tra ngân hàng câu hỏi trước khi thử lại.",
      );
    } finally {
      setBusy("");
    }
  }

  return (
    <AdminLayout>
      <div className="qi">
        <Link to="/admin/questions">← Quản lý câu hỏi</Link>
        <div className="qi-bar">
          <PageHeading
            title="Import Excel"
            description="Thêm nhiều câu hỏi và đáp án vào ngân hàng cùng lúc."
          />
          <a className="btn outline" href="/mau-cau-hoi.xlsx" download>
            <svg
              width="18"
              height="18"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              aria-hidden="true"
            >
              <path d="M12 3v12m-5-5 5 5 5-5M4 15v5h16v-5" />
            </svg>
            Tải tệp mẫu
          </a>
        </div>
        <Notice>{catalog.error}</Notice>
        {catalog.error && (
          <Button onClick={catalog.reload}>Tải lại mức độ</Button>
        )}
        <Notice>{error}</Notice>
        {success && (
          <Notice type="success">
            {success} <Link to="/admin/questions">Xem ngân hàng câu hỏi →</Link>
          </Notice>
        )}
        <section className="panel qi-upload">
          <div
            className={"qi-drop" + (drag ? " over" : "")}
            onDragOver={(e) => {
              e.preventDefault();
              if (!disabled) setDrag(true);
            }}
            onDragLeave={() => setDrag(false)}
            onDrop={(e) => {
              e.preventDefault();
              setDrag(false);
              choose(e.dataTransfer.files);
            }}
          >
            <svg width="55" height="60" viewBox="0 0 55 60" aria-hidden="true">
              <path fill="#158568" d="M11 2h27l13 13v39a4 4 0 0 1-4 4H11z" />
              <path fill="#78dbb8" d="M38 2v13h13" />
              <path
                stroke="#9de6ca"
                strokeWidth="2"
                d="M26 23h18v22H26m0-15h18m-18 8h18m-9-15v22"
              />
              <rect y="18" width="29" height="31" rx="4" fill="#095a42" />
              <path stroke="white" strokeWidth="3" d="M9 26l11 15m0-15L9 41" />
            </svg>
            <strong>{name || "Kéo và thả tệp Excel vào đây"}</strong>
            <small>.xlsx · Tối đa 2 MB và 200 câu hỏi</small>
            <input
              hidden
              type="file"
              ref={picker}
              accept=".xlsx"
              onChange={(e) => {
                choose(e.target.files);
                e.target.value = "";
              }}
            />
            <Button
              variant={name ? "outline" : ""}
              disabled={disabled}
              onClick={() => picker.current.click()}
            >
              {busy === "read"
                ? "Đang đọc…"
                : name
                  ? "Chọn tệp khác"
                  : "Chọn tệp Excel"}
            </Button>
          </div>
          <div className="qi-guide">
            <h2>Chuẩn bị tệp</h2>
            <ol>
              <li>
                Điền trang tính đầu tiên theo mẫu. Giữ nguyên hàng tiêu đề.
              </li>
              <li>
                Nhập danh mục và chọn mức độ{" "}
                {levels.map((d) => d.levelName).join(", ") || "theo mẫu"}.
              </li>
              <li>
                Điền 2–4 đáp án liên tiếp từ A. Ghi một chữ cái cho đáp án đúng.
                Có thể bỏ trống giải thích.
              </li>
            </ol>
          </div>
        </section>
        {!!rows.length && (
          <section className="panel qi-review">
            <div className="qi-bar">
              <h2>Xem trước · {rows.length} câu hỏi</h2>
              <div role="status">
                <span>{rows.length - invalid.length} hợp lệ</span> ·{" "}
                <b>{invalid.length} cần sửa</b>
              </div>
            </div>
            {!!invalid.length && (
              <label>
                <input
                  type="checkbox"
                  checked={onlyErrors}
                  onChange={(e) => {
                    setPage(0);
                    setOnlyErrors(e.target.checked);
                  }}
                />{" "}
                Chỉ hiện dòng lỗi
              </label>
            )}
            <div className="qi-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Dòng</th>
                    <th>Câu hỏi và đáp án</th>
                    <th>Mức độ</th>
                    <th>Kiểm tra</th>
                  </tr>
                </thead>
                <tbody>
                  {visible
                    .slice(page * 10, page * 10 + 10)
                    .map(
                      ({ line, question, choices, correct, level, errors }) => (
                        <tr key={line}>
                          <td>{line}</td>
                          <td>
                            <small>{question.category}</small>
                            <details>
                              <summary>
                                {question.content || "Thiếu câu hỏi"}
                              </summary>
                              {choices.map(
                                (choice, i) =>
                                  choice && (
                                    <div
                                      key={i}
                                      className={
                                        "ABCD"[i] === correct ? "qi-ok" : ""
                                      }
                                    >
                                      {"ABCD"[i]}. {choice}{" "}
                                      {"ABCD"[i] === correct && "✓"}
                                    </div>
                                  ),
                              )}
                              <small>{question.explanation}</small>
                            </details>
                          </td>
                          <td>{level || "—"}</td>
                          <td>
                            {errors.length ? (
                              <b>{errors.join(" · ")}</b>
                            ) : (
                              <span>✓ Hợp lệ</span>
                            )}
                          </td>
                        </tr>
                      ),
                    )}
                </tbody>
              </table>
            </div>
            {visible.length > 10 && (
              <Pagination
                page={page}
                total={Math.ceil(visible.length / 10)}
                onChange={setPage}
              />
            )}
            <div className="qi-bar">
              <small>
                {invalid.length
                  ? "Sửa các dòng lỗi trong Excel rồi chọn lại tệp."
                  : "Nếu trùng câu hỏi trong ngân hàng, toàn bộ lô sẽ được hủy."}
              </small>
              <Button disabled={disabled || !!invalid.length} onClick={save}>
                {busy === "save"
                  ? "Đang nhập…"
                  : "Nhập " + rows.length + " câu hỏi"}
              </Button>
            </div>
          </section>
        )}
      </div>
    </AdminLayout>
  );
}
