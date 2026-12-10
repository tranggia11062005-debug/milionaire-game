import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Layout from "../../components/layout/Layout.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import ProfileForm from "../../components/profile/ProfileForm.jsx";
import ChangePasswordForm from "../../components/profile/ChangePasswordForm.jsx";
import { useAuth } from "../../context/auth";
import { api, message } from "../../lib/api";
import "./ProfilePage.css";

function profileFields(user) {
  return {
    fullName: user.fullName,
    email: user.email,
    phone: user.phone ?? "",
  };
}

export default function ProfilePage() {
  const { user, setUser, clearSession } = useAuth();
  const go = useNavigate();
  const [values, setValues] = useState(() => profileFields(user));
  const [password, setPassword] = useState({
    currentPassword: "",
    newPassword: "",
    confirmPassword: "",
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [busy, setBusy] = useState(false);

  async function save(event) {
    event.preventDefault();
    setError("");
    setSuccess("");
    setBusy(true);
    try {
      const { data } = await api.put("/users/profile", values);
      setUser(data.data);
      setValues(profileFields(data.data));
      setSuccess(data.message);
    } catch (error) {
      setError(message(error));
    } finally {
      setBusy(false);
    }
  }

  async function change(event) {
    event.preventDefault();
    setError("");
    setSuccess("");
    if (password.newPassword !== password.confirmPassword) {
      setError("Mật khẩu xác nhận chưa khớp.");
      return;
    }
    setBusy(true);
    try {
      await api.put("/auth/change-password", password);
      clearSession();
      go("/login", { replace: true, state: { passwordChanged: true } });
    } catch (error) {
      setError(message(error));
    } finally {
      setBusy(false);
    }
  }

  return (
    <Layout>
      <PageHeading title="Hồ sơ của tôi" description={"@" + user.username} />
      <Notice>{error}</Notice>
      <Notice type="success">{success}</Notice>
      <div className="profile-forms">
        <ProfileForm
          values={values}
          setValues={setValues}
          save={save}
          busy={busy}
        />
        <ChangePasswordForm
          password={password}
          setPassword={setPassword}
          change={change}
          busy={busy}
        />
      </div>
    </Layout>
  );
}
