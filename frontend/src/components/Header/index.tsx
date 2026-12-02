import { Link, NavLink } from 'react-router';
import styles from './styles.module.css';

const links = [
  { to: '/', label: 'Estoque', end: true },
  { to: '/categorias', label: 'Categorias', end: false },
];

const upcoming = ['Vendas', 'Relatórios'];

export function Header() {
  return (
    <header className={styles.header}>
      <Link className={styles.brand} to='/'>
        PerfumeHub
      </Link>

      <nav className={styles.menu} aria-label='Menu principal'>
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            end={link.end}
            className={({ isActive }) =>
              isActive ? `${styles.menuItem} ${styles.active}` : styles.menuItem
            }
          >
            {link.label}
          </NavLink>
        ))}

        {upcoming.map((label) => (
          <span
            key={label}
            className={`${styles.menuItem} ${styles.upcoming}`}
            aria-disabled='true'
            title='Em breve'
          >
            {label}
            <small>Em breve</small>
          </span>
        ))}
      </nav>
    </header>
  );
}
