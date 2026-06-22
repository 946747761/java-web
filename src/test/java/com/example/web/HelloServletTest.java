package com.example.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("HelloServlet 测试")
class HelloServletTest {

    private HelloServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new HelloServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        // 初始化 ServletConfig，避免 getServletContext() 抛 IllegalStateException
        ServletConfig servletConfig = mock(ServletConfig.class);
        ServletContext servletContext = mock(ServletContext.class);
        when(servletConfig.getServletContext()).thenReturn(servletContext);
        when(servletContext.getMajorVersion()).thenReturn(4);
        when(servletContext.getMinorVersion()).thenReturn(0);
        servlet.init(servletConfig);
    }

    @Test
    @DisplayName("GET 请求 - 默认参数")
    void testDoGetDefault() throws Exception {
        when(request.getParameter("name")).thenReturn(null);
        when(request.getRequestDispatcher("/index.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("greeting", "Hello, World!");
        verify(request).setAttribute(eq("currentTime"), anyString());
        verify(request).setAttribute("version", "4.0");
        verify(request).setAttribute(eq("users"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("GET 请求 - 带名称参数")
    void testDoGetWithName() throws Exception {
        when(request.getParameter("name")).thenReturn("CI/CD");
        when(request.getRequestDispatcher("/index.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("greeting", "Hello, CI/CD!");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("GET 请求 - 空名称参数")
    void testDoGetEmptyName() throws Exception {
        when(request.getParameter("name")).thenReturn("   ");
        when(request.getRequestDispatcher("/index.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("greeting", "Hello, World!");
    }

    @Test
    @DisplayName("POST 请求 - 返回 JSON")
    void testDoPost() throws Exception {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);

        servlet.doPost(request, response);

        verify(response).setContentType("application/json;charset=UTF-8");
        String result = stringWriter.toString();
        assertTrue(result.contains("\"status\":\"ok\""));
        assertTrue(result.contains("POST request received"));
    }
}
