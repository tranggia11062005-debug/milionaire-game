import Button from "../../common/Button.jsx";
import EmptyState from "../../common/EmptyState.jsx";
import Pagination from "../../common/Pagination.jsx";
export default function QuestionTable({
  data,
  setPage,
  onEdit,
  onRemove,
  canEdit,
}) {
  if (!data.content.length) {
    return (
      <EmptyState title="Không tìm thấy câu hỏi">
        Thử đổi bộ lọc hoặc thêm câu hỏi mới.
      </EmptyState>
    );
  }
  return (
    <div className="panel question-results">
      <div className="question-table">
        <table aria-label="Danh sách câu hỏi">
          <thead>
            <tr>
              <th>ID</th>
              <th>Câu hỏi</th>
              <th>Mức độ</th>
              <th>Danh mục</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {data.content.map((q) => (
              <tr key={q.questionId}>
                <td>{q.questionId}</td>
                <td>{q.content}</td>
                <td>{q.difficulty}</td>
                <td>{q.category}</td>
                <td>
                  <div className="actions">
                    <Button
                      variant="outline small"
                      disabled={!canEdit}
                      onClick={() => onEdit(q)}
                    >
                      Sửa
                    </Button>
                    <Button
                      variant="danger small"
                      onClick={() => onRemove(q)}
                    >
                      Xóa
                    </Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {data.totalPages > 1 && (
        <Pagination page={data.number} total={data.totalPages} onChange={setPage} />
      )}
    </div>
  );
}
