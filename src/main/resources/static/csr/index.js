(function () {
	var params = new URLSearchParams(window.location.search);
	var idEtudiant = params.get('idEtudiant');
	var erreur = document.getElementById('erreur');
	var api = window.CsrApi;

	function echapper(valeur) {
		var div = document.createElement('div');
		div.textContent = valeur == null ? '' : String(valeur);
		return div.innerHTML;
	}

	function dateAffichee(valeur) {
		return valeur ? String(valeur).substring(0, 10) : '-';
	}

	function afficherErreur(e) {
		api.afficherErreur(erreur, e);
	}

	if (!idEtudiant) {
		afficherErreur(new Error("Paramètre idEtudiant manquant dans l'URL"));
		return;
	}

	// nom affiché dans le menu, même si l'étudiant n'a pas de stage
	function chargerEtudiant() {
		return api.get('/api/etudiants/' + idEtudiant).then(function (etudiant) {
			document.getElementById('utilisateur').textContent = etudiant.prenom + ' ' + etudiant.nom;
			return etudiant;
		});
	}

	function chargerEtapes() {
		return api.get('/api/etudiants/' + idEtudiant + '/etapes').then(function (etapes) {
			var corps = document.getElementById('etapes-corps');
			corps.innerHTML = '';
			etapes.forEach(function (etape) {
				corps.insertAdjacentHTML('beforeend',
					'<tr><td>' + echapper(etape.libelle) + '</td><td>' +
					echapper(etape.description) + '</td><td>' +
					echapper(etape.avancement) + '%</td><td>' +
					(etape.validee ? 'Validée' : 'En attente') + '</td></tr>');
			});
		});
	}

	function chargerLivrables() {
		return api.get('/api/etudiants/' + idEtudiant + '/livrables').then(function (livrables) {
			var corps = document.getElementById('livrables-corps');
			corps.innerHTML = '';
			livrables.forEach(function (livrable) {
				corps.insertAdjacentHTML('beforeend',
					'<tr><td>' + echapper(livrable.titre) + '</td><td><a href="' +
					echapper(livrable.lien) + '" target="_blank">' + echapper(livrable.lien) +
					'</a></td><td>' + echapper(livrable.description) + '</td><td>' +
					dateAffichee(livrable.dateDepot) + '</td></tr>');
			});
		});
	}

	Promise.all([
		api.get('/api/etudiants/' + idEtudiant + '/stage'),
		chargerEtudiant(),
		api.get('/api/etudiants/' + idEtudiant + '/observations'),
		chargerEtapes(),
		chargerLivrables()
	]).then(function (resultats) {
		var stage = resultats[0];
		var etudiant = resultats[1];
		var observations = resultats[2];

		document.getElementById('sujet').textContent = stage.sujet || '-';
		document.getElementById('entreprise').textContent = stage.entrepriseNom || '-';
		document.getElementById('dates').textContent =
			dateAffichee(stage.dateDebut) + ' au ' + dateAffichee(stage.dateFin);
		document.getElementById('encadrant').textContent = etudiant.encadrantNom || 'Non affecté';
		document.getElementById('statut').textContent = stage.statut || '-';

		var liste = document.getElementById('observations');
		liste.innerHTML = '';
		observations.forEach(function (observation) {
			var item = document.createElement('div');
			item.className = 'list-group-item';
			item.textContent = dateAffichee(observation.dateObservation) + ' - ' +
				(observation.contenu || '') +
				(observation.recommandation ? ' (Recommandation : ' + observation.recommandation + ')' : '');
			liste.appendChild(item);
		});
	}).catch(afficherErreur);

	document.getElementById('etape-form').addEventListener('submit', function (event) {
		event.preventDefault();
		var corps = {
			libelle: document.getElementById('libelle').value,
			description: document.getElementById('description-etape').value,
			avancement: Number(document.getElementById('avancement').value)
		};
		api.post('/api/etudiants/' + idEtudiant + '/etapes', corps)
			.then(function () {
				document.getElementById('etape-form').reset();
				erreur.style.display = 'none';
				return chargerEtapes();
			}).catch(afficherErreur);
	});

	document.getElementById('livrable-form').addEventListener('submit', function (event) {
		event.preventDefault();
		var corps = {
			titre: document.getElementById('titre').value,
			lien: document.getElementById('lien').value,
			description: document.getElementById('description-livrable').value
		};
		api.post('/api/etudiants/' + idEtudiant + '/livrables', corps)
			.then(function () {
				document.getElementById('livrable-form').reset();
				erreur.style.display = 'none';
				return chargerLivrables();
			}).catch(afficherErreur);
	});
})();
