import { useLoad } from "../../lib/useLoad";
import { useState } from "react";
import { api, message } from "../../lib/api";
import Layout from "../../components/layout/Layout.jsx";
import AdminNavigation from "../../components/layout/AdminNavigation.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import Notice from "../../components/common/Notice.jsx";
import Loading from "../../components/common/Loading.jsx";
import EmptyState from "../../components/common/EmptyState.jsx";
import Button from "../../components/common/Button.jsx";
import PrizeTable from "../../components/admin/prizes/PrizeTable.jsx";
import PrizeFormDialog from "../../components/admin/prizes/PrizeFormDialog.jsx";
import "./PrizesPage.css";

export default function PrizesPage() {
  const { data, error, loading, reload } = useLoad("/prizes");
  const prizes = data?.data;
  const [edit, setEdit] = useState(null);
  const [problem, setProblem] = useState("");
  const [success, setSuccess] = useState("");
  const [busy, setBusy] = useState(false);
  function openEditor(prize) {
    setProblem("");
    setSuccess("");
    setEdit({ ...prize, money: String(prize.money) });
  }
  async function save(e) {
    e.preventDefault();
    setProblem("");
    const amount = Number(edit.money);
    if (!Number.isSafeInteger(amount) || amount <= 0) {
      setProblem("Nhập số tiền nguyên lớn hơn 0.");
      return;
    }
    setBusy(true);
    try {
      await api.put("/prizes/" + edit.currentLevel, {
        money: amount,
      });
      setEdit(null);
      setSuccess("Đã cập nhật mốc tiền thưởng.");
      reload();
    } catch (e) {
      setProblem(message(e));
    } finally {
      setBusy(false);
    }
  }
  return (
    <Layout>
      <PageHeading title="Quản lý mốc tiền thưởng" />
      <AdminNavigation />
      {error && (
        <>
          <Notice>{error}</Notice>
          <Button type="button" onClick={reload}>Tải lại</Button>
        </>
      )}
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
