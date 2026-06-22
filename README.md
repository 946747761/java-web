# Java Web CI/CD Demo

一个简单的 Java Web 项目，用于演示 **CI/CD 流水线** 和 **K8s 探针** 的完整流程：代码提交 → Jenkins 构建 → Docker 镜像 → Harbor 仓库 → K8s 部署 → 探针监控。

## 📋 项目概览

| 项目 | 说明 |
|------|------|
| 语言 | Java 8 |
| 框架 | Servlet 4.0 + JSP |
| 构建工具 | Maven 3.9（Maven Wrapper） |
| 打包方式 | WAR |
| 测试框架 | JUnit 5 + Mockito（15 个测试用例） |
| 容器化 | Docker（Alpine + OpenJDK8 + Tomcat 8.5） |
| 镜像仓库 | Harbor（`harbor.cqwyp.edu.cn`） |
| 编排平台 | Kubernetes（Deployment + Service） |
| 探针演示 | Liveness Probe / Readiness Probe |
| CI/CD | Jenkins Pipeline |

## 📁 项目结构

```
java-web/
├── src/
│   ├── main/
│   │   ├── java/com/example/web/
│   │   │   ├── HelloServlet.java        # 主 Servlet
│   │   │   ├── HealthServlet.java       # 健康检查 Servlet（探针接口）
│   │   │   └── model/
│   │   │       └── User.java            # 用户模型
│   │   └── webapp/
│   │       ├── WEB-INF/web.xml          # Web 配置
│   │       ├── index.jsp                # 首页（含探针控制面板）
│   │       └── static/health.html       # 健康检查页
│   └── test/
│       └── java/com/example/web/
│           ├── HelloServletTest.java    # Servlet 测试
│           ├── HealthServletTest.java   # 探针 Servlet 测试
│           └── model/
│               └── UserTest.java        # 模型测试
├── k8s/
│   └── deployment.yaml                  # K8s Deployment + Service
├── pom.xml                              # Maven 配置
├── Dockerfile                           # Docker 镜像构建
├── Jenkinsfile                          # CI/CD 流水线
├── mvnw / mvnw.cmd                      # Maven Wrapper
└── README.md
```

## 🚀 快速开始

### 前置条件

- **JDK 8** 或更高版本
- **Maven 3.6+**（或使用内置的 `./mvnw`）

### 1. 编译

```bash
./mvnw clean compile
```

### 2. 运行测试

```bash
./mvnw test
```

测试报告生成在 `target/surefire-reports/` 目录。

### 3. 打包

```bash
./mvnw package -DskipTests
```

生成 WAR 文件: `target/java-web.war`

### 4. 本地运行

```bash
./mvnw tomcat7:run
```

访问: http://localhost:8080

## 🔗 接口说明

| 接口 | 方法 | 说明 |
|------|------|------|
| `/` | GET | 首页（含探针控制面板） |
| `/api/hello` | GET | 问候接口，支持 `?name=xxx` 参数 |
| `/api/hello` | POST | POST 测试接口，返回 JSON |
| `/api/health` | GET | 存活探针（Liveness Probe），返回 JSON |
| `/api/health` | POST | 修改存活探针状态码，参数 `?status=200/404/500/503` |
| `/api/ready` | GET | 就绪探针（Readiness Probe），返回 JSON |
| `/api/ready` | POST | 修改就绪探针状态码，参数 `?status=200/404/500/503` |
| `/static/health.html` | GET | 健康检查页 |

## 🐳 Docker 构建

### 构建镜像

```bash
./mvnw package -DskipTests
docker build -t java-web:latest .
```

### 运行容器

```bash
docker run -d -p 8080:8080 java-web:latest
```

访问: http://localhost:8080

### 镜像说明

基于 `alpine:3.19`，内置 OpenJDK 8 和 Tomcat 8.5，镜像体积约 200MB。

## ☸️ Kubernetes 探针演示

### 概念说明

K8s 通过探针（Probe）检查容器的健康状态：

| 接口 | 探针类型 | 作用 | 失败后果 |
|------|----------|------|----------|
| `/api/health` | Liveness Probe（存活探针） | 检查容器是否存活 | **重启容器** |
| `/api/ready` | Readiness Probe（就绪探针） | 检查容器是否就绪 | **从 Service 摘除**（不重启） |

### 演示操作

1. 访问首页 `http://<节点IP>:30080`
2. 在「K8s 探针演示」区域，点击按钮修改探针返回状态码
3. 观察 K8s 行为变化：

**测试存活探针（Liveness）：**
- 点击 `503 故障` → 存活探针返回 503
- 等待约 30 秒（failureThreshold × periodSeconds）
- 执行 `kubectl get pods -w` 观察 Pod 重启
- 点击 `200 正常` 恢复

**测试就绪探针（Readiness）：**
- 点击 `503 不可用` → 就绪探针返回 503
- 等待约 15 秒
- 执行 `kubectl get endpoints java-web` 观察 Pod 从 endpoints 摘除
- 点击 `200 就绪` 恢复，Pod 重新加入

