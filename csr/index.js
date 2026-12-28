(function () {
	var erreur = document.getElementById('erreur');
	var api = window.CsrApi;
	var utilisateur = api.exigerRole('ETUDIANT');
	if (!utilisateur)
		return;
	var idEtudiant = utilisateur.id;
	document.getElementById('utilisateur').textContent = utilisateur.nom;
	document.getElementById('deconnexion').addEventListener('click', function (event) {
		event.preventDefault();
		if (confirm('Voulez vous vraiment quitter ?'))
			api.deconnecter();
	});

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

	function chargerReunions() {
		return api.get('/api/etudiants/' + idEtudiant + '/reunions').then(function (reunions) {
			var corps = document.getElementById('reunions-corps');
			corps.innerHTML = '';
			reunions.forEach(function (reunion) {
				corps.insertAdjacentHTML('beforeend',
					'<tr><td>' + dateAffichee(reunion.dateReunion) + '</td><td>' +
					echapper(reunion.sujet) + '</td><td>' +
					echapper(reunion.compteRendu) + '</td></tr>');
			});
			if (reunions.length === 0)
				corps.innerHTML = '<tr><td colspan="3">Aucune réunion de suivi.</td></tr>';
		});
	}

	Promise.all([
		api.get('/api/etudiants/' + idEtudiant + '/stage'),
		api.get('/api/etudiants/' + idEtudiant),
		api.get('/api/etudiants/' + idEtudiant + '/observations'),
		chargerEtapes(),
		chargerLivrables(),
		chargerReunions()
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
		// stage terminé ou annulé : plus d'ajout d'étape ni de livrable (l'API refuse aussi, 409)
		if (stage.statut === 'TERMINE' || stage.statut === 'ANNULE') {
			document.getElementById('etape-form').style.display = 'none';
			document.getElementById('livrable-form').style.display = 'none';
		}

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
