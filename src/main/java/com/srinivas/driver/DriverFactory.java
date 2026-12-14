package com.srinivas.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DriverFactory {
    private static final ThreadLocal<WebDriver> TL_DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> TL_WAIT = new ThreadLocal<>();

    public static void initDriver(String browser, boolean headless) {
        WebDriver driver;
        if ("firefox".equalsIgnoreCase(browser)) {
            FirefoxOptions opts = new FirefoxOptions();
            if (headless) {
                opts.addArguments("-headless");
            }
            driver = new FirefoxDriver(opts);
        } else {
            ChromeOptions opts = new ChromeOptions();
            if (headless) {
                opts.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
            }
            driver = new ChromeDriver(opts);
        }
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        if (!headless) {
            driver.manage().window().maximize();
        }
        TL_DRIVER.set(driver);
        TL_WAIT.set(new WebDriverWait(driver, Duration.ofSeconds(30)));
    }

    public static WebDriver getDriver() {
        return TL_DRIVER.get();
    }

    public static WebDriverWait getWait() {
        return TL_WAIT.get();
    }

    public static void quitDriver() {
        if (TL_DRIVER.get() != null) {
            TL_DRIVER.get().quit();
            TL_DRIVER.remove();
            TL_WAIT.remove();
        }
    }
}
