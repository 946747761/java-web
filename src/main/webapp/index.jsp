<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Java Web CI/CD Demo</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, "Microsoft YaHei", sans-serif; background: #f5f5f5; color: #333; }
        .container { max-width: 900px; margin: 0 auto; padding: 40px 20px; }
        .card { background: #fff; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.1); padding: 30px; margin-bottom: 20px; }
        h1 { color: #2c3e50; margin-bottom: 10px; }
        h2 { color: #2c3e50; margin-bottom: 15px; }
        .subtitle { color: #7f8c8d; margin-bottom: 20px; }
        .greeting { font-size: 24px; color: #3498db; margin: 20px 0; }
        table { width: 100%; border-collapse: collapse; margin-top: 15px; }
        th, td { padding: 12px 15px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #3498db; color: #fff; }
        tr:hover { background: #f8f9fa; }
        .info { display: flex; gap: 20px; flex-wrap: wrap; margin-top: 15px; }
        .info-item { background: #ecf0f1; padding: 10px 15px; border-radius: 5px; }
        .info-item span { font-weight: bold; color: #2c3e50; }
        .footer { text-align: center; color: #95a5a6; margin-top: 30px; font-size: 14px; }
        a { color: #3498db; text-decoration: none; }
        a:hover { text-decoration: underline; }

        /* 探针控制面板样式 */
        .probe-panel { display: flex; gap: 20px; flex-wrap: wrap; }
        .probe-box { flex: 1; min-width: 300px; border: 2px solid #eee; border-radius: 8px; padding: 20px; }
        .probe-box h3 { margin-bottom: 10px; font-size: 16px; }
        .probe-box.liveness { border-color: #e74c3c; }
        .probe-box.readiness { border-color: #f39c12; }
        .probe-box h3.liveness { color: #e74c3c; }
        .probe-box h3.readiness { color: #f39c12; }
        .probe-status { font-size: 14px; padding: 8px 12px; border-radius: 4px; margin: 10px 0; background: #f8f9fa; font-family: monospace; }
        .probe-buttons { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 10px; }
        .probe-buttons button { padding: 8px 16px; border: none; border-radius: 4px; cursor: pointer; font-size: 13px; color: #fff; }
        .btn-200 { background: #27ae60; }
        .btn-404 { background: #e67e22; }
        .btn-500 { background: #e74c3c; }
        .btn-503 { background: #8e44ad; }
        .probe-buttons button:hover { opacity: 0.85; }
        .probe-desc { font-size: 13px; color: #7f8c8d; margin-top: 10px; line-height: 1.6; }
    </style>
</head>
<body>
<div class="container">
    <div class="card">
        <h1>🚀 Java Web CI/CD Demo</h1>
        <p class="subtitle">这是一个用于演示 CI/CD 流水线和 K8s 探针的 Java Web 项目</p>

        <div class="greeting">
            <%= request.getAttribute("greeting") != null ? request.getAttribute("greeting") : "Hello, World!" %>
        </div>

        <div class="info">
            <div class="info-item">⏰ 时间: <span id="currentTime"></span></div>
            <div class="info-item">📦 版本: <span>1.0.0</span></div>
            <div class="info-item">🖥️ Pod: <span id="podName">-</span></div>
        </div>
    </div>

    <div class="card">
        <h2>🔬 K8s 探针演示</h2>
        <p style="margin-bottom: 15px; color: #7f8c8d;">点击按钮修改探针返回的 HTTP 状态码，观察 K8s 的行为变化：</p>

        <div class="probe-panel">
            <div class="probe-box liveness">
                <h3 class="liveness">❤️ 存活探针 (Liveness Probe)</h3>
                <div style="font-size:13px; color:#666;">接口: <code>GET /api/health</code></div>
                <div class="probe-status" id="livenessStatus">加载中...</div>
                <div class="probe-buttons">
                    <button class="btn-200" onclick="setProbe('health', 200)">200 正常</button>
                    <button class="btn-404" onclick="setProbe('health', 404)">404 故障</button>
                    <button class="btn-500" onclick="setProbe('health', 500)">500 错误</button>
                    <button class="btn-503" onclick="setProbe('health', 503)">503 停机</button>
                </div>
                <div class="probe-desc">
                    💡 <strong>失败时 K8s 会重启容器</strong><br>
                    连续失败 3 次（配置的阈值）后，K8s 认为容器已死，自动重启 Pod。
                </div>
            </div>

            <div class="probe-box readiness">
                <h3 class="readiness">🟡 就绪探针 (Readiness Probe)</h3>
                <div style="font-size:13px; color:#666;">接口: <code>GET /api/ready</code></div>
                <div class="probe-status" id="readinessStatus">加载中...</div>
                <div class="probe-buttons">
                    <button class="btn-200" onclick="setProbe('ready', 200)">200 就绪</button>
                    <button class="btn-404" onclick="setProbe('ready', 404)">404 未就绪</button>
                    <button class="btn-500" onclick="setProbe('ready', 500)">500 错误</button>
                    <button class="btn-503" onclick="setProbe('ready', 503)">503 不可用</button>
                </div>
                <div class="probe-desc">
                    💡 <strong>失败时 K8s 从 Service 摘除 Pod</strong><br>
                    Pod 不会被重启，但 Service 不再转发流量给它。恢复后自动重新加入。
                </div>
            </div>
        </div>
    </div>

    <div class="card">
        <h2>📋 用户列表 (演示数据)</h2>
        <table>
            <thead>
                <tr><th>ID</th><th>姓名</th><th>邮箱</th></tr>
            </thead>
            <tbody>
                <%
                    java.util.List<com.example.web.model.User> users =
                        (java.util.List<com.example.web.model.User>) request.getAttribute("users");
                    if (users != null) {
                        for (com.example.web.model.User u : users) {
                %>
                <tr>
                    <td><%= u.getId() %></td>
                    <td><%= u.getName() %></td>
                    <td><%= u.getEmail() %></td>
                </tr>
                <%
                        }
                    }
                %>
            </tbody>
        </table>
    </div>

    <div class="footer">
        <p>Powered by Java Servlet | Built with Maven | Deployed via CI/CD</p>
    </div>
</div>

<script>
    function updateTime() {
        var now = new Date();
        var y = now.getFullYear();
        var M = String(now.getMonth() + 1).padStart(2, '0');
        var d = String(now.getDate()).padStart(2, '0');
        var h = String(now.getHours()).padStart(2, '0');
        var m = String(now.getMinutes()).padStart(2, '0');
        var s = String(now.getSeconds()).padStart(2, '0');
        document.getElementById('currentTime').textContent = y + '-' + M + '-' + d + ' ' + h + ':' + m + ':' + s;
    }

    function refreshStatus() {
        fetch('/api/health').then(r => r.json()).then(d => {
            document.getElementById('livenessStatus').textContent =
                'HTTP ' + d.httpStatus + ' | ' + d.status + ' | Pod: ' + d.pod;
            document.getElementById('podName').textContent = d.pod;
        }).catch(e => {
            document.getElementById('livenessStatus').textContent = '连接失败: ' + e.message;
        });

        fetch('/api/ready').then(r => r.json()).then(d => {
            document.getElementById('readinessStatus').textContent =
                'HTTP ' + d.httpStatus + ' | ' + d.status + ' | Pod: ' + d.pod;
        }).catch(e => {
            document.getElementById('readinessStatus').textContent = '连接失败: ' + e.message;
        });
    }

    function setProbe(type, status) {
        fetch('/api/' + type + '?status=' + status, {method: 'POST'})
            .then(r => r.json())
            .then(d => {
                alert(d.message);
                refreshStatus();
            })
            .catch(e => alert('设置失败: ' + e.message));
    }

    updateTime();
    setInterval(updateTime, 1000);
    refreshStatus();
    setInterval(refreshStatus, 3000);
</script>
</body>
</html>
