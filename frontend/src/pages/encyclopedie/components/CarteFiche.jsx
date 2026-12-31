import styles from '../../../styles/encyclopedie.module.css';

/**
 * Formate une date ISO (`YYYY-MM-DD`) au format français lisible (`JJ mois AAAA`).
 *
 * @param {string} dateIso - La date brute reçue du backend (ex. `"2026-12-31"`).
 * @returns {string} La date formatée en français.
 */
function formaterDate(dateIso) {
    if (!dateIso) {
        return 'Date inconnue';
    }
    const date = new Date(`${dateIso}T00:00:00`);
    if (Number.isNaN(date.getTime())) {
        return dateIso;
    }
    return date.toLocaleDateString('fr-FR', {
        day: '2-digit',
        month: 'long',
        year: 'numeric'
    });
}

/**
 * Carte cliquable présentant un aperçu miniature du PDF d'une fiche encyclopédique
 * ainsi que son titre, sa description, son auteur et sa date d'ajout.
 * Un clic n'importe où sur la carte ouvre le PDF complet dans un nouvel onglet.
 *
 * @param {Object} props - Propriétés du composant.
 * @param {Object} props.fiche - L'objet fiche renvoyé par `/api/encyclopedie/fiches/{id}`.
 */
export default function CarteFiche({ fiche }) {
    // Passe par l'endpoint dédié sans accent (/api/encyclopedie/fiches/{id}/pdf) pour éviter tout souci de proxy UTF-8
    const urlPdf = fiche.idFiche != null
        ? `/api/encyclopedie/fiches/${fiche.idFiche}/pdf`
        : (fiche.cheminPDF ? encodeURI(fiche.cheminPDF) : '#');
    const urlApercuPdf = `${urlPdf}#page=1&toolbar=0&navpanes=0&scrollbar=0&view=FitH`;
    const nomAuteur = fiche.auteur?.nomUtilisateur || 'IVAO / Officiel';

    return (
        <a
            href={urlPdf}
            target="_blank"
            rel="noopener noreferrer"
            className={styles.carteFiche}
            title={`Ouvrir « ${fiche.titre} » dans un nouvel onglet`}
        >
            {/* Zone d'aperçu miniature de la 1re page du PDF */}
            <div className={styles.apercuConteneur}>
                <iframe
                    src={urlApercuPdf}
                    title={`Aperçu PDF de ${fiche.titre}`}
                    className={styles.apercuPdf}
                    tabIndex={-1}
                />
                <span className={styles.badgeOuvrir}>Ouvrir le PDF ↗</span>
            </div>

            {/* Contenu textuel de la fiche */}
            <div className={styles.corpsCarte}>
                <h2 className={styles.titreCarte}>{fiche.titre}</h2>
                <p className={styles.descriptionCarte}>{fiche.description}</p>

                <div className={styles.metaCarte}>
                    <span>👤 {nomAuteur}</span>
                    <span>📅 {formaterDate(fiche.dateAjout)}</span>
                </div>
            </div>
        </a>
    );
}
