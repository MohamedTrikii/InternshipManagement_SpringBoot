# Texte de la vidéo de démonstration

Durée : 3 min 31. Chaque phrase correspond au sous-titre affiché.

| Temps | Voix | Texte |
|---|---|---|
| 0:00 | Mohamed | Bonjour. Nous présentons notre mini-projet Spring Boot : la gestion des stages et du suivi des étudiants, réalisé à quatre. |
| 0:09 | Ibrahim | L’application suit l’architecture multicouche du cours : présentation, métier, accès aux données. Les pages SSR et l’API REST partagent les mêmes services. |
| 0:22 | Mohamed | Un visiteur non connecté qui demande une page de l’administrateur est renvoyé vers l’authentification, gérée par Spring Security. |
| 0:32 | Mohamed | Nous nous connectons d’abord en tant qu’administrateur. |
| 0:39 | Mohamed | L’espace administrateur est en SSR : Spring MVC prépare les données et Thymeleaf génère la page HTML sur le serveur. |
| 0:48 | Mohamed | Voici la liste des étudiants, avec recherche, filtres et pagination. |
| 0:54 | Mohamed | Avec le filtre « Sans encadrant », on retrouve l’étudiant qui n’a pas encore d’enseignant. |
| 1:02 | Mohamed | Nous lui affectons un encadrant. |
| 1:09 | Mohamed | Ajoutons un étudiant. Si le formulaire est incomplet, la validation côté serveur affiche les erreurs sous chaque champ. |
| 1:18 | Mohamed | Avec des données correctes, l’étudiant et son compte de connexion sont créés. |
| 1:35 | Mohamed | Les stages se filtrent par statut, par entreprise et par date de début. |
| 1:42 | Mohamed | Un stage peut être créé sans étudiant : il reste alors « Non affecté ». |
| 1:52 | Mohamed | Les statistiques donnent le nombre de stages par statut et par entreprise. |
| 1:58 | Amina | Passons à l’étudiant. Son espace est en CSR : le navigateur charge les données en JSON et construit la page en JavaScript. |
| 2:09 | Amina | L’étudiant déclare son avancement. La liste se met à jour sans recharger la page. |
| 2:19 | Amina | Il dépose aussi le lien d’un livrable. |
| 2:27 | Mohamed | S’il demande une page de l’administrateur, l’accès est refusé avec le statut 403. |
| 2:34 | Mohamed | Côté enseignant, M. Zayani voit seulement les étudiants qu’il encadre. |
| 2:44 | Mohamed | La fiche de suivi réunit le stage, les étapes, les réunions et les observations. |
| 2:51 | Mohamed | L’enseignant valide l’étape que l’étudiant vient de déclarer. |
| 2:57 | Mohamed | Il ajoute ensuite une observation, que l’étudiant pourra consulter. |
| 3:08 | Tasnime | L’API REST compte 43 endpoints, documentés automatiquement avec Swagger UI. |
| 3:15 | Ibrahim | Avec Docker Compose, une seule commande lance deux conteneurs : l’application et la base MySQL. |
| 3:23 | Tous | Le projet compte 107 tests réussis et 52 Pull Requests sur GitHub. Merci pour votre attention. |
