pipeline {
    agent any

    tools {
        gradle 'gradle-9'
    }

    environment {
        IMAGE_NAME = 'rest-app'
        IMAGE_TAG  = "${env.BUILD_NUMBER}"
    }

    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    credentialsId: 'github-pat',
                    url: 'https://github.com/BlagoTsakov/rest.git'
            }
        }

        stage('Test') {
            steps {
                sh 'gradle clean test --no-daemon'
            }
            post {
                always {
                    junit 'build/test-results/test/*.xml'
                }
            }
        }

        stage('Build Jar') {
            steps {
                sh 'gradle bootJar --no-daemon'
                archiveArtifacts artifacts: 'build/libs/*.jar', fingerprint: true
            }
        }

        stage('Build Docker Image') {
            steps {
                sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest ."
            }
        }
    }

    post {
        success {
            echo "Build ${env.BUILD_NUMBER} OK: ${IMAGE_NAME}:${IMAGE_TAG}"
        }
        failure {
            echo "Build ${env.BUILD_NUMBER} FAILED"
        }
    }
}
