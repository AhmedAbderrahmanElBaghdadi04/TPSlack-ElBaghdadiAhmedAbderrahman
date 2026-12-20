# Rapport — TP Jenkins : Intégration Slack

**Étudiants :** EL BAGHDADI Ahmed Abderrahman, AMMARI Soufiane, AMAZIANE Adam
**Encadrant :** M. Kouissi Mohamed
**Date :** décembre 2026
**Branche :** `SlackPipeLine-ElBaghdadiAhmedAbderrahman`

---

## 1. Introduction

Un pipeline d'intégration continue n'est utile que si l'équipe connaît rapidement son résultat. Plutôt que d'ouvrir Jenkins pour vérifier chaque build, on peut envoyer les résultats directement dans l'outil de communication de l'équipe. **Slack** est l'un des plus utilisés : grâce au plugin **Slack Notification**, Jenkins peut publier un message dans un canal au début et à la fin de chaque build.

L'objectif de ce TP est d'ajouter ces notifications à un pipeline Jenkins existant (projet Java/Maven), sur une nouvelle branche Git `SlackPipeLine-ElBaghdadiAhmedAbderrahman`.

## 2. Notions clés

- **Application Slack** : identité technique créée sur api.slack.com qui a le droit d'écrire dans l'espace de travail.
- **Scope `chat:write`** : permission qui autorise l'application à envoyer des messages.
- **Bot User OAuth Token** (`xoxb-…`) : clé secrète qui permet à Jenkins d'agir au nom de l'application.
- **Credential Jenkins** (*Secret text*) : stockage sécurisé du token dans Jenkins. Le token n'apparaît jamais dans le `Jenkinsfile` ni dans le dépôt GitHub : le pipeline l'appelle par son identifiant `slack-token`.
- **`slackSend`** : étape de pipeline fournie par le plugin pour envoyer un message (canal, couleur, texte).

## 3. Mise en œuvre

1. Création du dépôt GitHub et de la branche `SlackPipeLine-ElBaghdadiAhmedAbderrahman`.
2. Création de l'application Slack, ajout du scope `chat:write`, installation dans l'espace de travail et invitation de l'application dans le canal.
3. Installation du plugin **Slack Notification** dans Jenkins.
4. Ajout du token comme credential *Secret text* (`slack-token`) et configuration de la section **Slack** de Jenkins (*Test Connection* réussi).
5. Écriture du `Jenkinsfile` avec les notifications.
6. Création du job Pipeline pointant sur la branche, puis lancement du build.

## 4. Description du Jenkinsfile

| Élément | Rôle |
|---|---|
| `notifierSlack()` | Fonction qui appelle `slackSend` avec le canal, le credential `slack-token`, `botUser: true`, la couleur et le texte |
| `environment` | Nom et version de l'application, canal Slack (`SLACK_CHANNEL`) |
| Stage **Notification de démarrage** | Message bleu « build démarré » avec le lien du build |
| Stages **Build / Test / Package / Run** | `mvn compile`, `mvn test` (résumé JUnit enregistré), `mvn package` + archivage du JAR, exécution du JAR |
| `post { success }` | Message vert : réussite, durée et nombre de tests réussis |
| `post { failure }` | Message rouge : échec et lien vers la console |
| `post { unstable }` | Message orange : tests en échec |

La fonction `runCmd()` choisit `sh` ou `bat` selon le système, ce qui rend le pipeline utilisable sous Linux et Windows.

## 5. Résultats

- Le build s'exécute avec succès : compilation, 5 tests réussis, création du JAR et exécution de l'application.
- Le canal Slack reçoit deux messages : un au démarrage, un à la fin avec le résultat, la durée et le nombre de tests.
- Les captures sont présentées dans le [README.md](README.md#6-captures-dexécution).

## 6. Difficultés rencontrées

- **Droits de l'application** : sans le scope `chat:write`, ou si l'application n'est pas invitée dans le canal, Slack refuse le message (`not_in_channel`).
- **Sécurité du token** : le token ne doit jamais être écrit dans le code ni publié sur GitHub ; il est stocké uniquement dans les credentials Jenkins.
- **Sandbox Groovy** : certaines méthodes internes de Jenkins sont interdites dans un pipeline ; le nombre de tests a donc été récupéré à partir du résultat de l'étape `junit`.

## 7. Conclusion

L'intégration Slack rend l'intégration continue plus visible : toute l'équipe sait immédiatement si un build a réussi ou échoué, sans ouvrir Jenkins. La mise en place est simple (une application Slack, un credential, l'étape `slackSend`) et le token reste protégé dans Jenkins.

Pistes d'amélioration :
- envoyer aussi un message à chaque étape importante (déploiement) ;
- mentionner l'auteur du commit (`@utilisateur`) en cas d'échec ;
- utiliser des messages plus riches (*Block Kit*) avec des boutons vers Jenkins.
