
pipeline {
    agent any

    triggers {
        pollSCM('* * * * *')
    }

    options {
        disableConcurrentBuilds()
    }

    environment {
        APP    = 'shopcalc-202'
        PORT   = '8202'
        REG_NO = 'FA23-BSE-202'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc-1.0.jar', fingerprint: true
            }
        }

        stage('Docker image') {
            steps {
                sh 'docker build -t $APP:$BUILD_NUMBER .'
            }
        }

        stage('Approval') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f $APP || true
                    docker run -d --name $APP --restart unless-stopped \
                        -e REG_NO=$REG_NO -p $PORT:8080 $APP:$BUILD_NUMBER
                '''
            }
        }

        stage('Smoke test') {
            steps {
                sh '''
                    for i in $(seq 1 20); do
                        curl -fsS http://localhost:$PORT/health && break
                        sleep 2
                    done

                    r1=$(curl -fsS "http://localhost:$PORT/score?x=5")
                    r2=$(curl -fsS "http://localhost:$PORT/score?x=10")

                    echo "score(5)=$r1 score(10)=$r2"

                    test "$r1" = "37"
                    test "$r2" = "67"
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: build ${env.BUILD_NUMBER} deployed on port ${env.PORT}"
        }

        failure {
            echo "FAILED: build ${env.BUILD_NUMBER}. Check the failed stage in the log."
        }

        always {
            sh '''
                docker images $APP --format '{{.Repository}}:{{.Tag}}' | xargs -r -n1 docker rmi || true
                docker image prune -f
            '''
        }
    }
}
