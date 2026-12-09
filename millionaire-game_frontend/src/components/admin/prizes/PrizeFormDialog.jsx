import Modal from "../../common/Modal.jsx";
import Notice from "../../common/Notice.jsx";
import Field from "../../common/Field.jsx";
import Button from "../../common/Button.jsx";
export default function PrizeFormDialog({ edit, setEdit, problem, save, busy }) {
  return (
    <Modal title={"Mốc thưởng câu " + edit.level} onClose={() => setEdit(null)} busy={busy}>
      <form className="form" onSubmit={save}>
        <Notice>{problem}</Notice>
        <Field
          label="Số tiền (VND)"
          type="number"
          min="0"
          max={Number.MAX_SAFE_INTEGER}
          step="1"
          required
          disabled={busy}
          value={edit.money}
          onChange={(e) => setEdit({ ...edit, money: e.target.value })}
        />
        <Button disabled={busy}>Lưu mốc thưởng</Button>
      </form>
    </Modal>
  );
}
