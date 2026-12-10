import Button from "../../common/Button.jsx";
export default function AnswerEditor({ edit, setEdit, a, i }) {
  return (
    <div className="answer-edit">
      <input
        aria-label={"Đáp án " + (i + 1) + " chính xác"}
        type="radio"
        name="correct"
        required
        checked={a.isCorrect}
        onChange={() =>
          setEdit({
            ...edit,
            answers: edit.answers.map((x, j) => ({
              ...x,
              isCorrect: i === j,
            })),
          })
        }
      />
      <input
        aria-label={"Nội dung đáp án " + (i + 1)}
        required
        maxLength={500}
        value={a.answerText}
        onChange={(e) =>
          setEdit({
            ...edit,
            answers: edit.answers.map((x, j) =>
              i === j ? { ...x, answerText: e.target.value } : x,
            ),
          })
        }
      />
      <Button
        type="button"
        variant="outline small"
        disabled={edit.answers.length <= 2 || a.isCorrect}
        onClick={() =>
          setEdit({
            ...edit,
            answers: edit.answers.filter((_, j) => j !== i),
          })
        }
      >
        Bỏ
      </Button>
    </div>
  );
}
