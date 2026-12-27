import styles from '../../styles/encyclopedie.module.css';
import Menu from './components/menu';

export default function EncyclopedieHome() {
    return (
        <main className={styles.encyclopedieLayout}>
            <Menu />
            <section>
                <h1>Mes favoris</h1>
            </section>
        </main>
    );
}
