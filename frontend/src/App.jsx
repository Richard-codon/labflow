import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import NavBar from './components/NavBar';
import TestCasesPage from './pages/TestCasesPage';
import TestCaseFormPage from './pages/TestCaseFormPage';

function App() {
  return (
    <BrowserRouter>
      <NavBar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/testcases" replace />} />
          <Route path="/testcases" element={<TestCasesPage />} />
          <Route path="/testcases/new" element={<TestCaseFormPage />} />
          <Route path="/testcases/:id/edit" element={<TestCaseFormPage />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

export default App;
