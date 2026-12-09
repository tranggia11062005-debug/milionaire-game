import Modal from "../../common/Modal.jsx";
import Notice from "../../common/Notice.jsx";
import Field from "../../common/Field.jsx";
import AnswerEditor from "./AnswerEditor.jsx";
import Button from "../../common/Button.jsx";
export default function QuestionFormDialog({
  edit,
  setEdit,
  difficulties,
  problem,
  busy,
  save,
}) {
  return (
    <Modal
      title={edit.questionId ? "Sửa câu hỏi" : "Thêm câu hỏi"}
      onClose={() => setEdit(null)}
      busy={busy}
    >
      <form className="form" onSubmit={save}>
        <Notice>{problem}</Notice>
        <label className="field">
          Nội dung
          <textarea
            required
            maxLength={3000}
            value={edit.content}
            onChange={(e) => setEdit({ ...edit, content: e.target.value })}
          />
        </label>
        <div className="question-filters">
          <label className="field">
            Mức độ
            <select
              value={edit.difficultyId}
              onChange={(e) =>
                setEdit({ ...edit, difficultyId: Number(e.target.value) })
              }
            >
              {difficulties.map(({ difficultyId, levelName }) => (
                <option key={difficultyId} value={difficultyId}>{levelName}</option>
              ))}
            </select>
          </label>
          <Field
            label="Danh mục"
            required
            maxLength={100}
            value={edit.category}
            onChange={(e) => setEdit({ ...edit, category: e.target.value })}
          />
        </div>
        <p>Chọn nút tròn cạnh đáp án chính xác.</p>
        {edit.answers.map((a, i) => (
          <AnswerEditor key={i} edit={edit} setEdit={setEdit} a={a} i={i} />
        ))}
        <Button
          type="button"
          variant="outline"
          disabled={edit.answers.length >= 4}
          onClick={() =>
            setEdit({
              ...edit,
              answers: [...edit.answers, { answerText: "", isCorrect: false }],
            })
          }
        >
          + Thêm đáp án
        </Button>
        <label className="field">
          Giải thích
          <textarea
            maxLength={5000}
            value={edit.explanation || ""}
            onChange={(e) => setEdit({ ...edit, explanation: e.target.value })}
          />
        </label>
        <Button disabled={busy}>Lưu câu hỏi</Button>
      </form>
    </Modal>
  );
}
