pipeline {
    agent any

    environment {
        NODE_VERSION = '18.20.0'
        NVM_DIR = "${HOME}/.nvm"
        FRONTEND_DIR = 'frontend/admin'
        BACKEND_DIR = 'backend'
        DEPLOY_DIR = "${HOME}/www"
        DOCKER_REGISTRY = 'hadilfriaa99' // remplacer par ton Docker Hub
        APP_NAME = 'bimatech-app'
        MYSQL_IMAGE = 'mysql:8.0'
        MYSQL_ROOT_PASSWORD = 'rootpassword'
        SONARQUBE_SERVER = 'SonarQube' // Nom configuré dans Jenkins
    }

    stages {

        stage('Checkout') {
            steps {
                git branch: 'master', url: 'https://github.com/Hadylfriaa/BimaTech.git'
            }
        }

        stage('Backend Build') {
            steps {
                dir("${BACKEND_DIR}") {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir("${BACKEND_DIR}") {
                    withSonarQubeEnv("${SONARQUBE_SERVER}") {
                        sh 'mvn sonar:sonar'
                    }
                }
            }
        }

        stage('Install NVM & Node') {
            steps {
                sh '''
                    set -e
                    if [ ! -d "$NVM_DIR" ]; then
                        curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.7/install.sh | bash
                    fi
                    export NVM_DIR="$HOME/.nvm"
                    [ -s "$NVM_DIR/nvm.sh" ] && . "$NVM_DIR/nvm.sh"
                    nvm install ${NODE_VERSION}
                    nvm use ${NODE_VERSION}
                '''
            }
        }

        stage('Frontend Build') {
            steps {
                dir("${FRONTEND_DIR}") {
                    sh '''
                        export NVM_DIR="$HOME/.nvm"
                        [ -s "$NVM_DIR/nvm.sh" ] && . "$NVM_DIR/nvm.sh"
                        nvm use ${NODE_VERSION}
                        npm install --legacy-peer-deps
                        npm run build -- --configuration production
                    '''
                }
            }
        }

        stage('Build Docker Images') {
            steps {
                script {
                    // Backend Docker
                    sh """
                        docker build -t ${DOCKER_REGISTRY}/${APP_NAME}-backend:latest ${BACKEND_DIR}
                        docker push ${DOCKER_REGISTRY}/${APP_NAME}-backend:latest
                    """

                    // Frontend Docker
                    sh """
                        docker build -t ${DOCKER_REGISTRY}/${APP_NAME}-frontend:latest ${FRONTEND_DIR}/dist/dashboard
                        docker push ${DOCKER_REGISTRY}/${APP_NAME}-frontend:latest
                    """

                    // MySQL Docker
                    sh """
                        docker pull ${MYSQL_IMAGE}
                        docker tag ${MYSQL_IMAGE} ${DOCKER_REGISTRY}/${APP_NAME}-mysql:latest
                        docker push ${DOCKER_REGISTRY}/${APP_NAME}-mysql:latest
                    """
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                script {
                    sh """
                        # Apply ConfigMaps, Secrets, Deployments, Services
                        kubectl apply -f k8s/mysql-deployment.yaml
                        kubectl apply -f k8s/backend-deployment.yaml
                        kubectl apply -f k8s/frontend-deployment.yaml
                        kubectl apply -f k8s/prometheus-deployment.yaml
                        kubectl apply -f k8s/grafana-deployment.yaml
                    """
                }
            }
        }

        stage('Post-Deployment Check') {
            steps {
                sh '''
                    kubectl get pods
                    kubectl get svc
                '''
            }
        }
    }

    post {
        success {
            echo "✅ Build, analysis, Docker images and Kubernetes deployment finished successfully!"
        }
        failure {
            echo "❌ Pipeline failed!"
        }
    }
}
