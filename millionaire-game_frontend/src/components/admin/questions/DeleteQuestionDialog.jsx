import Modal from "../../common/Modal.jsx";
import Notice from "../../common/Notice.jsx";
import Button from "../../common/Button.jsx";
export default function DeleteQuestionDialog({
  remove,
  setRemove,
  problem,
  busy,
  del,
}) {
  return (
    <Modal title="Xóa câu hỏi?" onClose={() => setRemove(null)} busy={busy}>
      <Notice>{problem}</Notice>
      <p>{remove.content}</p>
      <p>
        Câu hỏi sẽ ngừng xuất hiện trong phiên mới. Lịch sử đã chơi vẫn được
        giữ.
      </p>
      <Button variant="danger" disabled={busy} onClick={del}>
        Xác nhận xóa
      </Button>
    </Modal>
  );
}
