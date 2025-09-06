package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserClickTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserClickTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserClickTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_click", description = "Click an element on the page")
    public Map<String, Object> click(
            @ToolParam(description = "CSS selector of element to click") String selector,
            @ToolParam(description = "Number of clicks", required = false) Integer clickCount) {
        
        log.info("Clicking element - selector: {}, clickCount: {}", selector, clickCount);
        
        return browserManager.click(
            selector,
            clickCount != null ? clickCount : 1
        );
    }
}