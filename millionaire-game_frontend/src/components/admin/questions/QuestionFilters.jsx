import Field from "../../common/Field.jsx";

export default function QuestionFilters({
  search,
  setSearch,
  diff,
  setDiff,
  category,
  setCategory,
  difficulties,
  setPage,
}) {
  return (
    <div className="question-filters">
      <Field
        label="Tìm câu hỏi"
        placeholder="Nhập nội dung câu hỏi"
        maxLength={100}
        value={search}
        onChange={(e) => {
          setSearch(e.target.value);
          setPage(0);
        }}
      />
      <label className="field">
        <span>Mức độ</span>
        <select
          value={diff}
          onChange={(e) => {
            setDiff(e.target.value);
            setPage(0);
          }}
        >
          <option value="">Tất cả mức độ</option>
          {difficulties.map(({ difficultyId, levelName }) => (
            <option key={difficultyId} value={difficultyId}>{levelName}</option>
          ))}
        </select>
      </label>
      <Field
        label="Danh mục"
        placeholder="Nhập tên danh mục"
        maxLength={100}
        value={category}
        onChange={(e) => {
          setCategory(e.target.value);
          setPage(0);
        }}
      />
    </div>
  );
}
