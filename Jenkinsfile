pipeline {
    agent any

    tools {
        maven 'Maven3'   // name configured in Manage Jenkins > Tools
        jdk   'JDK17'
    }

    environment {
        IMAGE_NAME = 'devops-java-demo'
        CONTAINER  = 'devops-java-demo'
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build') {
            steps { sh 'mvn clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn test' }
            post {
                always { junit 'target/surefire-reports/*.xml' }
            }
        }
        stage('Package') {
            steps { sh 'mvn package -DskipTests' }
            post {
                success { archiveArtifacts artifacts: 'target/app.jar', fingerprint: true }
            }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t $IMAGE_NAME:${BUILD_NUMBER} -t $IMAGE_NAME:latest .' }
        }
        stage('Deploy') {
            steps {
                sh '''
                  docker rm -f $CONTAINER || true
                  docker run -d --name $CONTAINER -p 8081:8080 $IMAGE_NAME:latest
                  sleep 5
                  curl -f http://localhost:8081/health
                '''
            }
        }
    }

    post {
        success { echo 'Pipeline succeeded!' }
        failure { echo 'Pipeline failed.' }
    }
}