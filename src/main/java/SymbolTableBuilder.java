import java.util.List;
import org.antlr.v4.runtime.tree.ParseTreeListener;

public class SymbolTableBuilder extends MiniCBaseListener implements ParseTreeListener {
  public Scope currentScope;
  private int scopeLevel = 0;
  private boolean inhibitBlockScope = false;
  private int runNum = 1;
  private List<Ast.Stmt> ast;
  private int astPosition = 0;

  public SymbolTableBuilder(List<Ast.Stmt> ast) {
    this.ast = ast;
  }

  public void setSecondRun() {
      runNum = 2;
      astPosition = 0;
  }

  private PrimType mapType(MiniCParser.TypeContext ctx) {
    String t = ctx.getText();
    return switch (t) {
      case "int" -> PrimType.INT;
      case "string" -> PrimType.STRING;
      case "bool" -> PrimType.BOOL;
      default -> null;
    };
  }

  @Override
  public void enterProgram(MiniCParser.ProgramContext ctx) {
      if (runNum == 1) {
          currentScope = new Scope(null);
      }
  }

  @Override
  public void enterFndecl(MiniCParser.FndeclContext ctx) {
      if (runNum == 1) {
          currentScope.bind(new Symbol(ctx.ID().getText(), PrimType.FUNC, currentScope));

          int counter = 0;
          for (Ast.Stmt s : ast) {
              if (s instanceof Ast.FnDecl) {
                  if (astPosition == counter) {
                      Ast.FnDecl f = (Ast.FnDecl) s;
                      f.setScope(currentScope);
                      astPosition++;
                  } else {
                      counter++;
                  }
              }
          }

          System.out.println("Bound " + ctx.ID().getText() + " at level " + scopeLevel);
          currentScope = new Scope(currentScope);
          scopeLevel++;
      }
  }

  @Override
  public void enterParams(MiniCParser.ParamsContext ctx) {
      if (runNum == 1) {
          for (int i = 0; i < ctx.type().size(); i++) { // Vielleicht noch Schleife anpassen
              currentScope.bind(new Symbol(ctx.ID(i).getText(), mapType(ctx.type(i)), currentScope));
              System.out.println("Bound " + ctx.ID(i).getText() + " at level " + scopeLevel);
          }
      }
  }

  @Override
  public void enterVardecl(MiniCParser.VardeclContext ctx) {
      if (runNum == 1) {
          currentScope.bind(new Symbol(ctx.ID().getText(), mapType(ctx.type()), currentScope));
          System.out.println("Bound " + ctx.ID().getText() + " at level " + scopeLevel);
      }
  }

  @Override
  public void enterBlock(MiniCParser.BlockContext ctx) {
      if (runNum == 1) {
          if (!inhibitBlockScope) {
              currentScope = new Scope(currentScope);
              scopeLevel++;
          }
          inhibitBlockScope = false;
      }
  }

  @Override
  public void exitBlock(MiniCParser.BlockContext ctx) {
      if (runNum == 1) {
          currentScope = currentScope.enclosingScope;
          scopeLevel--;
      }
  }

  @Override
  public void enterAssign(MiniCParser.AssignContext ctx) {
      if (runNum == 1) {
          Symbol s = currentScope.resolve(ctx.ID().getText());
          if (s == null) {
              System.out.println("Unable to find Symbol " + ctx.ID().getText());
              throw new RuntimeException("Unable to find Symbol: " + ctx.getText());
          } else if (s.type == PrimType.FUNC) {
              throw new RuntimeException("Symbol " + ctx.ID().getText() + " is a Function");
          }
      }
  }

  @Override
  public void enterFncall(MiniCParser.FncallContext ctx) {
      if (runNum == 2) {
          int counter = 0;
          for (Ast.Stmt s : ast) {
              if (s instanceof Ast.FnDecl) {
                  if (astPosition == counter) {
                      Ast.FnDecl f = (Ast.FnDecl) s;
                      currentScope = f.getScope();
                      astPosition++;
                  } else {
                      counter++;
                  }
              }
          }

          Symbol s = currentScope.resolve(ctx.ID().getText());
          if (s == null) {
              throw new RuntimeException("Unable to find Symbol: " + ctx.getText());
          } else if (s.type != PrimType.FUNC) {
              throw new RuntimeException("Symbol " + ctx.ID().getText() + " is a Function");
          }
      }
  }

  @Override
  public void enterExpr(MiniCParser.ExprContext ctx) {
      if (runNum == 1) {
          Symbol s;
          if (ctx.ID() != null) {
              s = currentScope.resolve(ctx.ID().getText());

              if (s == null) {
                  throw new RuntimeException("Unable to find Symbol: " + ctx.getText());
              } else if (s.type == PrimType.FUNC) {
                  throw new RuntimeException("Symbol " + ctx.ID().getText() + " is a Function");
              }
          }
      }
  }
}
