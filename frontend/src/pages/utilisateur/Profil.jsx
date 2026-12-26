import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getUserDetails } from './service/UtilisateurService';
import { deconnecterUtilisateur } from './service/InscriptionService';

function Profil() {
    const navigate = useNavigate();
    const [utilisateur, setUtilisateur] = useState(null);
    const [erreur, setErreur] = useState('');
    const [chargement, setChargement] = useState(true);

     function handleDeconnexion() {
        deconnecterUtilisateur();
        navigate('/connexion', { state: { message: 'Vous êtes bien déconnecté.' }});
    }

    useEffect(() => {
        const userId = localStorage.getItem('userId');
        const token = localStorage.getItem('token');

        if (!userId || !token) {
            navigate('/connexion');
            return;
        }

        async function chargerProfil() {
            try {
                const donnees = await getUserDetails(userId);
                setUtilisateur(donnees);
            } catch (err) {
                setErreur(err.message || 'Erreur lors du chargement du profil.');
            } finally {
                setChargement(false);
            }
        }

        chargerProfil();
    }, [navigate]);

    if (chargement) {
        return <main><p>Chargement du profil…</p></main>;
    }

    if (erreur) {
        return <main><p role="alert">{erreur}</p></main>;
    }

     return (
        <main>
            <h1>Bonjour {utilisateur.nomUtilisateur}</h1>
            <p>Identifiant : {utilisateur.id}</p>
            <p>Adresse e-mail : {utilisateur.adresseMail}</p>

            <button
                type="button"
                className="bouton-se-connecter"
                onClick={handleDeconnexion}
            >
                Se déconnecter
            </button>
        </main>
    );
}

export default Profil;