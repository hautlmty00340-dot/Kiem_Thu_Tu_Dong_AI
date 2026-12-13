package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import com.demo.selenium.pages.RegisterPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.testng.Assert.*;

public class MiniShopSeleniumTest {
    private final String baseUrl = System.getProperty("minishop.baseUrl", "http://localhost:8080");
    private WebDriver driver;
    private String cleanupProductCode;

    @BeforeMethod
    public void startBrowser() {
        cleanupProductCode = null;
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-gpu", "--window-size=1440,1000");
        driver = new ChromeDriver(options);
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowserAndCleanTestProduct() {
        if (driver == null) return;
        if (cleanupProductCode != null) {
            try {
                ProductPage products = new ProductPage(driver, baseUrl).open();
                if (products.hasProduct(cleanupProductCode)) products.delete(cleanupProductCode);
            } catch (RuntimeException ignored) {
                // Cleanup is best-effort so it does not replace the test's primary result.
            }
        }
        driver.quit();
    }

    @Test
    public void tcSe01_registerNewUserAndLogin() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String username = "qa" + suffix;
        String email = username + "@example.vn";

        new RegisterPage(driver, baseUrl).open().register(username, email, "Abc123", "Abc123");
        assertTrue(driver.getCurrentUrl().contains("/login?registered=true"));
        new LoginPage(driver, baseUrl).login(username, "Abc123");
        assertTrue(driver.getCurrentUrl().contains("/products"));
        assertTrue(driver.findElement(By.id("welcome-user")).getText().contains(username));
    }

    @Test
    public void tcSe02_registrationRejectsExistingUsername() {
        RegisterPage register = new RegisterPage(driver, baseUrl).open();
        register.register("admin", "new-user@example.vn", "Abc123", "Abc123");

        assertTrue(register.hasError());
        assertTrue(driver.getCurrentUrl().contains("/register"));
    }

    @Test
    public void tcSe03_activeAdminCanLogin() {
        LoginPage login = new LoginPage(driver, baseUrl).open();
        login.login("admin", "Admin@123");

        assertTrue(login.isOnProducts());
        assertTrue(driver.findElement(By.id("welcome-user")).getText().contains("admin"));
    }

    @Test
    public void tcSe04_wrongPasswordShowsLoginError() {
        LoginPage login = new LoginPage(driver, baseUrl).open();
        login.login("admin", "Wrong@123");

        assertTrue(login.hasError());
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    public void tcSe05_unauthenticatedProductsRedirectAndAuthenticatedSearchWorks() {
        ProductPage products = new ProductPage(driver, baseUrl).open();
        assertTrue(driver.getCurrentUrl().contains("/login"));

        new LoginPage(driver, baseUrl).login("admin", "Admin@123");
        products.open().search("sp001");
        assertTrue(products.hasProduct("SP001"));
        assertEquals(products.rows().size(), 1);
    }

    @Test
    public void tcSe06_createProductAppearsInList() {
        new LoginPage(driver, baseUrl).open().login("admin", "Admin@123");
        String code = "SEL-ADD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        cleanupProductCode = code;

        ProductPage products = new ProductPage(driver, baseUrl);
        products.create(code, "Selenium Added Product");

        assertTrue(products.hasProduct(code));
        assertFalse(products.hasError());
    }

    @Test
    public void tcSe07_editProductUpdatesSelectedRow() {
        new LoginPage(driver, baseUrl).open().login("admin", "Admin@123");
        String code = "SEL-EDIT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        cleanupProductCode = code;
        ProductPage products = new ProductPage(driver, baseUrl);
        products.create(code, "Selenium Before Edit");
        products.editName(code, "Selenium After Edit");

        assertFalse(products.hasError(), "Editing should not fall through to duplicate-code create");
        assertEquals(products.productName(code), "Selenium After Edit");
    }

    @Test
    public void tcSe08_deleteProductRemovesOnlySelectedRow() {
        new LoginPage(driver, baseUrl).open().login("admin", "Admin@123");
        String code = "SEL-DEL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        cleanupProductCode = code;
        ProductPage products = new ProductPage(driver, baseUrl);
        products.create(code, "Selenium Delete Product");
        assertTrue(products.hasProduct(code));

        products.delete(code);
        cleanupProductCode = null;
        assertFalse(products.hasProduct(code));
    }
}
