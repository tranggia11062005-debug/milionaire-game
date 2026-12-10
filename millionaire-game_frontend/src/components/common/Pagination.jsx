import Button from "./Button.jsx";
export default function Pagination({ page, total, onChange }) {
  return (
    <div className="pagination">
      <Button
        variant="outline small"
        disabled={!page}
        onClick={() => onChange(page - 1)}
      >
        Trước
      </Button>
      <span>
        Trang {page + 1} / {Math.max(1, total || 1)}
      </span>
      <Button
        variant="outline small"
        disabled={page + 1 >= (total || 1)}
        onClick={() => onChange(page + 1)}
      >
        Sau
      </Button>
    </div>
  );
}
