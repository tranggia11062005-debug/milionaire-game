import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Layout from "../../components/layout/Layout.jsx";
import Notice from "../../components/common/Notice.jsx";
import PageHeading from "../../components/common/PageHeading.jsx";
import ProfileForm from "../../components/profile/ProfileForm.jsx";
import ChangePasswordForm from "../../components/profile/ChangePasswordForm.jsx";
import { useAuth } from "../../context/auth";
import { api } from "../../lib/api";
import useFormSubmission, {
  passwordConfirmationError,
} from "../../hooks/useFormSubmission.js";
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
  const { error, success, busy, submit } = useFormSubmission();

  function save(event) {
    return submit(event, async () => {
      const { data } = await api.put("/users/profile", values);
      setUser(data.data);
      setValues(profileFields(data.data));
      return data.message;
    });
  }

  function change(event) {
    return submit(
      event,
      async () => {
        await api.put("/auth/change-password", password);
        clearSession();
        go("/login", { replace: true, state: { passwordChanged: true } });
      },
      passwordConfirmationError(password.newPassword, password.confirmPassword),
    );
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
