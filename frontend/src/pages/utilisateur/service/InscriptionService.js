async function readResponse(response) {
    const body = await response.json();

    if (!response.ok) {
        throw new Error(body.message || 'Une erreur est survenue.');
    }

    return body;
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

export function deconnecterUtilisateur() {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('pseudo');
}

