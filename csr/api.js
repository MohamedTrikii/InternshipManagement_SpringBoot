(function () {
	'use strict';

	// utilisateur connecté : {token, id, role, nom}, conservé jusqu'à la fermeture de l'onglet
	function utilisateur() {
		return JSON.parse(sessionStorage.getItem('utilisateur'));
	}

	function deconnecter() {
		sessionStorage.removeItem('utilisateur');
		window.location.href = 'login.html';
	}

	async function request(chemin, options) {
		var u = utilisateur();
		options.headers = options.headers || {};
		// chaque appel envoie le jeton JWT : l'API ne garde pas de session
		if (u)
			options.headers['Authorization'] = 'Bearer ' + u.token;

		var reponse;
		try {
			// l'adresse et le port de l'API viennent de config.js
			reponse = await fetch(window.API_URL + chemin, options);
		} catch (e) {
			throw new Error('API injoignable : ' + window.API_URL);
		}
		// jeton absent ou expiré : retour à la page d'authentification
		if (reponse.status === 401 && chemin !== '/api/auth/login')
			deconnecter();
		var texte = await reponse.text();
		var donnees = null;

		if (texte) {
			try {
				donnees = JSON.parse(texte);
			} catch (e) {
				donnees = texte;
			}
		}

		if (!reponse.ok) {
			var message = donnees && donnees.message
				? donnees.message
				: 'Erreur HTTP ' + reponse.status;
			if (donnees && donnees.erreurs) {
				var details = Object.keys(donnees.erreurs).map(function (champ) {
					return champ + ' : ' + donnees.erreurs[champ];
				});
				message += ' - ' + details.join(', ');
			}
			var erreur = new Error(message);
			erreur.statut = reponse.status;
			erreur.donnees = donnees;
			throw erreur;
		}
		return donnees;
	}

	window.CsrApi = {
		connecter: function (username, password) {
			return this.post('/api/auth/login', { username: username, password: password })
				.then(function (reponse) {
					sessionStorage.setItem('utilisateur', JSON.stringify(reponse));
					return reponse;
				});
		},
		deconnecter: deconnecter,
		// utilisateur connecté avec ce rôle, sinon retour à la page d'authentification
		exigerRole: function (role) {
			var u = utilisateur();
			if (u && u.role === role)
				return u;
			deconnecter();
			return null;
		},
		get: function (chemin) {
			return request(chemin, { method: 'GET' });
		},
		post: function (chemin, body) {
			return request(chemin, {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(body)
			});
		},
		put: function (chemin, body) {
			return request(chemin, {
				method: 'PUT',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(body)
			});
		},
		delete: function (chemin) {
			return request(chemin, { method: 'DELETE' });
		},
		afficherErreur: function (element, erreur) {
			element.textContent = erreur.message || 'Une erreur est survenue';
			element.style.display = 'block';
		}
	};
})();
