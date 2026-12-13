package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class LoginServletTestNG {
    private final DataStore dataStore = DataStore.getInstance();

    @BeforeMethod
    public void resetData() {
        dataStore.reset();
    }

    @Test(groups = {"smoke", "regression"})
    public void tcTn01_validLoginCreatesSessionAndRedirects() throws Exception {
        LoginServlet servlet = new LoginServlet();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin@123");
        when(request.getContextPath()).thenReturn("");
        when(request.getSession(true)).thenReturn(session);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("currentUser"), argThat(value ->
                value instanceof com.demo.model.User user && "admin".equals(user.getUsername())));
        verify(response).sendRedirect("/products");
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test(groups = {"smoke", "regression"})
    public void tcTn02_invalidLoginForwardsErrorWithoutCreatingSession() throws Exception {
        LoginServlet servlet = new LoginServlet();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getParameter("username")).thenReturn("lockeduser");
        when(request.getParameter("password")).thenReturn("Lock@123");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("khoa"));
        verify(request).setAttribute("username", "lockeduser");
        verify(dispatcher).forward(request, response);
        verify(request, never()).getSession(true);
    }
}
