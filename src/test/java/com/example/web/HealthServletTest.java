package com.example.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("HealthServlet 测试")
class HealthServletTest {

    private HealthServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter stringWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new HealthServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);
    }

    @Test
    @DisplayName("GET /api/health - 默认返回 200")
    void testHealthDefault() throws Exception {
        when(request.getServletPath()).thenReturn("/api/health");

        servlet.doGet(request, response);

        verify(response).setStatus(200);
        String result = stringWriter.toString();
        assertTrue(result.contains("\"status\":\"UP\""));
        assertTrue(result.contains("\"probe\":\"liveness\""));
    }

    @Test
    @DisplayName("GET /api/ready - 默认返回 200")
    void testReadyDefault() throws Exception {
        when(request.getServletPath()).thenReturn("/api/ready");

        servlet.doGet(request, response);

        verify(response).setStatus(200);
        String result = stringWriter.toString();
        assertTrue(result.contains("\"status\":\"UP\""));
        assertTrue(result.contains("\"probe\":\"readiness\""));
    }

    @Test
    @DisplayName("POST 修改存活探针状态码")
    void testSetLivenessStatus() throws Exception {
        when(request.getServletPath()).thenReturn("/api/health");
        when(request.getParameter("status")).thenReturn("503");

        servlet.doPost(request, response);

        verify(response).setStatus(200);
        String result = stringWriter.toString();
        assertTrue(result.contains("503"));

        // 验证状态已改变
        StringWriter stringWriter2 = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(stringWriter2));
        servlet.doGet(request, response);
        verify(response).setStatus(503);

        // 恢复默认
        when(request.getParameter("status")).thenReturn("200");
        servlet.doPost(request, response);
    }

    @Test
    @DisplayName("POST 修改就绪探针状态码")
    void testSetReadinessStatus() throws Exception {
        when(request.getServletPath()).thenReturn("/api/ready");
        when(request.getParameter("status")).thenReturn("404");

        servlet.doPost(request, response);

        verify(response).setStatus(200);
        String result = stringWriter.toString();
        assertTrue(result.contains("404"));

        // 恢复默认
        when(request.getParameter("status")).thenReturn("200");
        servlet.doPost(request, response);
    }

    @Test
    @DisplayName("POST 缺少参数返回 400")
    void testMissingStatusParam() throws Exception {
        when(request.getServletPath()).thenReturn("/api/health");
        when(request.getParameter("status")).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).setStatus(400);
        String result = stringWriter.toString();
        assertTrue(result.contains("missing"));
    }
}
