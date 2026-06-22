package com.example.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 健康检查 Servlet - 用于演示 K8s 存活探针和就绪探针
 *
 * /api/health - 存活探针 (livenessProbe)，检查应用是否存活
 * /api/ready  - 就绪探针 (readinessProbe)，检查应用是否就绪
 *
 * 通过 POST 请求可以动态修改返回的状态码，模拟故障场景
 */
@WebServlet(urlPatterns = {"/api/health", "/api/ready"})
public class HealthServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // 存活探针状态码（默认 200 = 正常）
    private static volatile int livenessStatus = 200;

    // 就绪探针状态码（默认 200 = 就绪）
    private static volatile int readinessStatus = 200;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        int statusCode;
        String probeType;

        if ("/api/health".equals(path)) {
            statusCode = livenessStatus;
            probeType = "liveness";
        } else {
            statusCode = readinessStatus;
            probeType = "readiness";
        }

        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(statusCode);

        String status = (statusCode == 200) ? "UP" : "DOWN";
        String json = String.format(
                "{\"probe\":\"%s\",\"status\":\"%s\",\"httpStatus\":%d,\"time\":\"%s\",\"pod\":\"%s\"}",
                probeType, status, statusCode, now, getHostName()
        );
        resp.getWriter().write(json);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();
        String statusParam = req.getParameter("status");

        if (statusParam == null || statusParam.isEmpty()) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"missing 'status' parameter\"}");
            return;
        }

        int newStatus;
        try {
            newStatus = Integer.parseInt(statusParam);
        } catch (NumberFormatException e) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"invalid status code\"}");
            return;
        }

        if ("/api/health".equals(path)) {
            livenessStatus = newStatus;
        } else {
            readinessStatus = newStatus;
        }

        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(200);
        String json = String.format(
                "{\"message\":\"%s probe status changed to %d\",\"pod\":\"%s\"}",
                "/api/health".equals(path) ? "liveness" : "readiness",
                newStatus, getHostName()
        );
        resp.getWriter().write(json);
    }

    private String getHostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }
}
