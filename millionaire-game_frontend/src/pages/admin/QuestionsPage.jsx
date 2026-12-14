import { useState } from "react";
import { useLoad } from "../../lib/useLoad";
import { api } from "../../lib/api";
import useFormSubmission from "../../hooks/useFormSubmission.js";
import Layout from "../../components/layout/Layout.jsx";
import AdminNavigation from "../../components/layout/AdminNavigation.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Button from "../../components/common/Button.jsx";
import QuestionFilters from "../../components/admin/questions/QuestionFilters.jsx";
import Notice from "../../components/common/Notice.jsx";
import Loading from "../../components/common/Loading.jsx";
import QuestionTable from "../../components/admin/questions/QuestionTable.jsx";
import QuestionFormDialog from "../../components/admin/questions/QuestionFormDialog.jsx";
import DeleteQuestionDialog from "../../components/admin/questions/DeleteQuestionDialog.jsx";
import "./QuestionsPage.css";

function blankQuestion(difficultyId) {
  return {
    content: "",
    difficultyId,
    category: "",
    explanation: "",
    answers: Array.from({ length: 4 }, (_, index) => ({
      answerText: "",
      isCorrect: index === 0,
    })),
  };
}

export default function QuestionsPage() {
  const [search, setSearch] = useState("");
  const [diff, setDiff] = useState("");
  const [category, setCategory] = useState("");
  const [page, setPage] = useState(0);
  const params = new URLSearchParams({ search, category, page });
  if (diff) params.set("difficultyId", diff);
  const { data, error, loading, reload } = useLoad("/questions?" + params);
  const catalog = useLoad("/difficulties");
  const difficulties = catalog.data?.data ?? [];
  const [edit, setEdit] = useState(null);
  const [remove, setRemove] = useState(null);
  const { error: problem, success, busy, submit, run, clearFeedback } =
    useFormSubmission({ keepSuccess: true });
  function openEditor(question) {
    clearFeedback();
    setEdit(structuredClone(question));
  }
  function confirmRemoval(question) {
    clearFeedback();
    setRemove(question);
  }
  function save(event) {
    return submit(event, async () => {
      const { data: result } = await api[edit.questionId ? "put" : "post"](
        "/questions" + (edit.questionId ? "/" + edit.questionId : ""),
        {
          content: edit.content,
          difficultyId: edit.difficultyId,
          category: edit.category,
          explanation: edit.explanation,
          answers: edit.answers.map(({ answerText, isCorrect }) => ({
            answerText,
            isCorrect,
          })),
        },
      );
      setEdit(null);
      setPage(0);
      reload();
      return result.message;
    });
  }
  function del() {
    return run(async () => {
      await api.delete("/questions/" + remove.questionId);
      setRemove(null);
      setPage(0);
      reload();
      return "Đã xóa câu hỏi khỏi ngân hàng.";
    });
  }
  return (
    <Layout>
      <PageHeading title="Quản lý câu hỏi" />
      <AdminNavigation />
      <div className="question-toolbar">
        <Button
          type="button"
          disabled={!difficulties.length}
          onClick={() => openEditor(blankQuestion(difficulties[0].difficultyId))}
        >
          + Thêm câu hỏi
        </Button>
      </div>
      <QuestionFilters
        search={search}
        setSearch={setSearch}
        diff={diff}
        setDiff={setDiff}
        category={category}
        setCategory={setCategory}
        difficulties={difficulties}
        setPage={setPage}
      />
      <Notice>{error}</Notice>
      <Notice>{catalog.error}</Notice>
      <Notice type="success">{success}</Notice>
      {loading ? (
        <Loading />
      ) : data?.data && (
        <QuestionTable
          data={data.data}
          setPage={setPage}
          onEdit={openEditor}
          onRemove={confirmRemoval}
          canEdit={difficulties.length > 0}
        />
      )}
      {edit && (
        <QuestionFormDialog
          edit={edit}
          setEdit={setEdit}
          difficulties={difficulties}
          problem={problem}
          busy={busy}
          save={save}
        />
      )}
      {remove && (
        <DeleteQuestionDialog
          remove={remove}
          setRemove={setRemove}
          problem={problem}
          busy={busy}
          del={del}
        />
      )}
    </Layout>
  );
}
