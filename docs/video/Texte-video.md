# Texte de la vidéo de démonstration

Durée : 4 min 29. Chaque phrase correspond au sous-titre affiché.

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
| 1:19 | Mohamed | Avec des données correctes, l’étudiant et son compte de connexion sont créés. |
| 1:35 | Mohamed | Les stages se filtrent par statut, par entreprise et par date de début. |
| 1:42 | Mohamed | Un stage peut être créé sans étudiant : il reste alors « Non affecté ». |
| 1:52 | Ibrahim | Chaque stage suit un workflow : il démarre et se termine selon ses dates, si les conditions sont remplies. |
| 2:01 | Mohamed | Ce stage est en attente. Nous avançons sa date de début à aujourd’hui. |
| 2:09 | Mohamed | Il passe automatiquement en cours. La vérification se fait au lancement, puis chaque heure (accélérée pour cette démonstration). |
| 2:19 | Mohamed | Les statistiques donnent le nombre de stages par statut et par entreprise. |
| 2:26 | Amina | Passons à l’étudiant. Son espace CSR est sur un autre serveur, au port 8081. Il appelle l’API REST avec un jeton JWT. |
| 2:35 | Amina | L’étudiant consulte son stage, ses réunions de suivi et les observations de son encadrant. |
| 2:43 | Amina | L’étudiant déclare son avancement. La liste se met à jour sans recharger la page. |
| 2:53 | Amina | Il dépose aussi le lien d’un livrable. |
| 3:02 | Mohamed | S’il demande une page de l’administrateur, l’accès est refusé avec le statut 403. |
| 3:11 | Mohamed | Côté enseignant, M. Zayani voit seulement les étudiants qu’il encadre. |
| 3:20 | Mohamed | La fiche de suivi réunit le stage, les étapes, les livrables, les réunions et les observations. |
| 3:28 | Mohamed | L’enseignant valide l’étape que l’étudiant vient de déclarer. |
| 3:34 | Mohamed | Il ouvre les livrables déposés par l’étudiant. |
| 3:38 | Mohamed | Il ajoute ensuite une observation, que l’étudiant pourra consulter. |
| 3:50 | Mohamed | S’il veut terminer le stage, c’est refusé : une étape n’est pas encore validée. |
| 3:57 | Mohamed | Il peut aussi prolonger le stage avec une nouvelle date de fin. |
| 4:03 | Tasnime | L’API REST compte 50 endpoints, documentés automatiquement avec Swagger UI. |
| 4:09 | Ibrahim | La base de données et le client CSR sont hors du serveur d’application. Docker Compose lance ces trois serveurs avec une seule commande. |
| 4:20 | Tous | Le projet compte 126 tests réussis et plus de 50 Pull Requests sur GitHub. Merci pour votre attention. |
