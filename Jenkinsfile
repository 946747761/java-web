pipeline {
    agent any

    environment {
        APP_NAME       = 'java-web'
        HARBOR_URL     = 'harbor.cqwyp.edu.cn'
        HARBOR_PROJECT = 'tanhong'
        IMAGE_NAME     = "${HARBOR_URL}/${HARBOR_PROJECT}/${APP_NAME}"
        IMAGE_TAG      = "${env.BUILD_NUMBER}"
    }

    options {
        timeout(time: 30, unit: 'MINUTES')
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {

        stage('📥 拉取代码') {
            steps {
                checkout scm
                echo "分支: ${env.BRANCH_NAME}"
                echo "Commit: ${env.GIT_COMMIT}"
            }
        }

        stage('🔨 编译构建') {
            steps {
                sh 'chmod +x mvnw'
                sh './mvnw clean compile -DskipTests'
            }
        }

        stage('🧪 单元测试') {
            steps {
                sh './mvnw test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('📦 打包') {
            steps {
                sh './mvnw package -DskipTests'
                archiveArtifacts artifacts: 'target/*.war', fingerprint: true
            }
        }

        stage('🐳 构建镜像') {
            steps {
                sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest ."
                echo "镜像构建完成: ${IMAGE_NAME}:${IMAGE_TAG}"
            }
        }

        stage('📤 推送 Harbor') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'harbor-credentials',
                    usernameVariable: 'HARBOR_USER',
                    passwordVariable: 'HARBOR_PASS'
                )]) {
                    sh "docker login ${HARBOR_URL} -u ${HARBOR_USER} -p \${HARBOR_PASS}"
                    sh "docker push ${IMAGE_NAME}:${IMAGE_TAG}"
                    sh "docker push ${IMAGE_NAME}:latest"
                    echo "镜像推送完成: ${IMAGE_NAME}:${IMAGE_TAG}"
                }
            }
        }

        stage('🚀 部署 K8s') {
            steps {
                sh """
                    sed -e 's|IMAGE_PLACEHOLDER|${IMAGE_NAME}:${IMAGE_TAG}|g' \
                        k8s/deployment.yaml | docker run --rm -i \\
                        --network host \\
                        --user root \\
                        -v /root/.kube:/root/.kube \\
                        -e KUBECONFIG=/root/.kube/config \\
                        harbor.cqwyp.edu.cn/library/kubectl:latest apply -f -
                """
                echo "K8s 部署完成: ${IMAGE_NAME}:${IMAGE_TAG}"
            }
        }
    }

    post {
        success {
            echo '✅ 流水线执行成功！'
        }
        failure {
            echo '❌ 流水线执行失败，请检查日志'
        }
        always {
            cleanWs()
        }
    }
}
