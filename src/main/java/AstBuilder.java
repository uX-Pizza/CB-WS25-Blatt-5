import java.util.*;

public class AstBuilder extends MiniCBaseVisitor<Object> {

  private PrimType mapType(MiniCParser.TypeContext ctx) {
    String t = ctx.getText();
    switch (t) {
      case "int":
        return PrimType.INT;
      case "string":
        return PrimType.STRING;
      case "bool":
        return PrimType.BOOL;
      default:
        throw new RuntimeException("unknown type: " + t);
    }
  }

  private Ast.Operator mapOperator(String op) {
    switch (op) {
      case "*":
        return Ast.Operator.MUL;
      case "/":
        return Ast.Operator.DIV;
      case "+":
        return Ast.Operator.PLUS;
      case "-":
        return Ast.Operator.MINUS;
      case ">":
        return Ast.Operator.GT;
      case "<":
        return Ast.Operator.LT;
      case "==":
        return Ast.Operator.EQ;
      case "!=":
        return Ast.Operator.NEQ;
      default:
        throw new RuntimeException("unknown operator: " + op);
    }
  }

  private String unquote(String s) {
    if (s == null) return null;
    if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
      String inner = s.substring(1, s.length() - 1);
      inner = inner.replace("\\\"", "\"").replace("\\\\", "\\");
      return inner;
    }
    return s;
  }

  @Override
  public List<Ast.Stmt> visitProgram(MiniCParser.ProgramContext ctx) {
    List<Ast.Stmt> stmts = new ArrayList<>();
    for (MiniCParser.StmtContext sctx : ctx.stmt()) {
      Object o = visit(sctx);
      if (o instanceof Ast.Stmt) stmts.add((Ast.Stmt) o);
      else throw new RuntimeException("expected Stmt but got " + o);
    }
    return stmts;
  }

  @Override
  public Object visitStmt(MiniCParser.StmtContext ctx) {
    if (ctx.vardecl() != null) return visit(ctx.vardecl());
    if (ctx.assign() != null) return visit(ctx.assign());
    if (ctx.fndecl() != null) return visit(ctx.fndecl());
    if (ctx.block() != null) return visit(ctx.block());
    if (ctx.while_() != null) return visit(ctx.while_());
    if (ctx.cond() != null) return visit(ctx.cond());
    if (ctx.return_() != null) return visit(ctx.return_());
    if (ctx.expr() != null && ctx.getText().endsWith(";")) {
      Ast.Expr e = (Ast.Expr) visit(ctx.expr());
      return new Ast.ExprStmt(e);
    }

    throw new RuntimeException("Unknown statement: " + ctx.getText());
  }

  @Override
  public Ast.Stmt visitVardecl(MiniCParser.VardeclContext ctx) {
    PrimType t = mapType(ctx.type());
    String name = ctx.ID().getText();
    Ast.Expr init = null;
    if (ctx.expr() != null) init = (Ast.Expr) visit(ctx.expr());
    return new Ast.VarDecl(t, name, init);
  }

  @Override
  public Ast.Stmt visitAssign(MiniCParser.AssignContext ctx) {
    String name = ctx.ID().getText();
    Ast.Expr val = (Ast.Expr) visit(ctx.expr());
    return new Ast.Assign(name, val);
  }

  @Override
  public Ast.Stmt visitFndecl(MiniCParser.FndeclContext ctx) {
    PrimType ret = mapType(ctx.type());
    String name = ctx.ID().getText();
    List<Ast.Param> params = new ArrayList<>();
    if (ctx.params() != null) {
      params = visitParams(ctx.params());
    }
    Ast.Block body = (Ast.Block) visit(ctx.block());
    return new Ast.FnDecl(ret, name, params, body);
  }

  public List<Ast.Param> visitParams(MiniCParser.ParamsContext ctx) {
    List<Ast.Param> params = new ArrayList<>();
    params.add(new Ast.Param(mapType(ctx.type(0)), ctx.ID(0).getText()));
    int count = ctx.type().size();
    for (int i = 1; i < count; ++i) {
      params.add(new Ast.Param(mapType(ctx.type(i)), ctx.ID(i).getText()));
    }
    return params;
  }

  @Override
  public Ast.Stmt visitReturn(MiniCParser.ReturnContext ctx) {
    Ast.Expr e = (Ast.Expr) visit(ctx.expr());
    return new Ast.ReturnStmt(e);
  }

  @Override
  public Object visitFncall(MiniCParser.FncallContext ctx) {
    String name = ctx.ID().getText();
    List<Ast.Expr> args = new ArrayList<>();
    if (ctx.args() != null) {
      args = visitArgs(ctx.args());
    }
    return new Ast.Call(name, args);
  }

  public List<Ast.Expr> visitArgs(MiniCParser.ArgsContext ctx) {
    List<Ast.Expr> result = new ArrayList<>();
    result.add((Ast.Expr) visit(ctx.expr(0)));
    for (int i = 1; i < ctx.expr().size(); ++i) result.add((Ast.Expr) visit(ctx.expr(i)));
    return result;
  }

  @Override
  public Ast.Block visitBlock(MiniCParser.BlockContext ctx) {
    List<Ast.Stmt> stmts = new ArrayList<>();
    for (MiniCParser.StmtContext s : ctx.stmt()) {
      stmts.add((Ast.Stmt) visit(s));
    }
    return new Ast.Block(stmts);
  }

  @Override
  public Ast.Stmt visitWhile(MiniCParser.WhileContext ctx) {
    Ast.Expr cond = (Ast.Expr) visit(ctx.expr());
    Ast.Block body = (Ast.Block) visit(ctx.block());
    return new Ast.WhileStmt(cond, body);
  }

  @Override
  public Ast.Stmt visitCond(MiniCParser.CondContext ctx) {
    Ast.Expr cond = (Ast.Expr) visit(ctx.expr());
    Ast.Block thenB = (Ast.Block) visit(ctx.block(0));
    Ast.Block elseB =
        ctx.block().size() > 1
            ? (Ast.Block) visit(ctx.block(1))
            : new Ast.Block(Collections.emptyList());
    return new Ast.IfStmt(cond, thenB, elseB);
  }

  @Override
  public Object visitExpr(MiniCParser.ExprContext ctx) {
    if (ctx.fncall() != null) {
      return visitFncall(ctx.fncall());
    }
    if (ctx.ID() != null && ctx.getChildCount() == 1) {
      return new Ast.Variable(ctx.ID().getText());
    }
    if (ctx.NUMBER() != null) {
      int val = Integer.parseInt(ctx.NUMBER().getText());
      return new Ast.IntLiteral(val);
    }
    if (ctx.STRING() != null) {
      String raw = ctx.STRING().getText();
      String unq = unquote(raw);
      return new Ast.StringLiteral(unq);
    }
    if (ctx.getText().equals("T")) return new Ast.BoolLiteral(true);
    if (ctx.getText().equals("F")) return new Ast.BoolLiteral(false);

    if (ctx.getChildCount() == 3 && "(".equals(ctx.getChild(0).getText()) && ctx.expr(0) != null) {
      return visit(ctx.expr(0));
    }

    if (ctx.getChildCount() == 3 && ctx.expr().size() == 2) {
      Ast.Expr left = (Ast.Expr) visit(ctx.expr(0));
      String opText = ctx.getChild(1).getText();
      Ast.Expr right = (Ast.Expr) visit(ctx.expr(1));
      Ast.Operator op = mapOperator(opText);
      return new Ast.Binary(left, op, right);
    }
    if (ctx.expr().size() == 1 && ctx.getChildCount() == 1) {
      return visit(ctx.expr(0));
    }

    throw new RuntimeException(
        "Unhandled expr: " + ctx.getText() + " children=" + ctx.getChildCount());
  }
}
