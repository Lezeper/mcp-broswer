package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserTypeTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserTypeTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserTypeTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_type", description = "Type text into an input field")
    public Map<String, Object> type(
            @ToolParam(description = "CSS selector of input field") String selector,
            @ToolParam(description = "Text to type") String text,
            @ToolParam(description = "Delay between keystrokes in milliseconds", required = false) Integer delay) {
        
        log.info("Typing text - selector: {}, text length: {}, delay: {}", selector, text.length(), delay);
        
        return browserManager.type(
            selector,
            text,
            delay != null ? delay : 0
        );
    }
}