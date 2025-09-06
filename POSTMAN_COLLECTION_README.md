# MCP Browser Server Postman Collection

This Postman collection provides comprehensive testing for the MCP Browser Server REST API endpoints.

## 📁 Collection Structure

### 1. **Server Info**
- `GET /api/browser/status` - Server status and available endpoints

### 2. **Browser Lifecycle** 
- Launch browser (headless/non-headless)
- Close browser

### 3. **Navigation**
- Navigate to various test URLs (HTTPBin, Example.com, Google)
- Different wait conditions

### 4. **Content Extraction**
- Extract text from specific elements (H1, etc.)
- Extract all page text
- Extract HTML content

### 5. **Screenshots**
- Full page screenshots
- Viewport screenshots  
- Element-specific screenshots

### 6. **Page Interactions**
- Click elements (single/double click)
- Type text (with/without delays)

### 7. **Wait Conditions**
- Wait for elements to be visible/clickable
- Custom JavaScript conditions

### 8. **JavaScript Execution**
- Get page title/URL
- Count elements
- Scroll operations
- Custom JavaScript execution

### 9. **Cookie Management**
- Get all cookies
- Get cookies for specific URLs

### 10. **Complete Workflows**
- **Google Search Workflow**: Complete automation sequence
- **Web Scraping Workflow**: Headless scraping example

## 🚀 Quick Start

1. **Import Collection**: Import `MCP_Browser_Server.postman_collection.json` into Postman

2. **Set Base URL**: Collection uses variable `{{baseUrl}}` = `http://localhost:8082`

3. **Start Server**: Ensure MCP Browser Server is running:
   ```bash
   cd /path/to/mcp-browser
   java -jar target/mcp-browser-1.0.0.jar
   ```

4. **Run Tests**: Execute individual requests or complete workflows

## 📋 Testing Workflow

### Basic Testing Sequence:
1. **Server Status** → Check if server is running
2. **Launch Browser** → Start browser instance  
3. **Navigate** → Go to test URL
4. **Extract/Screenshot** → Get content/capture page
5. **Close Browser** → Clean shutdown

### Advanced Testing:
- Use **Complete Workflows** folder for end-to-end testing
- Run **Google Search Workflow** for interactive testing
- Run **Web Scraping Workflow** for headless automation

## 🔧 Configuration

### Environment Variables:
- `baseUrl`: Server base URL (default: `http://localhost:8082`)

### Common Test URLs:
- `https://httpbin.org/html` - Simple HTML test page
- `https://example.com` - Basic webpage
- `https://www.google.com` - Interactive testing

## 📝 Response Examples

### Successful Launch:
```json
{
  "sessionId": "4F1B27F0859A7E23718A174ACB061CE8",
  "status": "success", 
  "browserType": "chrome"
}
```

### Navigation Response:
```json
{
  "title": "Example Domain",
  "url": "https://example.com",
  "status": "success"
}
```

### Text Extraction:
```json
{
  "format": "text",
  "content": "Herman Melville - Moby-Dick", 
  "status": "success"
}
```

## 🧪 Testing Tips

1. **Always start with Server Status** to ensure connectivity
2. **Launch browser before** navigation/interaction requests
3. **Close browser** after testing to free resources
4. **Use headless mode** for faster automated testing
5. **Non-headless mode** for visual debugging
6. **Check server logs** for detailed error information

## 🔍 Debugging

- **Server not responding**: Check if MCP server is running on port 8082
- **Browser launch fails**: Ensure Chrome/ChromeDriver is available
- **Element not found**: Use browser dev tools to verify selectors
- **Timeout errors**: Increase wait timeout or check page loading

## 📊 Collection Features

- ✅ **50+ pre-configured requests**
- ✅ **Complete workflow examples** 
- ✅ **Realistic test scenarios**
- ✅ **Comprehensive coverage** of all endpoints
- ✅ **Ready-to-use examples** with sample data
- ✅ **Organized by functionality**

Import and start testing your MCP Browser Server immediately! 🚀