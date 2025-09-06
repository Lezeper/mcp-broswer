package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserWaitForTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserWaitForTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserWaitForTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_wait_for", description = "Wait for a selector or condition")
    public Map<String, Object> waitFor(
            @ToolParam(description = "CSS selector to wait for", required = false) String selector,
            @ToolParam(description = "Wait condition: 'visible', 'clickable', or JavaScript expression", required = false) String condition,
            @ToolParam(description = "Timeout in milliseconds", required = false) Integer timeout) {
        
        log.info("Waiting for - selector: {}, condition: {}, timeout: {}", selector, condition, timeout);
        
        return browserManager.waitFor(
            selector,
            condition,
            timeout != null ? timeout : 30000
        );
    }
}