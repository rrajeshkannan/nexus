// File: src/main/java/com/fintech/Main.java
package com.fintech;

import com.fintech.core.*;
import com.fintech.engine.RuntimeEngine;

public class Main {
    public static void main(String[] args) {
        System.out.println("--- Bootstrapping Fintech Java Dynamic Rules Pod ---");

        // 1. Define the raw Java code string representing the dynamic business rule uploaded via UI
        String rawJavaSource = 
            "package com.fintech.rules;\n" +
            "import com.fintech.core.*;\n" +
            "import java.util.*;\n" +
            "public class EquitiesExposureLimitRule implements RuleFunctor {\n" +
            "    public List<String> requiresFields() { return Arrays.asList(\"trade.assetClass\", \"trade.notionalUSD\"); }\n" +
            "    public List<String> providesFields() { return Arrays.asList(\"risk.alertRaised\"); }\n" +
            "    public boolean evaluate(TradeContext ctx) {\n" +
            "        return \"EQUITIES\".equals(ctx.getTrade().getAssetClass()) && ctx.getTrade().getNotionalUSD() > 10000000;\n" +
            "    }\n" +
            "    public void executeAction(TradeContext ctx) {\n" +
            "        ctx.invokeMcpTool(\"RiskServiceMesh\", \"raiseHighExposureAlert\", ctx.getTrade().getId());\n" +
            "    }\n" +
            "}";

        try {
            // 2. Compile and dynamically load the rule in memory
            System.out.println("[ENGINE] Executing in-memory compilation...");
            RuleFunctor compiledRule = RuntimeEngine.compileAndLoad("com.fintech.rules.EquitiesExposureLimitRule", rawJavaSource);
            System.out.println("[ENGINE] Rule compiled and hot-swapped into memory map successfully.");

            // 3. Simulate incoming trades
            Trade standardTrade = new Trade("T-101", "EQUITIES", 250000);
            Trade criticalTrade = new Trade("T-999", "EQUITIES", 15000000);

            System.out.println("\n[STREAM] Processing Trade T-101...");
            TradeContext ctx1 = new TradeContext(standardTrade);
            if (compiledRule.evaluate(ctx1)) { compiledRule.executeAction(ctx1); } 
            else { System.out.println("[STREAM] Trade T-101 passed risk parameters safely."); }

            System.out.println("\n[STREAM] Processing High-Value Trade T-999...");
            TradeContext ctx2 = new TradeContext(criticalTrade);
            if (compiledRule.evaluate(ctx2)) { compiledRule.executeAction(ctx2); }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}