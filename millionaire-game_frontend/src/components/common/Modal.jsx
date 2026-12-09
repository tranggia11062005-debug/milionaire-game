import { useEffect, useRef } from "react";
import Button from "./Button.jsx";
import "./Modal.css";

export default function Modal({ title, children, onClose, busy }) {
  const dialog = useRef(null);
  useEffect(() => {
    const element = dialog.current;
    element.showModal();
    return () => element.close();
  }, []);

  return (
    <dialog
      ref={dialog}
      className="panel admin-dialog"
      aria-label={title}
      onCancel={(event) => {
        event.preventDefault();
        if (!busy) onClose();
      }}
    >
      <div className="admin-dialog-heading">
        <h2>{title}</h2>
        <Button type="button" variant="outline small" onClick={onClose} disabled={busy}>
          Đóng
        </Button>
      </div>
      {children}
    </dialog>
  );
}
