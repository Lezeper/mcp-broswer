package com.mycli.mcp.browser.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class BrowserManager {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserManager.class);
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @Value("${browser.headless:false}")
    private boolean headless;
    
    @Value("${browser.timeout:30000}")
    private int timeout;
    
    @Value("${browser.window.width:1920}")
    private int windowWidth;
    
    @Value("${browser.window.height:1080}")
    private int windowHeight;
    
    @Value("${browser.driver.type:chrome}")
    private String driverType;
    
    public synchronized Map<String, Object> launchBrowser(Map<String, Object> options) {
        try {
            if (driver != null) {
                closeBrowser();
            }
            
            boolean isHeadless = options.getOrDefault("headless", headless) instanceof Boolean ? 
                (Boolean) options.getOrDefault("headless", headless) : headless;
            
            Map<String, Integer> viewport = (Map<String, Integer>) options.get("viewport");
            int width = viewport != null && viewport.containsKey("width") ? 
                viewport.get("width") : windowWidth;
            int height = viewport != null && viewport.containsKey("height") ? 
                viewport.get("height") : windowHeight;
            
            if ("firefox".equalsIgnoreCase(driverType)) {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (isHeadless) {
                    firefoxOptions.addArguments("--headless");
                }
                firefoxOptions.addArguments("--width=" + width);
                firefoxOptions.addArguments("--height=" + height);
                driver = new FirefoxDriver(firefoxOptions);
            } else {
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (isHeadless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments("--window-size=" + width + "," + height);
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                driver = new ChromeDriver(chromeOptions);
            }
            
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(timeout));
            wait = new WebDriverWait(driver, Duration.ofMillis(timeout));
            
            log.info("Browser launched successfully: {} (headless: {})", driverType, isHeadless);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("browserType", driverType);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to launch browser", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> navigate(String url, String waitUntil) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            driver.get(url);
            
            if ("networkidle0".equals(waitUntil) || "networkidle2".equals(waitUntil)) {
                Thread.sleep(2000); // Simple wait for network idle
            }
            
            String title = driver.getTitle();
            String currentUrl = driver.getCurrentUrl();
            
            log.info("Navigated to: {} (title: {})", currentUrl, title);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("title", title);
            result.put("url", currentUrl);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to navigate to URL: " + url, e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> screenshot(boolean fullPage, String selector) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            byte[] screenshotBytes;
            
            if (selector != null && !selector.isEmpty()) {
                WebElement element = driver.findElement(By.cssSelector(selector));
                screenshotBytes = element.getScreenshotAs(OutputType.BYTES);
            } else if (fullPage) {
                screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            } else {
                screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            }
            
            String base64Image = Base64.getEncoder().encodeToString(screenshotBytes);
            
            log.info("Screenshot taken successfully");
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("image", "data:image/png;base64," + base64Image);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to take screenshot", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> extractText(String selector, String format) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            String content;
            
            if (selector != null && !selector.isEmpty()) {
                WebElement element = driver.findElement(By.cssSelector(selector));
                if ("html".equals(format)) {
                    content = element.getAttribute("innerHTML");
                } else {
                    content = element.getText();
                }
            } else {
                if ("html".equals(format)) {
                    content = driver.getPageSource();
                } else {
                    content = driver.findElement(By.tagName("body")).getText();
                }
            }
            
            log.info("Text extracted successfully (format: {})", format);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("content", content);
            result.put("format", format);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to extract text", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> click(String selector, int clickCount) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
            
            for (int i = 0; i < clickCount; i++) {
                element.click();
                if (i < clickCount - 1) {
                    Thread.sleep(100); // Small delay between clicks
                }
            }
            
            log.info("Clicked element: {} (count: {})", selector, clickCount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("selector", selector);
            result.put("clickCount", clickCount);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to click element: " + selector, e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> type(String selector, String text, int delay) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
            element.clear();
            
            if (delay > 0) {
                for (char c : text.toCharArray()) {
                    element.sendKeys(String.valueOf(c));
                    Thread.sleep(delay);
                }
            } else {
                element.sendKeys(text);
            }
            
            log.info("Typed text in element: {}", selector);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("selector", selector);
            result.put("text", text);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to type in element: " + selector, e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> evaluate(String script) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Object result = js.executeScript(script);
            
            log.info("JavaScript executed successfully");
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("result", result != null ? result.toString() : null);
            return response;
            
        } catch (Exception e) {
            log.error("Failed to execute JavaScript", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> waitFor(String selector, String condition, int timeoutMs) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofMillis(timeoutMs));
            
            if (selector != null && !selector.isEmpty()) {
                if ("visible".equals(condition)) {
                    customWait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(selector)));
                } else if ("clickable".equals(condition)) {
                    customWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
                } else {
                    customWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
                }
            } else if (condition != null && !condition.isEmpty()) {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                customWait.until(driver -> js.executeScript("return " + condition));
            }
            
            log.info("Wait condition met: selector={}, condition={}", selector, condition);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("selector", selector);
            result.put("condition", condition);
            return result;
            
        } catch (Exception e) {
            log.error("Wait condition not met", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> getCookies(String url) {
        try {
            if (driver == null) {
                throw new IllegalStateException("Browser not launched. Please launch browser first.");
            }
            
            Set<Cookie> cookies;
            if (url != null && !url.isEmpty()) {
                String currentUrl = driver.getCurrentUrl();
                if (!currentUrl.startsWith(url)) {
                    driver.get(url);
                }
            }
            
            cookies = driver.manage().getCookies();
            
            List<Map<String, Object>> cookieList = new ArrayList<>();
            for (Cookie cookie : cookies) {
                Map<String, Object> cookieMap = new HashMap<>();
                cookieMap.put("name", cookie.getName());
                cookieMap.put("value", cookie.getValue());
                cookieMap.put("domain", cookie.getDomain());
                cookieMap.put("path", cookie.getPath());
                cookieMap.put("expiry", cookie.getExpiry());
                cookieMap.put("secure", cookie.isSecure());
                cookieMap.put("httpOnly", cookie.isHttpOnly());
                cookieList.add(cookieMap);
            }
            
            log.info("Retrieved {} cookies", cookieList.size());
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("cookies", cookieList);
            return result;
            
        } catch (Exception e) {
            log.error("Failed to get cookies", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized Map<String, Object> closeBrowser() {
        try {
            if (driver == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("status", "error");
                result.put("error", "No browser is currently running");
                return result;
            }
            
            driver.quit();
            driver = null;
            wait = null;
            log.info("Browser closed successfully");
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("message", "Browser closed");
            return result;
            
        } catch (Exception e) {
            log.error("Failed to close browser", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    public synchronized boolean isBrowserRunning() {
        return driver != null;
    }
    
    @PreDestroy
    public void cleanup() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                log.error("Error closing browser during cleanup", e);
            }
        }
    }
}