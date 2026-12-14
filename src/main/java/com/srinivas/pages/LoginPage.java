package com.srinivas.pages;

import org.openqa.selenium.By;

public class LoginPage extends BasePage {
    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By dashboardHeader = By.xpath("//h6[normalize-space()='Dashboard']");

    public void open(String baseUrl) {
        driver().get(baseUrl + "/web/index.php/auth/login");
    }

    public void login(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        isVisible(dashboardHeader);
    }
}
