package com.mycli.mcp.browser.model;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.LocalDateTime;

public class BrowserSession {
    private final String sessionId;
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final LocalDateTime createdAt;
    private LocalDateTime lastUsed;
    
    public BrowserSession(String sessionId, WebDriver driver, WebDriverWait wait) {
        this.sessionId = sessionId;
        this.driver = driver;
        this.wait = wait;
        this.createdAt = LocalDateTime.now();
        this.lastUsed = LocalDateTime.now();
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public WebDriver getDriver() {
        updateLastUsed();
        return driver;
    }
    
    public WebDriverWait getWait() {
        updateLastUsed();
        return wait;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getLastUsed() {
        return lastUsed;
    }
    
    private void updateLastUsed() {
        this.lastUsed = LocalDateTime.now();
    }
    
    public void close() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                // Log but don't throw - we want cleanup to continue
                System.err.println("Error closing browser session " + sessionId + ": " + e.getMessage());
            }
        }
    }
}