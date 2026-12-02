import { Outlet } from 'react-router';
import { Header } from '../../components/Header';
import styles from './styles.module.css';

export function MainTemplate() {
  return (
    <div className={styles.app}>
      <Header />
      <main className={styles.content}>
        <Outlet />
      </main>
    </div>
  );
}
