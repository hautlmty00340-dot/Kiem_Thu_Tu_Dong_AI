package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public LoginPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        wait.until(d -> d.findElement(By.id("login-form")).isDisplayed());
        return this;
    }

    public void login(String username, String password) {
        driver.findElement(By.id("username")).clear();
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("btn-login")).click();
        wait.until(d -> d.getCurrentUrl().contains("/products")
                || !d.findElements(By.id("error-msg")).isEmpty());
    }

    public boolean hasError() {
        return !driver.findElements(By.id("error-msg")).isEmpty();
    }

    public String errorText() {
        return driver.findElement(By.id("error-msg")).getText();
    }

    public boolean isOnProducts() {
        return wait.until(d -> d.getCurrentUrl().contains("/products"));
    }
}
