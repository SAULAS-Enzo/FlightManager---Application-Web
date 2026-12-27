import styles from '../styles/home.module.css';
import { useNavigate } from 'react-router-dom';

function Navigation() {
    const navigate = useNavigate();

    return (
        <button
            type="button"
            className={styles.articleButton}
            onClick={() => navigate('/navigation')}
        >
            <article className={styles.carte}>
                <h1>NAVIGATION</h1>
                <img src="../assets/img/icons/aeroport2.png" alt="Navigation" />
                <h2>Créer, importer, exporter et enregistrer son plan de vol</h2>
                <br />
                <p>Possède tous les outils nécessaires à la réalisation d'un plan de vol :</p>
                <ul>
                    <li>Spécifications de l'avion</li>
                    <li>Communication avec les ATC</li>
                    <li>Informations météorologiques actuelles</li>
                    <li>Route à suivre &amp; radiocommunications</li>
                    <li>Et encore d'autres informations à importer</li>
                </ul>
            </article>
        </button>
    );
}

function Encyclopedie() {
    const navigate = useNavigate();

    return (
        <button
            type="button"
            className={styles.articleButton}
            onClick={() => navigate('/encyclopedie')}
        >
            <article className={styles.carte}>
                <h1>ENCYCLOPEDIE</h1>
                <img src="../assets/img/icons/reserver-un-avion.png" alt="Encyclopédie" />
                <h2>Apprendre, marquer, enregistrer des fiches existantes.</h2>
                <br />
                <p>Réunit l'ensemble des fiches courtes pour chaque sujet :</p>
                <ul>
                    <li>Accéder aux fiches existantes provenant des ressources d'IVAO</li>
                    <li>Ajouter ses propres fiches au format PDF</li>
                    <li>Ajouter des fiches à ses favoris</li>
                    <li>Marquer des fiches comprenant des erreurs</li>
                </ul>
            </article>
        </button>
    );
}

function Quizz() {
    const navigate = useNavigate();

    return (
        <button
            type="button"
            className={styles.articleButton}
            onClick={() => navigate('/quizz')}
        >
            <article className={styles.carte}>
                <h1>QUIZZ</h1>
                <img src="../assets/img/icons/passeport.png" alt="Quizz" />
                <h2>Tester ses connaissances pour se préparer aux examens IVAO</h2>
                <p>Réunit un ensemble de quizz pour tester ses connaissances et se préparer au mieux aux examens d'IVAO.</p>
                <p>Ceci grâce à une série de QCM déjà faits pour chaque thématique et pour chaque examen de FS3 à PP.</p>
            </article>
        </button>
    );
}

export default function Home() {
    return (
        <main className={styles.homeMain}>
            <Navigation />
            <Encyclopedie />
            <Quizz />
        </main>
    );
}
