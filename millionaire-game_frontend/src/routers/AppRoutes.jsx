import { Route, Routes } from "react-router-dom";
import HomePage from "../pages/public/HomePage.jsx";
import GuidePage from "../pages/public/GuidePage.jsx";
import NewsPage from "../pages/public/NewsPage.jsx";
import ArticlePage from "../pages/public/ArticlePage.jsx";
import NotFoundPage from "../pages/public/NotFoundPage.jsx";
import LoginPage from "../pages/auth/LoginPage.jsx";
import RegisterPage from "../pages/auth/RegisterPage.jsx";
import ForgotPasswordPage from "../pages/auth/ForgotPasswordPage.jsx";
import ResetPasswordPage from "../pages/auth/ResetPasswordPage.jsx";
import ProfilePage from "../pages/player/ProfilePage.jsx";
import LobbyPage from "../pages/player/LobbyPage.jsx";
import GamePage from "../pages/player/GamePage.jsx";
import ResultPage from "../pages/player/ResultPage.jsx";
import HistoryPage from "../pages/player/HistoryPage.jsx";
import HistoryDetailPage from "../pages/player/HistoryDetailPage.jsx";
import RankingsPage from "../pages/player/RankingsPage.jsx";
import UsersPage from "../pages/admin/UsersPage.jsx";
import QuestionsPage from "../pages/admin/QuestionsPage.jsx";
import PrizesPage from "../pages/admin/PrizesPage.jsx";
import AdminHistoryPage from "../pages/admin/AdminHistoryPage.jsx";
import DashboardPage from "../pages/admin/DashboardPage.jsx";
import ProtectedRoute from "./ProtectedRoute.jsx";
import QuestionImportPage from "../pages/admin/QuestionImportPage.jsx";
export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/guide" element={<GuidePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/reset-password" element={<ResetPasswordPage />} />
      <Route
        path="/profile"
        element={
          <ProtectedRoute>
            <ProfilePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/lobby"
        element={
          <ProtectedRoute player>
            <LobbyPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/play/:id"
        element={
          <ProtectedRoute player>
            <GamePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/result/:id"
        element={
          <ProtectedRoute player>
            <ResultPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/history"
        element={
          <ProtectedRoute player>
            <HistoryPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/history/:id"
        element={
          <ProtectedRoute player>
            <HistoryDetailPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/rankings"
        element={
          <ProtectedRoute>
            <RankingsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/import"
        element={
          <ProtectedRoute admin>
            <QuestionImportPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin"
        element={
          <ProtectedRoute admin>
            <DashboardPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/history"
        element={
          <ProtectedRoute admin>
            <AdminHistoryPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/history/:id"
        element={
          <ProtectedRoute admin>
            <HistoryDetailPage admin />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/prizes"
        element={
          <ProtectedRoute admin>
            <PrizesPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/questions"
        element={
          <ProtectedRoute admin>
            <QuestionsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/users"
        element={
          <ProtectedRoute admin>
            <UsersPage />
          </ProtectedRoute>
        }
      />
      <Route path="/news" element={<NewsPage />} />
      <Route path="/news/:slug" element={<ArticlePage />} />
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
