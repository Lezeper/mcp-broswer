package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserGetCookiesTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserGetCookiesTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserGetCookiesTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_get_cookies", description = "Get cookies from the current page")
    public Map<String, Object> getCookies(
            @ToolParam(description = "URL to get cookies from", required = false) String url) {
        
        log.info("Getting cookies - url: {}", url);
        
        return browserManager.getCookies(url);
    }
}