### 探针响应示例

```json
{
  "probe": "liveness",
  "status": "UP",
  "httpStatus": 200,
  "time": "2026-06-16 10:30:00",
  "pod": "java-web-7c5db89897-2bxt7"
}
```

### K8s 配置说明

```yaml
# 存活探针 - 失败时重启容器
livenessProbe:
  httpGet:
    path: /api/health
    port: 8080
  initialDelaySeconds: 15    # 启动后等 15 秒再检查
  periodSeconds: 10          # 每 10 秒检查一次
  failureThreshold: 3        # 连续 3 次失败判定不健康

# 就绪探针 - 失败时从 Service 摘除
readinessProbe:
  httpGet:
    path: /api/ready
    port: 8080
  initialDelaySeconds: 10
  periodSeconds: 5
  failureThreshold: 3
```

---

## ☸️ Kubernetes 部署

### 部署文件

`k8s/deployment.yaml` 包含两个资源：

- **Deployment** — 2 个副本，健康检查（readiness/liveness probe）
- **Service** — NodePort 类型，端口 30080

### 手动部署

```bash
# 替换镜像地址
sed -e 's|IMAGE_PLACEHOLDER|harbor.cqwyp.edu.cn/tanhong/java-web:latest|g' \
    k8s/deployment.yaml | kubectl apply -f -

# 查看状态
kubectl get pods -l app=java-web
kubectl get svc java-web
```

访问: http://<节点IP>:30080

## 🔧 CI/CD 流水线

### 流程图

```
📥 拉取代码 → 🔨 编译构建 → 🧪 单元测试 → 📦 打包 WAR
     ↓
🐳 Docker 构建镜像 → 📤 推送 Harbor → 🚀 部署 K8s
```

### 环境信息

| 组件 | 地址 |
|------|------|
| Git 仓库 | `http://192.168.20.90:3000/admin/java-web.git` |
| Jenkins | `http://172.16.133.129:8080` |
| Harbor | `harbor.cqwyp.edu.cn` |
| K8s 集群 | `172.16.133.129`（单节点） |
| 应用访问 | `http://172.16.133.129:30080` |

### Jenkins Pipeline 阶段

| 阶段 | 说明 |
|------|------|
| 📥 拉取代码 | 从 Git 仓库拉取最新代码 |
| 🔨 编译构建 | `./mvnw clean compile -DskipTests` |
| 🧪 单元测试 | `./mvnw test`，生成 JUnit 报告 |
| 📦 打包 | `./mvnw package -DskipTests`，归档 WAR |
| 🐳 构建镜像 | `docker build` 构建 Docker 镜像 |
| 📤 推送 Harbor | `docker push` 推送到 Harbor 镜像仓库 |
| 🚀 部署 K8s | `kubectl apply` 部署到 Kubernetes 集群 |

### Jenkins 配置步骤

1. **创建凭据**
   - `harbor-credentials`：Harbor 用户名/密码
   - `git-credentials`：Git 仓库用户名/密码

2. **创建 Pipeline 任务**
   - 新建任务 → Pipeline
   - Pipeline 定义选择 `Pipeline script from SCM`
   - SCM 选择 Git，填入仓库地址和凭据
   - Script Path 填写 `Jenkinsfile`

3. **触发构建**
   - 手动触发: 点击 **Build Now**
   - 构建完成后自动部署到 K8s

### 构建产物

| 产物 | 位置 |
|------|------|
| WAR 文件 | `target/java-web.war` |
| Docker 镜像 | `harbor.cqwyp.edu.cn/tanhong/java-web:<构建号>` |
| K8s Deployment | `java-web`（default namespace） |
| K8s Service | `java-web`（NodePort: 30080） |

## 📝 常用命令

```bash
# 编译
./mvnw clean compile

# 运行测试
./mvnw test

# 打包
./mvnw package -DskipTests

# 本地启动
./mvnw tomcat7:run

# Docker 构建
docker build -t java-web:latest .

# K8s 部署
kubectl apply -f k8s/deployment.yaml

# 查看 Pod 状态
kubectl get pods -l app=java-web

# 查看 Service
kubectl get svc java-web

# 查看 Endpoints（观察就绪探针效果）
kubectl get endpoints java-web

# 实时观察 Pod 状态变化
kubectl get pods -l app=java-web -w

# 查看 Pod 事件（探针失败会记录）
kubectl describe pod <pod-name>

# 查看探针状态
curl http://<节点IP>:30080/api/health
curl http://<节点IP>:30080/api/ready
```

## 🧪 测试说明

项目包含三组单元测试（共 15 个用例）：

- **UserTest**（9 个） — 测试 User 模型的构造、验证逻辑、getter/setter
- **HelloServletTest**（4 个） — 测试 Servlet 的 GET/POST 请求处理
- **HealthServletTest**（2 个） — 测试存活/就绪探针的状态码切换

```bash
./mvnw test
```

查看测试报告: `target/surefire-reports/index.html`

## 📄 License

MIT License
