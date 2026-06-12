// File: src/main/java/com/fintech/core/RuleFunctor.java
package com.fintech.core;

import java.util.List;

public interface RuleFunctor {
    List<String> requiresFields();
    List<String> providesFields();
    boolean evaluate(TradeContext context);
    void executeAction(TradeContext context);
}