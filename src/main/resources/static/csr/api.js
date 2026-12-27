(function () {
	'use strict';

	async function request(url, options) {
		var reponse = await fetch(url, options);
		// session expirée : Spring Security redirige vers la page d'authentification
		if (reponse.redirected && reponse.url.indexOf('/login') !== -1)
			window.location.href = '../login';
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
		get: function (url) {
			return request(url, { method: 'GET' });
		},
		post: function (url, body) {
			return request(url, {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(body)
			});
		},
		put: function (url, body) {
			return request(url, {
				method: 'PUT',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(body)
			});
		},
		delete: function (url) {
			return request(url, { method: 'DELETE' });
		},
		afficherErreur: function (element, erreur) {
			element.textContent = erreur.message || 'Une erreur est survenue';
			element.style.display = 'block';
		}
	};
})();
