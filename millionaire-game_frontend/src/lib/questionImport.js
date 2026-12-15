const headers = [
  "Câu hỏi",
  "Mức độ",
  "Danh mục",
  "A",
  "B",
  "C",
  "D",
  "Đáp án đúng",
  "Giải thích",
];
const text = (value) => String(value ?? "").trim();
const key = (value) => text(value).normalize("NFC").toLowerCase();

export function parseQuestions(sheet, levels) {
  if (
    headers.some((title, i) => key(sheet[0]?.[i]) !== key(title)) ||
    sheet.some((row) => row.slice(headers.length).some(text))
  ) {
    throw new Error("Sai cấu trúc cột. Hãy dùng đúng 9 cột trong tệp mẫu.");
  }
  const seen = new Map();
  const rows = [];
  sheet.slice(1).forEach((cells, index) => {
    if (!cells.some(text)) return;
    const line = index + 2;
    const values = headers.map((_, i) => text(cells[i]));
    const [content, level, category, a, b, c, d, letter, explanation] = values;
    const difficulty = levels.find(
      (item) => key(item.levelName) === key(level),
    );
    const correct = letter.toUpperCase();
    const choices = [a, b, c, d];
    const errors = [];
    if (cells.some((value) => value instanceof Date))
      errors.push("Định dạng ô ngày tháng thành văn bản");
    if (!content || content.length > 3000)
      errors.push("Câu hỏi cần 1–3000 ký tự");
    if (!difficulty) errors.push("Mức độ không hợp lệ");
    if (!category || category.length > 100)
      errors.push("Danh mục cần 1–100 ký tự");
    if (explanation.length > 5000) errors.push("Giải thích quá 5000 ký tự");
    if (!a || !b || (!c && d))
      errors.push("Điền từ 2 đến 4 đáp án liên tiếp từ A");
    const filled = choices.filter(Boolean);
    if (filled.some((value) => value.length > 500))
      errors.push("Đáp án quá 500 ký tự");
    if (new Set(filled.map(key)).size !== filled.length)
      errors.push("Đáp án trùng nhau");
    if (!/^[A-D]$/.test(correct) || !choices["ABCD".indexOf(correct)])
      errors.push("Chọn một đáp án đúng đã điền");
    if (content && seen.has(key(content)))
      errors.push("Trùng dòng " + seen.get(key(content)));
    else seen.set(key(content), line);
    const answers = filled.map((answerText, i) => ({
      answerText,
      isCorrect: correct === "ABCD"[i],
    }));
    rows.push({
      line,
      level,
      correct,
      errors,
      choices,
      question: {
        content,
        category,
        explanation,
        difficultyId: difficulty?.difficultyId,
        answers,
      },
    });
  });
  if (!rows.length) throw new Error("Trang tính đầu tiên chưa có câu hỏi.");
  if (rows.length > 200)
    throw new Error("Mỗi lần chỉ nhập tối đa 200 câu hỏi.");
  return rows;
}
