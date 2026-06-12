// File: Program.cs
using System;
using System.Collections.Generic;
using Fintech.Core;
using Fintech.Engine;

namespace Fintech
{
    class Program
    {
        static void Main(string[] args)
        {
            Console.WriteLine("--- Bootstrapping Fintech C# (.NET Core) Dynamic Rules Pod ---");

            // 1. Define raw C# text code mimicking dynamic rule loading from a cloud UI context
            string rawCSharpSource = @"
                using System;
                using System.Collections.Generic;
                using Fintech.Core;

                namespace Fintech.Rules
                {
                    public class CSharpExposureLimitRule : IRuleFunctor
                    {
                        public List<string> RequiresFields() => new List<string> { ""Trade.AssetClass"", ""Trade.NotionalUSD"" };
                        public List<string> ProvidesFields() => new List<string> { ""Risk.AlertRaised"" };

                        public bool Evaluate(TradeContext ctx)
                        {
                            return ctx.Trade.AssetClass == ""EQUITIES"" && ctx.Trade.NotionalUSD > 10000000;
                        }

                        public void ExecuteAction(TradeContext ctx)
                        {
                            ctx.InvokeMcpTool(""RiskCsharpMesh"", ""raiseHighExposureAlert"", ctx.Trade.Id);
                        }
                    }
                }";

            try
            {
                // 2. Perform real-time Roslyn compilation completely in memory
                Console.WriteLine("[ENGINE] Initializing C# Roslyn in-memory compilation pipeline...");
                IRuleFunctor compiledRule = RuntimeEngine.CompileAndLoad("DynamicRulesAssembly", rawCSharpSource);
                Console.WriteLine("[ENGINE] C# Rule runtime generation successful.");

                // 3. Process mock streams
                Trade standardTrade = new Trade("T-C1", "EQUITIES", 400000);
                Trade dynamicTrade = new Trade("T-C2", "EQUITIES", 18000000);

                Console.WriteLine("\n[STREAM] Evaluating standard trade T-C1...");
                TradeContext ctx1 = new TradeContext(standardTrade);
                if (compiledRule.Evaluate(ctx1)) { compiledRule.ExecuteAction(ctx1); }
                else { Console.WriteLine("[STREAM] Trade T-C1 executed within normal risk limits."); }

                Console.WriteLine("\n[STREAM] Evaluating high-risk trade T-C2...");
                TradeContext ctx2 = new TradeContext(dynamicTrade);
                if (compiledRule.Evaluate(ctx2)) { compiledRule.ExecuteAction(ctx2); }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Critical Execution Failure: {ex.Message}");
            }
        }
    }
}