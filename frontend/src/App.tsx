import { BrowserRouter, Route, Routes } from 'react-router';
import { ToastProvider } from './contexts/ToastContext';
import { Categories } from './pages/Categories';
import { Inventory } from './pages/Inventory';
import { NotFound } from './pages/NotFound';
import { MainTemplate } from './templates/MainTemplate';
import './styles/theme.css';
import './styles/global.css';

export default function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <Routes>
          <Route element={<MainTemplate />}>
            <Route index element={<Inventory />} />
            <Route path='categorias' element={<Categories />} />
            <Route path='*' element={<NotFound />} />
          </Route>
        </Routes>
      </ToastProvider>
    </BrowserRouter>
  );
}
