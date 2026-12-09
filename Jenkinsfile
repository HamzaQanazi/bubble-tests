// Rainbow Bubble Tests pipeline: checkout -> mvn clean test (chosen suite, headless) -> Allure report.
// Needs the Allure Jenkins plugin, a Maven + JDK 17 tool configured under the names below,
// and three "Username with password" credentials holding the test accounts.
pipeline {
    agent any

    tools {
        maven 'Maven3'   // Manage Jenkins > Tools: rename to match your Maven installation
        jdk 'JDK25'      // Manage Jenkins > Tools: must match the JDK name configured there (the project compiles for Java 17+)
    }

    parameters {
        choice(name: 'SUITE',
               choices: ['smoke', 'regression', 'fast', 'negative', 'permissions', 'multiuser'],
               description: 'Runs testng-<SUITE>.xml')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'], description: 'Browser to run in (headless)')
    }

    // display names are not secrets; the emails and passwords come from the Jenkins credentials below
    environment {
        USERA_DISPLAYNAME = 'Hamza T1'
        USERB_DISPLAYNAME = 'Hamza T2'
        USERC_DISPLAYNAME = 'Hamza T3'
    }

    options {
        timestamps()
        timeout(time: 90, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test') {
            steps {
                // credentials become USERA_EMAIL / USERA_PASSWORD ..., which ConfigReader reads
                withCredentials([
                    usernamePassword(credentialsId: 'rainbow-user-a', usernameVariable: 'USERA_EMAIL', passwordVariable: 'USERA_PASSWORD'),
                    usernamePassword(credentialsId: 'rainbow-user-b', usernameVariable: 'USERB_EMAIL', passwordVariable: 'USERB_PASSWORD'),
                    usernamePassword(credentialsId: 'rainbow-user-c', usernameVariable: 'USERC_EMAIL', passwordVariable: 'USERC_PASSWORD')
                ]) {
                    script {
                        def cmd = "mvn -B clean test -Dsuite=testng-${params.SUITE}.xml -Dbrowser=${params.BROWSER} -Dheadless=true"
                        if (isUnix()) {
                            sh cmd
                        } else {
                            bat cmd
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            allure includeProperties: false, results: [[path: 'target/allure-results']]
        }
    }
}
