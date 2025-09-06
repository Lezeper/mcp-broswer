package com.mycli.mcp.browser.tools;

import com.mycli.mcp.browser.service.BrowserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BrowserExtractTextTool {
    
    private static final Logger log = LoggerFactory.getLogger(BrowserExtractTextTool.class);
    
    private final BrowserManager browserManager;
    
    public BrowserExtractTextTool(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }
    
    @Tool(name = "browser_extract_text", description = "Extract text content from the page")
    public Map<String, Object> extractText(
            @ToolParam(description = "CSS selector of element to extract from", required = false) String selector,
            @ToolParam(description = "Output format: 'text', 'markdown', or 'html'", required = false) String format) {
        
        log.info("Extracting text - selector: {}, format: {}", selector, format);
        
        return browserManager.extractText(
            selector,
            format != null ? format : "text"
        );
    }
}