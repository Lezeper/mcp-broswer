package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserNavigateTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserNavigateTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserNavigateTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_navigate", description = "Navigate to a URL in the active browser")
    public Map<String, Object> navigate(
            @ToolParam(description = "The URL to navigate to") String url,
            @ToolParam(description = "Wait condition: 'load', 'networkidle0', or 'networkidle2'", required = false) String waitUntil) {
        
        log.info("Navigating to URL: {} (waitUntil: {})", url, waitUntil);
        
        return browserManager.navigate(url, waitUntil != null ? waitUntil : "load");
    }
}