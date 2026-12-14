package com.srinivas.pages;

import com.srinivas.driver.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {

    private static final By LOADER = By.cssSelector(".oxd-form-loader");

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    protected WebDriverWait getWait() {
        return DriverFactory.getWait();
    }

    protected void waitForLoader() {
        List<WebElement> loaders = driver().findElements(LOADER);
        if (!loaders.isEmpty()) {
            getWait().ignoring(StaleElementReferenceException.class)
                     .until(ExpectedConditions.invisibilityOfAllElements(loaders));
        }
    }

    protected void click(By locator) {
        waitForLoader();
        getWait().ignoring(StaleElementReferenceException.class)
                 .ignoring(ElementClickInterceptedException.class)
                 .until(ExpectedConditions.elementToBeClickable(locator))
                 .click();
    }

    protected void type(By locator, String text) {
        waitForLoader();
        WebElement el = getWait().ignoring(StaleElementReferenceException.class)
                                 .until(ExpectedConditions.elementToBeClickable(locator));
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return getWait().ignoring(StaleElementReferenceException.class)
                        .until(ExpectedConditions.visibilityOfElementLocated(locator))
                        .getText();
    }

    protected boolean isVisible(By locator) {
        return getWait().ignoring(StaleElementReferenceException.class)
                        .until(ExpectedConditions.visibilityOfElementLocated(locator))
                        .isDisplayed();
    }

    protected boolean isPresentVisible(By locator, int timeoutSeconds) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds));
            return shortWait.ignoring(StaleElementReferenceException.class)
                            .until(ExpectedConditions.visibilityOfElementLocated(locator))
                            .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
