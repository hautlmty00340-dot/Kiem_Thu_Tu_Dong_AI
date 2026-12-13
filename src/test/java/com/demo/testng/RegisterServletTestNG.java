package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class RegisterServletTestNG {
    private final DataStore dataStore = DataStore.getInstance();

    @BeforeMethod
    public void resetData() {
        dataStore.reset();
    }

    @Test(groups = {"smoke", "regression"})
    public void tcTn03_validRegistrationRedirectsToLogin() throws Exception {
        RegisterServlet servlet = new RegisterServlet();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getParameter("username")).thenReturn("qa_register");
        when(request.getParameter("email")).thenReturn("qa_register@example.vn");
        when(request.getParameter("password")).thenReturn("Abc123");
        when(request.getParameter("confirmPassword")).thenReturn("Abc123");
        when(request.getContextPath()).thenReturn("");

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login?registered=true");
        assertTrue(dataStore.findUserByUsername("qa_register").isPresent());
        assertEquals(dataStore.findUserByUsername("qa_register").orElseThrow().getRole(), "USER");
    }

    @Test(groups = "regression")
    public void tcTn04_invalidRegistrationForwardsErrorAndDoesNotAddUser() throws Exception {
        RegisterServlet servlet = new RegisterServlet();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("new@example.vn");
        when(request.getParameter("password")).thenReturn("Abc123");
        when(request.getParameter("confirmPassword")).thenReturn("Abc123");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        int before = dataStore.getUsers().size();

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("ton tai"));
        verify(dispatcher).forward(request, response);
        assertEquals(dataStore.getUsers().size(), before);
    }
}
