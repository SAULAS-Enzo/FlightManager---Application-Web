import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from '../../styles/profil.module.css';
import { getUserDetails } from './service/UtilisateurService';
import { deconnecterUtilisateur, verifierSessionServeur } from './service/AuthentificationService';

function Profil() {
    const navigate = useNavigate();
    const [utilisateur, setUtilisateur] = useState(null);
    const [erreur, setErreur] = useState('');
    const [chargement, setChargement] = useState(true);

    async function handleDeconnexion() {
        await deconnecterUtilisateur();
        navigate('/connexion', { state: { message: 'Vous êtes bien déconnecté.' } });
    }

    useEffect(() => {
        async function chargerProfil() {
            try {
                let userId = localStorage.getItem('userId');
                if (!userId) {
                    const session = await verifierSessionServeur();
                    if (!session || session.id == null) {
                        navigate('/connexion', {
                            state: { message: 'Veuillez vous connecter pour accéder à votre profil.' }
                        });
                        return;
                    }
                    userId = session.id;
                }

                const donnees = await getUserDetails(userId);
                setUtilisateur(donnees);
            } catch (err) {
                if (err.sessionExpiree) {
                    navigate('/connexion', { state: { message: err.message } });
                    return;
                }
                setErreur(err.message || 'Erreur lors du chargement du profil.');
            } finally {
                setChargement(false);
            }
        }

        chargerProfil();
    }, [navigate]);

    if (chargement) {
        return <main className={styles.pageProfil}><p>Chargement du profil…</p></main>;
    }

    if (erreur) {
        return (
            <main className={styles.pageProfil}>
                <p role="alert">{erreur}</p>
                <button
                    type="button"
                    className={styles.boutonDeconnexion}
                    onClick={handleDeconnexion}
                >
                    Retour à la connexion
                </button>
            </main>
        );
    }

    return (
        <main className={styles.pageProfil}>
            <h1>Bonjour {utilisateur.nomUtilisateur}</h1>
            <section className={styles.blocProfil}>
                <h2>Mes informations</h2>
                <p>Identifiant : {utilisateur.id}</p>
                <p>Adresse e-mail : {utilisateur.adresseMail}</p>
                <p>Création du compte : {utilisateur.dateCreationCompte}</p>
            </section>

            <section className={styles.blocProfil}>
                <h2>Mes fiches</h2>
            </section>

            <button
                type="button"
                className={styles.boutonDeconnexion}
                onClick={handleDeconnexion}
            >
                Se déconnecter
            </button>
        </main>
    );
}

export default Profil;
