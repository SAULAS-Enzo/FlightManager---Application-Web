async function readResponse(response) {
    const body = await response.json();

    if (!response.ok) {
        throw new Error(body.message || 'Une erreur est survenue.');
    }

    return body;
}

export function deconnecterUtilisateur() {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('pseudo');
}

/**
 * Vérifie qu'un token JWT existe dans le localStorage et que sa date d'expiration (`exp`)
 * n'est pas dépassée. Si le token est expiré ou malformé, nettoie automatiquement le localStorage.
 */
export function estSessionValide() {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');

    if (!token || !userId) {
        return false;
    }

    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const payload = JSON.parse(atob(base64));

        if (payload.exp && payload.exp * 1000 <= Date.now()) {
            deconnecterUtilisateur();
            return false;
        }
        return true;
    } catch {
        deconnecterUtilisateur();
        return false;
    }
}

export async function inscrireUtilisateur({ nomUtilisateur, adresseMail, motDePasse }) {
    const response = await fetch('/req/inscription', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nomUtilisateur, adresseMail, motDePasse })
    });

    return readResponse(response);
}

export async function connecterUtilisateur({ nomUtilisateur, motDePasse }) {
    const response = await fetch('/req/connexion', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: new URLSearchParams({ nomUtilisateur, motDePasse })
    });

    const data = await readResponse(response);
    localStorage.setItem('token', data.token);
    localStorage.setItem('userId', data.id);
    localStorage.setItem('pseudo', data.nomUtilisateur);
    return data;
}
