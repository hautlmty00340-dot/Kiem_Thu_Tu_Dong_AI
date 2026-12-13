package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public RegisterPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public RegisterPage open() {
        driver.get(baseUrl + "/register");
        wait.until(d -> d.findElement(By.id("register-form")).isDisplayed());
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        driver.findElement(By.id("username")).clear();
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("email")).clear();
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("confirmPassword")).clear();
        driver.findElement(By.id("confirmPassword")).sendKeys(confirmPassword);
        driver.findElement(By.id("btn-register")).click();
        wait.until(d -> d.getCurrentUrl().contains("/login?registered=true")
                || !d.findElements(By.id("error-msg")).isEmpty());
    }

    public boolean hasError() {
        return !driver.findElements(By.id("error-msg")).isEmpty();
    }
}
