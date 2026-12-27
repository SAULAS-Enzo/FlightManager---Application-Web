import '../styles/global.css';
import { useLocation, useNavigate } from 'react-router-dom';
import { estSessionValide } from '../pages/utilisateur/service/AuthentificationService';

export default function Header() {
    const navigate = useNavigate();
    useLocation(); // Force le header à se mettre à jour à chaque changement de page

    const connecte = estSessionValide();
    const nomUtilisateur = connecte ? localStorage.getItem('pseudo') : null;

    return (
        <header>
            <button
                type="button"
                className="article-button"
                onClick={() => navigate('/home')}
            >
                <div className="header-brand">
                    <img src="../assets/img/logos/logo_avion.png" alt="" />
                    <h1>Flight manager</h1>
                </div>
            </button>

            {nomUtilisateur != null ? (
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
            )}
        </header>
    );
}
