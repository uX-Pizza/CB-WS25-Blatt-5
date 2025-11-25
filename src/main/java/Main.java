import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

public class Main {
  public static void main(String[] args) throws Exception {
    try (InputStream in = Main.class.getResourceAsStream("/minic/call_before_declaration.txt")) {
      String program = new String(in.readAllBytes(), StandardCharsets.UTF_8);

      CharStream input = CharStreams.fromString(program);
      MiniCLexer lexer = new MiniCLexer(input);
      CommonTokenStream tokens = new CommonTokenStream(lexer);
      MiniCParser parser = new MiniCParser(tokens);
      parser.removeErrorListeners();
      parser.addErrorListener(new DiagnosticErrorListener());
      MiniCParser.ProgramContext tree = parser.program();

      AstBuilder builder = new AstBuilder();
      List<Ast.Stmt> ast = builder.visitProgram(tree);

      System.out.println("AST:");
      for (Ast.Stmt s : ast) {
        System.out.println("  " + s);
      }

      System.out.println("\nSymbol Table:");
      SymbolTableBuilder symbolTableBuilder = new SymbolTableBuilder(ast);
      ParseTreeWalker.DEFAULT.walk(symbolTableBuilder, tree);

      symbolTableBuilder.setSecondRun();
      ParseTreeWalker.DEFAULT.walk(symbolTableBuilder, tree);
    }
  }
}
