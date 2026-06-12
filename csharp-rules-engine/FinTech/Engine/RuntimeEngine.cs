// File: RuntimeEngine.cs
using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Reflection;
using Microsoft.CodeAnalysis;
using Microsoft.CodeAnalysis.CSharp;
using Fintech.Core;

namespace Fintech.Engine
{
    public static class RuntimeEngine
    {
        public static IRuleFunctor CompileAndLoad(string assemblyName, string sourceCode)
        {
            SyntaxTree syntaxTree = CSharpSyntaxTree.ParseText(sourceCode);

            // Dynamically inherit references from the executing domain context
            var references = AppDomain.CurrentDomain.GetAssemblies()
                .Where(a => !a.IsDynamic && !string.IsNullOrEmpty(a.Location))
                .Select(a => MetadataReference.CreateFromFile(a.Location))
                .Cast<MetadataReference>()
                .ToList();

            // Explicitly force reference to core object model library
            references.Add(MetadataReference.CreateFromFile(typeof(IRuleFunctor).Assembly.Location));

            CSharpCompilation compilation = CSharpCompilation.Create(
                assemblyName,
                new[] { syntaxTree },
                references,
                new CSharpCompilationOptions(OutputKind.DynamicallyLinkedLibrary));

            using (var ms = new MemoryStream())
            {
                EmitResult result = compilation.Emit(ms);

                if (!result.Success)
                {
                    var failures = result.Diagnostics.Where(d => d.IsWarningAsError || d.Severity == DiagnosticSeverity.Error);
                    string errors = string.Join("\n", failures.Select(f => $"{f.Id}: {f.GetMessage()}"));
                    throw new InvalidOperationException($"Roslyn Compilation Failed:\n{errors}");
                }

                ms.Seek(0, SeekOrigin.Begin);
                Assembly assembly = Assembly.Load(ms.ToArray());
                
                Type type = assembly.GetTypes().First(t => typeof(IRuleFunctor).IsAssignableFrom(t));
                return (IRuleFunctor)Activator.CreateInstance(type);
            }
        }
    }
}