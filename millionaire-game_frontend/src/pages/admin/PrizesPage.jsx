import { useLoad } from "../../lib/useLoad";
import { useState } from "react";
import { api } from "../../lib/api";
import useFormSubmission from "../../hooks/useFormSubmission.js";
import Layout from "../../components/layout/Layout.jsx";
import AdminNavigation from "../../components/layout/AdminNavigation.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Notice from "../../components/common/Notice.jsx";
import Loading from "../../components/common/Loading.jsx";
import EmptyState from "../../components/common/EmptyState.jsx";
import RetryNotice from "../../components/common/RetryNotice.jsx";
import PrizeTable from "../../components/admin/prizes/PrizeTable.jsx";
import PrizeFormDialog from "../../components/admin/prizes/PrizeFormDialog.jsx";
import "./PrizesPage.css";

export default function PrizesPage() {
  const { data, error, loading, reload } = useLoad("/prizes");
  const prizes = data?.data;
  const [edit, setEdit] = useState(null);
  const { error: problem, success, busy, submit, clearFeedback } =
    useFormSubmission({ keepSuccess: true });
  function openEditor(prize) {
    clearFeedback();
    setEdit({ ...prize, money: String(prize.money) });
  }
  function save(event) {
    const amount = Number(edit.money);
    const validationError = Number.isSafeInteger(amount) && amount > 0
      ? ""
      : "Nhập số tiền nguyên lớn hơn 0.";
    return submit(event, async () => {
      await api.put("/prizes/" + edit.currentLevel, { money: amount });
      setEdit(null);
      reload();
      return "Đã cập nhật mốc tiền thưởng.";
    }, validationError);
  }
  return (
    <Layout>
      <PageHeading title="Quản lý mốc tiền thưởng" />
      <AdminNavigation />
      <RetryNotice error={error} onRetry={reload} />
      <Notice type="success">{success}</Notice>
      {loading && <Loading />}
      {prizes?.length === 0 && <EmptyState title="Chưa có mốc tiền thưởng" />}
      {prizes?.length > 0 && (
        <PrizeTable data={prizes} onEdit={openEditor} />
      )}
      {edit && (
        <PrizeFormDialog
          edit={edit}
          setEdit={setEdit}
          problem={problem}
          save={save}
          busy={busy}
        />
      )}
    </Layout>
  );
}
