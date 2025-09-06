package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserScreenshotTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserScreenshotTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserScreenshotTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_screenshot", description = "Take a screenshot of the current page")
    public Map<String, Object> screenshot(
            @ToolParam(description = "Capture full page screenshot", required = false) Boolean fullPage,
            @ToolParam(description = "CSS selector of element to capture", required = false) String selector) {
        
        log.info("Taking screenshot - fullPage: {}, selector: {}", fullPage, selector);
        
        return browserManager.screenshot(
            fullPage != null ? fullPage : false,
            selector
        );
    }
}