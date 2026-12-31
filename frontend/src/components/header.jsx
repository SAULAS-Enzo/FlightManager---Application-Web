import '../styles/global.css';
// import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
// import { useLocation, useNavigate } from 'react-router-dom';
// import { estSessionValide } from '../pages/utilisateur/service/AuthentificationService';
// import { estSessionValide, verifierSessionServeur } from '../pages/utilisateur/service/AuthentificationService';

export default function Header() {
    const navigate = useNavigate();
    // const location = useLocation();
    /* const [, setNomUtilisateur] = useState(() =>
        estSessionValide() ? localStorage.getItem('pseudo') : null
    ); */

    /* useEffect(() => {
        const pseudoLocal = estSessionValide() ? localStorage.getItem('pseudo') : null;
        setNomUtilisateur(pseudoLocal);

        if (pseudoLocal) {
            verifierSessionServeur().then((session) => {
                if (!session) {
                    setNomUtilisateur(null);
                } else if (session.nomUtilisateur) {
                    setNomUtilisateur(session.nomUtilisateur);
                }
            });
        }
    }, [location.pathname]); */

    return (
        <header>
            <button
                type="button"
                className="logo-button"
                onClick={() => navigate('/home')}
            >
                <div className="header-brand">
                    <img src="../assets/img/logos/logo_avion.png" alt="" />
                    <h1>Flight manager</h1>
                </div>
            </button>

            {/* {nomUtilisateur != null ? (
                <div>
                    <button
                        type="button"
                        className="user-button"
                        onClick={() => navigate('/profil')}
                    >
                        <img src="../assets/img/icons/pilote.png" alt="Profil" />
                        <p>{nomUtilisateur}</p>
                    </button>
                </div>
            ) : (
                <div>
                    <button
                        type="button"
                        className="user-button"
                        onClick={() => navigate('/connexion')}
                    >
                        <img src="../assets/img/icons/utilisateur.png" alt="Profil" />
                        <p>Se connecter</p>
                    </button>
                </div>
            )} */}
        </header>
    );
}
