package com.mycli.mcp.browser;

import com.mycli.mcp.browser.service.BrowserManager;
import com.mycli.mcp.browser.tools.*;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpBrowserApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpBrowserApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider browserTools(
            BrowserLaunchTool launchTool,
            BrowserNavigateTool navigateTool,
            BrowserScreenshotTool screenshotTool,
            BrowserExtractTextTool extractTextTool,
            BrowserClickTool clickTool,
            BrowserTypeTool typeTool,
            BrowserEvaluateTool evaluateTool,
            BrowserWaitForTool waitForTool,
            BrowserGetCookiesTool getCookiesTool,
            BrowserCloseTool closeTool) {
        
        return MethodToolCallbackProvider.builder()
                .toolObjects(
                    launchTool,
                    navigateTool,
                    screenshotTool,
                    extractTextTool,
                    clickTool,
                    typeTool,
                    evaluateTool,
                    waitForTool,
                    getCookiesTool,
                    closeTool
                )
                .build();
    }
}