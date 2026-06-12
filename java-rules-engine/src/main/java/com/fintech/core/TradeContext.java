// File: src/main/java/com/fintech/core/TradeContext.java
package com.fintech.core;

public class TradeContext {
    private Trade trade;
    
    public TradeContext(Trade trade) { this.trade = trade; }
    public Trade getTrade() { return trade; }
    public void invokeMcpTool(String service, String tool, String param) {
        // Mock MCP Integration
        System.out.println("[MCP CALL] Instantiating connection to '" + service + 
                           "' and invoking tool '" + tool + "' with parameter: " + param);
    }
}