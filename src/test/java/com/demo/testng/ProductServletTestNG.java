package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class ProductServletTestNG {
    private final DataStore dataStore = DataStore.getInstance();

    @BeforeMethod
    public void resetData() {
        dataStore.reset();
    }

    @Test(groups = "regression")
    public void tcTn05_productsMustRejectUnauthenticatedGetAndPost() throws Exception {
        ProductServlet servlet = new ProductServlet(new ProductService(dataStore));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getContextPath()).thenReturn("");
        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getParameter("code")).thenReturn("UNAUTH-POST");
        when(request.getParameter("name")).thenReturn("Unauth Product");
        when(request.getParameter("price")).thenReturn("1000");
        when(request.getParameter("quantity")).thenReturn("1");
        when(request.getParameter("category")).thenReturn("Test");
        int before = dataStore.getProducts().size();

        servlet.doGet(request, response);
        servlet.doPost(request, response);

        assertEquals(dataStore.getProducts().size(), before,
                "Unauthenticated POST must not create a product");
        verify(response, times(2)).sendRedirect("/login");
    }

    @Test(groups = {"smoke", "regression"})
    public void tcTn06_authenticatedListSearchForwardsMatchingProducts() throws Exception {
        ProductServlet servlet = new ProductServlet(new ProductService(dataStore));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "x", "a@b.vn", "ADMIN", true));
        when(request.getParameter("keyword")).thenReturn("sp001");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("products"), argThat(value -> {
            List<?> list = (List<?>) value;
            return list.size() == 1 && "SP001".equals(((com.demo.model.Product) list.get(0)).getCode());
        }));
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"})
    public void tcTn07_validProductPostCreatesProductAndForwardsSuccess() throws Exception {
        ProductServlet servlet = new ProductServlet(new ProductService(dataStore));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getParameter("code")).thenReturn("TN-CREATE-01");
        when(request.getParameter("name")).thenReturn("Test Product");
        when(request.getParameter("price")).thenReturn("1000");
        when(request.getParameter("quantity")).thenReturn("3");
        when(request.getParameter("category")).thenReturn("Test");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        servlet.doPost(request, response);

        assertTrue(dataStore.findProductByCode("TN-CREATE-01").isPresent());
        verify(request).setAttribute("success", "Them san pham thanh cong!");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = "regression")
    public void tcTn08EditFormProductIdMustUpdateTheSelectedProduct() throws Exception {
        ProductServlet servlet = new ProductServlet(new ProductService(dataStore));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getParameter("productId")).thenReturn("1");
        when(request.getParameter("code")).thenReturn("SP001");
        when(request.getParameter("name")).thenReturn("Updated Keyboard");
        when(request.getParameter("price")).thenReturn("2000000");
        when(request.getParameter("quantity")).thenReturn("10");
        when(request.getParameter("category")).thenReturn("Test");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        servlet.doPost(request, response);

        assertEquals(dataStore.findProductById(1).orElseThrow().getName(), "Updated Keyboard",
                "The selected product should be updated, not treated as a create request");
    }
}
