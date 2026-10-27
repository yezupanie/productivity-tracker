import { Route, Routes } from 'react-router-dom';
import Layout from './components/Layout.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import ResourcePage from './components/ResourcePage.jsx';
import { RESOURCES } from './config/resources.js';
import HomePage from './pages/HomePage.jsx';
import LoginPage from './pages/LoginPage.jsx';
import RegisterPage from './pages/RegisterPage.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/" element={<HomePage />} />

          <Route
            path="/tasks"
            element={<ResourcePage key="tasks" config={RESOURCES.tasks} />}
          />

          <Route
            path="/goals"
            element={<ResourcePage key="goals" config={RESOURCES.goals} />}
          />

          <Route
            path="/time-blocks"
            element={
              <ResourcePage
                key="timeBlocks"
                config={RESOURCES.timeBlocks}
              />
            }
          />

          <Route
            path="/activity-logs"
            element={
              <ResourcePage
                key="activityLogs"
                config={RESOURCES.activityLogs}
              />
            }
          />
        </Route>
      </Route>
    </Routes>
  );
}