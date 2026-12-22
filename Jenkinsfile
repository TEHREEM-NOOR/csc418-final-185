pipeline {
    agent any
    triggers { pollSCM('H/2 * * * *') }
    options { disableConcurrentBuilds() }
    environment {
        NAME = 'shopcalc-185'
        PORT = '8185'
        REG_NO = 'FA23-BSE-185'
    }
    stages {
        stage('Build') {
            steps { sh 'mvn -B clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn -B test' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker Image') {
            steps { sh 'docker build -t $NAME:$BUILD_NUMBER .' }
        }
        stage('Approve') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f $NAME || true
                    docker run -d --name $NAME --restart unless-stopped \
                        -e REG_NO=$REG_NO -p $PORT:8080 $NAME:$BUILD_NUMBER
                '''
            }
        }
        stage('Smoke Test') {
            steps {
                sh '''
                    curl -fsS --retry 10 --retry-delay 2 --retry-all-errors http://localhost:$PORT/health
                    test "$(curl -fsS "http://localhost:$PORT/score?x=5")" = "38"
                    test "$(curl -fsS "http://localhost:$PORT/score?x=10")" = "73"
                '''
            }
        }
    }
    post {
        success { echo "SUCCESS: build ${env.BUILD_NUMBER} is deployed on port 8185" }
        failure { echo "FAILURE: build ${env.BUILD_NUMBER} failed, check the stage log" }
        always  { sh 'docker image prune -af' }
    }
}
