// Jenkinsfile - TP Intégration Slack
// Le pipeline compile, teste et empaquette le projet,
// puis envoie une notification Slack à chaque étape importante.
// Prérequis Jenkins :
//   - plugin "Slack Notification"
//   - un identifiant (credential) de type "Secret text" nommé 'slack-token'
//     contenant le Bot User OAuth Token de l'application Slack.

def runCmd(String cmd) {
    if (isUnix()) {
        sh cmd
    } else {
        bat cmd
    }
}

def notifierSlack(String couleur, String texte) {
    slackSend(
        channel: env.SLACK_CHANNEL,
        tokenCredentialId: 'slack-token',
        botUser: true,
        color: couleur,
        message: texte
    )
}

pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK17'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 15, unit: 'MINUTES')
    }

    environment {
        APP_NAME      = 'tp-slack'
        APP_VERSION   = '1.0.0'
        SLACK_CHANNEL = 'C0CUFQ2LDHS'   // identifiant du canal Slack
    }

    stages {
        stage('Notification de démarrage') {
            steps {
                notifierSlack('#439FE0', ":rocket: *${env.JOB_NAME}* - build #${env.BUILD_NUMBER} démarré\n${env.BUILD_URL}")
            }
        }

        stage('Build') {
            steps {
                echo 'Compilation du projet...'
                runCmd 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Exécution des tests unitaires...'
                runCmd 'mvn -B test'
            }
            post {
                always {
                    script {
                        def r = junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                        env.TESTS_RESUME = "${r.passCount} / ${r.totalCount} tests réussis"
                    }
                }
            }
        }

        stage('Package') {
            steps {
                echo 'Création du fichier JAR...'
                runCmd 'mvn -B package -DskipTests'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('Run') {
            steps {
                runCmd "java -jar target/${APP_NAME}-${APP_VERSION}.jar"
            }
        }
    }

    post {
        success {
            script {
                def resume = env.TESTS_RESUME ?: 'aucun test'
                notifierSlack('good', ":white_check_mark: *${env.JOB_NAME}* - build #${env.BUILD_NUMBER} *RÉUSSI* en ${currentBuild.durationString.replace(' and counting', '')}\n${resume}\n${env.BUILD_URL}")
            }
        }
        failure {
            notifierSlack('danger', ":x: *${env.JOB_NAME}* - build #${env.BUILD_NUMBER} *ÉCHOUÉ*\nConsulter les logs : ${env.BUILD_URL}console")
        }
        unstable {
            notifierSlack('warning', ":warning: *${env.JOB_NAME}* - build #${env.BUILD_NUMBER} *INSTABLE* (tests en échec)\n${env.BUILD_URL}")
        }
    }
}
