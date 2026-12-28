(function () {
	var api = window.CsrApi;
	var erreur = document.getElementById('erreur');

	document.getElementById('login-form').addEventListener('submit', function (event) {
		event.preventDefault();
		api.connecter(document.getElementById('username').value, document.getElementById('password').value)
			.then(function (utilisateur) {
				// chaque rôle a sa page ; l'espace enseignant existe seulement en SSR
				if (utilisateur.role === 'ETUDIANT')
					window.location.href = 'index.html';
				else if (utilisateur.role === 'ADMIN')
					window.location.href = 'admin-stats.html';
				else
					window.location.href = window.API_URL + '/accueil';
			}).catch(function (e) {
				api.afficherErreur(erreur, e);
			});
	});
})();
