package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserCloseTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserCloseTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserCloseTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_close", description = "Close the browser instance")
    public Map<String, Object> closeBrowser() {
        log.info("Closing browser");
        return browserManager.closeBrowser();
    }
}