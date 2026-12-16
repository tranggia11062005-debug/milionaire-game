import assert from "node:assert/strict";
import { test } from "node:test";
import { parseQuestions } from "../src/lib/questionImport.js";

const headers = ["Câu hỏi", "Mức độ", "Danh mục", "A", "B", "C", "D", "Đáp án đúng", "Giải thích"];
const levels = [{ levelName: "Dễ", difficultyId: 2 }];

function validRow(content = "2 + 2 bằng bao nhiêu?") {
  return [content, " DỄ ", "Toán", "3", "4", "", "", " b ", "Hai cộng hai bằng bốn."];
}

test("imports two options and maps the correct letter to one answer", () => {
  const [result] = parseQuestions([headers, [], validRow()], levels);
  assert.equal(result.line, 3);
  assert.deepEqual(result.errors, []);
  assert.deepEqual(result.question, {
    content: "2 + 2 bằng bao nhiêu?",
    category: "Toán",
    explanation: "Hai cộng hai bằng bốn.",
    difficultyId: 2,
    answers: [
      { answerText: "3", isCorrect: false },
      { answerText: "4", isCorrect: true },
    ],
  });
});

test("rejects invalid headers and populated extra columns", () => {
  assert.throws(() => parseQuestions([["Sai tên cột"], validRow()], levels), /Sai cấu trúc cột/);
  assert.throws(() => parseQuestions([headers, [...validRow(), "Cột thừa"]], levels), /Sai cấu trúc cột/);
});

test("reports invalid difficulty and duplicate or missing options", () => {
  const row = ["Câu kiểm tra", "Không tồn tại", "Toán", "Ba", " ba ", "", "Năm", "C", ""];
  const [result] = parseQuestions([headers, row], levels);
  assert.deepEqual(result.errors, [
    "Mức độ không hợp lệ",
    "Điền từ 2 đến 4 đáp án liên tiếp từ A",
    "Đáp án trùng nhau",
    "Chọn một đáp án đúng đã điền",
  ]);
});

test("marks repeated questions after normalizing case and whitespace", () => {
  const result = parseQuestions([headers, validRow("Một câu hỏi"), validRow(" MỘT CÂU HỎI ")], levels);
  assert.deepEqual(result[0].errors, []);
  assert.deepEqual(result[1].errors, ["Trùng dòng 2"]);
});

test("requires data and accepts at most 200 questions", () => {
  assert.throws(() => parseQuestions([headers, []], levels), /chưa có câu hỏi/);
  const rows = Array.from({ length: 200 }, (_, index) => validRow("Câu " + (index + 1)));
  assert.equal(parseQuestions([headers, ...rows], levels).length, 200);
  assert.throws(() => parseQuestions([headers, ...rows, validRow("Câu 201")], levels), /tối đa 200/);
});
