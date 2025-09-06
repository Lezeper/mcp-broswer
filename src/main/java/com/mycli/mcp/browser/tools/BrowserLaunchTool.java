package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class BrowserLaunchTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserLaunchTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserLaunchTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_launch", description = "Launch a new browser instance")
    public Map<String, Object> launchBrowser(
            @ToolParam(description = "Run browser in headless mode", required = false) Boolean headless,
            @ToolParam(description = "Viewport width in pixels", required = false) Integer viewportWidth,
            @ToolParam(description = "Viewport height in pixels", required = false) Integer viewportHeight) {
        
        log.info("Launching browser - headless: {}, viewport: {}x{}", headless, viewportWidth, viewportHeight);
        
        Map<String, Object> options = new HashMap<>();
        if (headless != null) {
            options.put("headless", headless);
        }
        
        if (viewportWidth != null && viewportHeight != null) {
            Map<String, Integer> viewport = new HashMap<>();
            viewport.put("width", viewportWidth);
            viewport.put("height", viewportHeight);
            options.put("viewport", viewport);
        }
        
        return browserManager.launchBrowser(options);
    }
}