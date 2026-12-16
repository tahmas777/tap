pipeline {
    agent any

    environment {
        JAVA_HOME  = '/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home'
        MAVEN_HOME = '/Users/tahmasibasgarli/QA_bootcamp/apache-maven-3.10.3'
        PATH       = "${MAVEN_HOME}/bin:${JAVA_HOME}/bin:/usr/local/bin:/opt/homebrew/bin:/usr/bin:/bin"
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Environment Check') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
            }
        }

        stage('UI Tests') {
            steps {
                sh 'mvn clean test'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'target/cucumber-reports/**', allowEmptyArchive: true
        }
    }
}