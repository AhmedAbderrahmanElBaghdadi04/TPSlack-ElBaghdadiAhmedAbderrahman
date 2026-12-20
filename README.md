# TPSlack-ElBaghdadiAhmedAbderrahman — TP Jenkins : Intégration Slack

**Branche du TP :** `SlackPipeLine-ElBaghdadiAhmedAbderrahman`
**Étudiants :** EL BAGHDADI Ahmed Abderrahman, AMMARI Soufiane, AMAZIANE Adam
**Encadrant :** M. Kouissi Mohamed
**Module :** Intégration continue / DevOps

## 1. Objectif

Connecter Jenkins à **Slack** pour que l'équipe soit prévenue automatiquement de l'état des builds : démarrage, réussite, échec ou instabilité. Le pipeline compile, teste et empaquette un projet Java/Maven, puis envoie des messages dans un canal Slack grâce au plugin **Slack Notification** et à l'étape `slackSend`.

## 2. Technologies

| Outil | Rôle |
|---|---|
| Java 17 / Maven 3 / JUnit 5 | Projet, build et tests |
| Git / GitHub | Code source (branche `SlackPipeLine-ElBaghdadiAhmedAbderrahman`) |
| Jenkins | Serveur d'intégration continue |
| Plugin Slack Notification | Envoi des messages vers Slack (`slackSend`) |
| Slack (application avec Bot Token) | Réception des notifications dans un canal |

## 3. Fonctionnement

```
GitHub (branche SlackPipeLine-…) ──► Jenkins ──► Build ─► Test ─► Package ─► Run
                                        │
                                        └──► slackSend ──► canal Slack
                                             (démarrage, succès, échec, instable)
```

| Moment | Message Slack | Couleur |
|---|---|---|
| Début du pipeline | :rocket: build démarré + lien | bleu |
| Fin réussie | :white_check_mark: RÉUSSI + durée + nombre de tests | vert (`good`) |
| Échec | :x: ÉCHOUÉ + lien vers la console | rouge (`danger`) |
| Tests en échec | :warning: INSTABLE | orange (`warning`) |

## 4. Configuration

### 4.1 Côté Slack
1. Créer une application sur **api.slack.com/apps** (*Create New App > From scratch*).
2. **OAuth & Permissions** : ajouter le scope bot `chat:write`.
3. **Install to Workspace**, puis copier le **Bot User OAuth Token** (`xoxb-…`).
4. Dans le canal Slack, inviter l'application : `/invite @NomDeLApplication`.

### 4.2 Côté Jenkins
1. **Administrer Jenkins > Plugins** : installer **Slack Notification**.
2. **Administrer Jenkins > Credentials** : ajouter un *Secret text* avec l'ID `slack-token` contenant le token `xoxb-…`.
3. **Administrer Jenkins > System > Slack** : identifiant `slack-token`, cocher *Custom slack app bot user*, puis **Test Connection**.
4. Créer un job **Pipeline** : *Pipeline script from SCM* > Git > URL du dépôt > branche `*/SlackPipeLine-ElBaghdadiAhmedAbderrahman` > `Jenkinsfile`.

## 5. Le Jenkinsfile

- Une fonction `notifierSlack(couleur, texte)` appelle `slackSend` avec le canal, l'identifiant `slack-token` et l'option `botUser: true`.
- Le stage **Notification de démarrage** prévient que le build commence.
- Les stages **Build**, **Test**, **Package**, **Run** font le travail habituel ; le stage Test enregistre le résumé des tests JUnit.
- Le bloc `post` envoie le message final selon le résultat : `success`, `failure` ou `unstable`.

## 6. Captures d'exécution

### 6.1 Configuration Slack dans Jenkins
![Configuration Slack](captures/01-config-slack.png)

### 6.2 Pipeline réussi (Stage View)
![Stage View](captures/02-stage-view.png)

### 6.3 Sortie console avec les appels `slackSend`
![Console](captures/03-console.png)

### 6.4 Notifications reçues dans Slack
![Slack](captures/04-slack.png)

## 7. Rapport

Voir [RAPPORT.md](RAPPORT.md).
