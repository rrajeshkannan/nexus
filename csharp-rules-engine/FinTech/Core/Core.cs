// File: Core.cs
using System;
using System.Collections.Generic;

namespace Fintech.Core
{
    public class Trade
    {
        public string Id { get; set; }
        public string AssetClass { get; set; }
        public double NotionalUSD { get; set; }

        public Trade(string id, string assetClass, double notionalUSD)
        {
            Id = id;
            AssetClass = assetClass;
            NotionalUSD = notionalUSD;
        }
    }

    public class TradeContext
    {
        public Trade Trade { get; private set; }
        public TradeContext(Trade trade) { Trade = trade; }

        public void InvokeMcpTool(string service, string tool, string parameter)
        {
            Console.WriteLine($"[MCP CALL] Dispatching command to C# Subsystem '{service}' -> Tool '{tool}' with arg: {parameter}");
        }
    }

    public interface IRuleFunctor
    {
        List<string> RequiresFields();
        List<string> ProvidesFields();
        bool Evaluate(TradeContext context);
        void ExecuteAction(TradeContext context);
    }
}