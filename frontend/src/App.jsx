import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import NavBar from './components/NavBar';
import DashboardPage from './pages/DashboardPage';
import TestCasesPage from './pages/TestCasesPage';
import TestCaseFormPage from './pages/TestCaseFormPage';
import ExecutionsPage from './pages/ExecutionsPage';
import DefectsPage from './pages/DefectsPage';
import DefectFormPage from './pages/DefectFormPage';

function App() {
  return (
    <BrowserRouter>
      <NavBar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/testcases" element={<TestCasesPage />} />
          <Route path="/testcases/new" element={<TestCaseFormPage />} />
          <Route path="/testcases/:id/edit" element={<TestCaseFormPage />} />
          <Route path="/executions" element={<ExecutionsPage />} />
          <Route path="/defects" element={<DefectsPage />} />
          <Route path="/defects/new" element={<DefectFormPage />} />
          <Route path="/defects/:id/edit" element={<DefectFormPage />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

export default App;
