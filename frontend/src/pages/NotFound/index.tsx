import { Link } from 'react-router';
import { useDocumentTitle } from '../../hooks/useDocumentTitle';
import styles from './styles.module.css';

export function NotFound() {
  useDocumentTitle('Página não encontrada');

  return (
    <section className={styles.notFound} aria-labelledby='not-found-title'>
      <h1 id='not-found-title'>Página não encontrada</h1>
      <p>O endereço acessado não existe.</p>
      <Link to='/'>Voltar para o estoque</Link>
    </section>
  );
}
