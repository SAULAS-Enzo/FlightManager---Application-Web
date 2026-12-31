import { useEffect, useState } from 'react';
import styles from '../../styles/encyclopedie.module.css';
import Menu from './components/menu';
import CarteFiche from './components/CarteFiche';
import { getFicheById, getFichesPubliques } from './service/EncyclopedieService';

/**
 * Page principale de l'encyclopédie affichant le menu latéral et les fiches PDF sous forme de cartes.
 */
export default function EncyclopedieHome() {
    const [fiches, setFiches] = useState([]);
    const [chargement, setChargement] = useState(true);
    const [erreur, setErreur] = useState('');

    useEffect(() => {
        async function chargerFiches() {
            try {
                // Charge toutes les fiches publiques ; repli sur la fiche #1 si nécessaire
                const liste = await getFichesPubliques();
                if (Array.isArray(liste) && liste.length > 0) {
                    setFiches(liste);
                } else {
                    const ficheUn = await getFicheById(1);
                    setFiches(ficheUn ? [ficheUn] : []);
                }
            } catch (err) {
                setErreur(err.message || 'Impossible de récupérer les fiches.');
            } finally {
                setChargement(false);
            }
        }

        chargerFiches();
    }, []);

    return (
        <main className={styles.encyclopedieLayout}>
            <Menu />
            <section className={styles.contenuEncyclopedie}>
                <h1 className={styles.titreSection}>Fiches de l'encyclopédie</h1>

                {chargement && <p>Chargement des fiches PDF…</p>}
                {erreur && <p className={styles.messageErreur} role="alert">{erreur}</p>}

                {!chargement && !erreur && fiches.length === 0 && (
                    <p>Aucune fiche disponible pour le moment.</p>
                )}

                <div className={styles.grilleFiches}>
                    {fiches.map((fiche) => (
                        <CarteFiche key={fiche.idFiche} fiche={fiche} />
                    ))}
                </div>
            </section>
        </main>
    );
}
