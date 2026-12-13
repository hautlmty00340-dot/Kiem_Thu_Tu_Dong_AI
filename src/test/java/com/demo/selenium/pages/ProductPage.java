package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public ProductPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public ProductPage open() {
        driver.get(baseUrl + "/products");
        return this;
    }

    public void search(String keyword) {
        WebElement input = wait.until(d -> d.findElement(By.id("search-input")));
        input.clear();
        input.sendKeys(keyword);
        driver.findElement(By.id("btn-search")).click();
        wait.until(d -> d.findElement(By.id("product-table")).isDisplayed());
    }

    public void create(String code, String name) {
        wait.until(d -> d.findElement(By.id("product-form")).isDisplayed());
        driver.findElement(By.id("product-code")).clear();
        driver.findElement(By.id("product-code")).sendKeys(code);
        driver.findElement(By.id("product-name")).clear();
        driver.findElement(By.id("product-name")).sendKeys(name);
        driver.findElement(By.id("product-price")).clear();
        driver.findElement(By.id("product-price")).sendKeys("10000");
        driver.findElement(By.id("product-quantity")).clear();
        driver.findElement(By.id("product-quantity")).sendKeys("2");
        driver.findElement(By.id("product-category")).clear();
        driver.findElement(By.id("product-category")).sendKeys("QA Test");
        driver.findElement(By.id("btn-save")).click();
        wait.until(d -> !d.findElements(By.cssSelector("#product-table tbody tr[data-product-code='" + code + "']")).isEmpty()
                || !d.findElements(By.id("error-msg")).isEmpty());
    }

    public boolean hasProduct(String code) {
        return !driver.findElements(By.cssSelector(
                "#product-table tbody tr[data-product-code='" + code + "']")).isEmpty();
    }

    public String productName(String code) {
        WebElement row = row(code);
        return row.findElements(By.tagName("td")).get(2).getText();
    }

    public boolean hasError() {
        return !driver.findElements(By.id("error-msg")).isEmpty();
    }

    public void editName(String code, String newName) {
        row(code).findElement(By.cssSelector("a.btn-edit")).click();
        wait.until(d -> d.findElement(By.id("product-form")).isDisplayed());
        WebElement name = driver.findElement(By.id("product-name"));
        name.clear();
        name.sendKeys(newName);
        driver.findElement(By.id("btn-save")).click();
        wait.until(d -> !d.findElements(By.id("success-msg")).isEmpty()
                || !d.findElements(By.id("error-msg")).isEmpty());
    }

    public void delete(String code) {
        WebElement row = row(code);
        row.findElement(By.cssSelector("a.btn-delete")).click();
        wait.until(d -> d.findElements(By.cssSelector(
                "#product-table tbody tr[data-product-code='" + code + "']")).isEmpty());
    }

    public List<WebElement> rows() {
        return driver.findElements(By.cssSelector("#product-table tbody tr"));
    }

    private WebElement row(String code) {
        try {
            return wait.until(d -> d.findElement(By.cssSelector(
                    "#product-table tbody tr[data-product-code='" + code + "']")));
        } catch (NoSuchElementException e) {
            throw e;
        }
    }
}
