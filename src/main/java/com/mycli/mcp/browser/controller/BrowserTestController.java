package com.mycli.mcp.browser.controller;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/browser")
@CrossOrigin(origins = "*")
public class BrowserTestController {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserTestController.class);
    
    private final BrowserManager browserManager;
    
    public BrowserTestController(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @PostMapping("/launch")
    public ResponseEntity<Map<String, Object>> launchBrowser(@RequestBody(required = false) LaunchRequest request) {
        log.info("REST API: Launching browser");
        
        Map<String, Object> options = new HashMap<>();
        if (request != null) {
            if (request.getHeadless() != null) {
                options.put("headless", request.getHeadless());
            }
            if (request.getViewportWidth() != null && request.getViewportHeight() != null) {
                Map<String, Integer> viewport = new HashMap<>();
                viewport.put("width", request.getViewportWidth());
                viewport.put("height", request.getViewportHeight());
                options.put("viewport", viewport);
            }
        }
        
        Map<String, Object> result = browserManager.launchBrowser(options);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/navigate")
    public ResponseEntity<Map<String, Object>> navigate(@RequestBody NavigateRequest request) {
        log.info("REST API: Navigating to {}", request.getUrl());
        
        Map<String, Object> result = browserManager.navigate(
            request.getUrl(),
            request.getWaitUntil() != null ? request.getWaitUntil() : "load"
        );
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/screenshot")
    public ResponseEntity<Map<String, Object>> screenshot(@RequestBody(required = false) ScreenshotRequest request) {
        log.info("REST API: Taking screenshot");
        
        boolean fullPage = request != null && request.getFullPage() != null ? request.getFullPage() : false;
        String selector = request != null ? request.getSelector() : null;
        
        Map<String, Object> result = browserManager.screenshot(fullPage, selector);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/extract-text")
    public ResponseEntity<Map<String, Object>> extractText(@RequestBody(required = false) ExtractTextRequest request) {
        log.info("REST API: Extracting text");
        
        String selector = request != null ? request.getSelector() : null;
        String format = request != null && request.getFormat() != null ? request.getFormat() : "text";
        
        Map<String, Object> result = browserManager.extractText(selector, format);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/click")
    public ResponseEntity<Map<String, Object>> click(@RequestBody ClickRequest request) {
        log.info("REST API: Clicking element {}", request.getSelector());
        
        int clickCount = request.getClickCount() != null ? request.getClickCount() : 1;
        
        Map<String, Object> result = browserManager.click(request.getSelector(), clickCount);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/type")
    public ResponseEntity<Map<String, Object>> type(@RequestBody TypeRequest request) {
        log.info("REST API: Typing text in {}", request.getSelector());
        
        int delay = request.getDelay() != null ? request.getDelay() : 0;
        
        Map<String, Object> result = browserManager.type(request.getSelector(), request.getText(), delay);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/evaluate")
    public ResponseEntity<Map<String, Object>> evaluate(@RequestBody EvaluateRequest request) {
        log.info("REST API: Executing JavaScript");
        
        Map<String, Object> result = browserManager.evaluate(request.getScript());
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/wait-for")
    public ResponseEntity<Map<String, Object>> waitFor(@RequestBody WaitForRequest request) {
        log.info("REST API: Waiting for condition");
        
        int timeout = request.getTimeout() != null ? request.getTimeout() : 30000;
        
        Map<String, Object> result = browserManager.waitFor(
            request.getSelector(),
            request.getCondition(),
            timeout
        );
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/get-cookies")
    public ResponseEntity<Map<String, Object>> getCookies(@RequestBody(required = false) GetCookiesRequest request) {
        log.info("REST API: Getting cookies");
        
        String url = request != null ? request.getUrl() : null;
        
        Map<String, Object> result = browserManager.getCookies(url);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/close")
    public ResponseEntity<Map<String, Object>> closeBrowser() {
        log.info("REST API: Closing browser");
        
        Map<String, Object> result = browserManager.closeBrowser();
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "MCP Browser Server");
        status.put("version", "1.0.0");
        status.put("status", "running");
        status.put("browserRunning", browserManager.isBrowserRunning());
        status.put("endpoints", Map.of(
            "launch", "POST /api/browser/launch",
            "navigate", "POST /api/browser/navigate",
            "screenshot", "POST /api/browser/screenshot",
            "extractText", "POST /api/browser/extract-text",
            "click", "POST /api/browser/click",
            "type", "POST /api/browser/type",
            "evaluate", "POST /api/browser/evaluate",
            "waitFor", "POST /api/browser/wait-for",
            "getCookies", "POST /api/browser/get-cookies",
            "close", "POST /api/browser/close"
        ));
        return ResponseEntity.ok(status);
    }
    
    // Request DTOs
    public static class LaunchRequest {
        private Boolean headless;
        private Integer viewportWidth;
        private Integer viewportHeight;
        
        // Getters and setters
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
        public Integer getViewportWidth() { return viewportWidth; }
        public void setViewportWidth(Integer viewportWidth) { this.viewportWidth = viewportWidth; }
        public Integer getViewportHeight() { return viewportHeight; }
        public void setViewportHeight(Integer viewportHeight) { this.viewportHeight = viewportHeight; }
    }
    
    public static class NavigateRequest {
        private String url;
        private String waitUntil;
        
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getWaitUntil() { return waitUntil; }
        public void setWaitUntil(String waitUntil) { this.waitUntil = waitUntil; }
    }
    
    public static class ScreenshotRequest {
        private Boolean fullPage;
        private String selector;
        
        public Boolean getFullPage() { return fullPage; }
        public void setFullPage(Boolean fullPage) { this.fullPage = fullPage; }
        public String getSelector() { return selector; }
        public void setSelector(String selector) { this.selector = selector; }
    }
    
    public static class ExtractTextRequest {
        private String selector;
        private String format;
        
        public String getSelector() { return selector; }
        public void setSelector(String selector) { this.selector = selector; }
        public String getFormat() { return format; }
        public void setFormat(String format) { this.format = format; }
    }
    
    public static class ClickRequest {
        private String selector;
        private Integer clickCount;
        
        public String getSelector() { return selector; }
        public void setSelector(String selector) { this.selector = selector; }
        public Integer getClickCount() { return clickCount; }
        public void setClickCount(Integer clickCount) { this.clickCount = clickCount; }
    }
    
    public static class TypeRequest {
        private String selector;
        private String text;
        private Integer delay;
        
        public String getSelector() { return selector; }
        public void setSelector(String selector) { this.selector = selector; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public Integer getDelay() { return delay; }
        public void setDelay(Integer delay) { this.delay = delay; }
    }
    
    public static class EvaluateRequest {
        private String script;
        
        public String getScript() { return script; }
        public void setScript(String script) { this.script = script; }
    }
    
    public static class WaitForRequest {
        private String selector;
        private String condition;
        private Integer timeout;
        
        public String getSelector() { return selector; }
        public void setSelector(String selector) { this.selector = selector; }
        public String getCondition() { return condition; }
        public void setCondition(String condition) { this.condition = condition; }
        public Integer getTimeout() { return timeout; }
        public void setTimeout(Integer timeout) { this.timeout = timeout; }
    }
    
    public static class GetCookiesRequest {
        private String url;
        
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }
}