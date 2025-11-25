import java.util.*;

public class Ast {
  public enum Operator {
    EQ,
    NEQ,
    PLUS,
    MINUS,
    MUL,
    DIV,
    LT,
    GT
  }

  public interface Stmt {}

  public interface Expr {}

  public static final class VarDecl implements Stmt {
    public final PrimType type;
    public final String name;
    public final Expr initializer;

    public VarDecl(PrimType type, String name, Expr initializer) {
      this.type = type;
      this.name = name;
      this.initializer = initializer;
    }

    public String toString() {
      return "VarDecl("
          + type
          + " "
          + name
          + (initializer != null ? (" = " + initializer) : "")
          + ")";
    }
  }

  public static final class Assign implements Stmt {
    public final String name;
    public final Expr value;

    public Assign(String name, Expr value) {
      this.name = name;
      this.value = value;
    }

    public String toString() {
      return "Assign(" + name + " = " + value + ")";
    }
  }

  public static final class FnDecl implements Stmt {
    public final PrimType returnType;
    public final String name;
    public final List<Param> params;
    public final Block body;

    private Scope scope;

    public void setScope(Scope scope) {
      this.scope = scope;
    }

    public Scope getScope() {
      return scope;
    }

    public FnDecl(PrimType returnType, String name, List<Param> params, Block body) {
      this.returnType = returnType;
      this.name = name;
      this.params = params;
      this.body = body;
    }

    public String toString() {
      return "FnDecl(" + returnType + " " + name + params + " " + body + ")";
    }
  }

  public static final class ReturnStmt implements Stmt {
    public final Expr value;

    public ReturnStmt(Expr value) {
      this.value = value;
    }

    public String toString() {
      return "Return(" + value + ")";
    }
  }

  public static final class ExprStmt implements Stmt {
    public final Expr expr;

    public ExprStmt(Expr expr) {
      this.expr = expr;
    }

    public String toString() {
      return "ExprStmt(" + expr + ")";
    }
  }

  public static final class Block implements Stmt {
    public final List<Stmt> statements;

    public Block(List<Stmt> statements) {
      this.statements = List.copyOf(statements);
    }

    public String toString() {
      return "Block" + statements;
    }
  }

  public static final class WhileStmt implements Stmt {
    public final Expr condition;
    public final Block body;

    public WhileStmt(Expr condition, Block body) {
      this.condition = condition;
      this.body = body;
    }

    public String toString() {
      return "While(" + condition + ", " + body + ")";
    }
  }

  public static final class IfStmt implements Stmt {
    public final Expr condition;
    public final Block thenBranch;
    public final Block elseBranch;

    public IfStmt(Expr condition, Block thenBranch, Block elseBranch) {
      this.condition = condition;
      this.thenBranch = thenBranch;
      this.elseBranch = elseBranch;
    }

    public String toString() {
      return "If(" + condition + ", " + thenBranch + ", " + elseBranch + ")";
    }
  }

  public static final class Param {
    public final PrimType type;
    public final String name;

    public Param(PrimType type, String name) {
      this.type = type;
      this.name = name;
    }

    public String toString() {
      return "Param(" + type + " " + name + ")";
    }
  }

  public static final class IntLiteral implements Expr {
    public final int value;

    public IntLiteral(int value) {
      this.value = value;
    }

    public String toString() {
      return Integer.toString(value);
    }
  }

  public static final class StringLiteral implements Expr {
    public final String value;

    public StringLiteral(String value) {
      this.value = value;
    }

    public String toString() {
      return "\"" + value + "\"";
    }
  }

  public static final class BoolLiteral implements Expr {
    public final boolean value;

    public BoolLiteral(boolean value) {
      this.value = value;
    }

    public String toString() {
      return Boolean.toString(value);
    }
  }

  public static final class Variable implements Expr {
    public final String name;

    public Variable(String name) {
      this.name = name;
    }

    public String toString() {
      return name;
    }
  }

  public static final class Binary implements Expr {
    public final Expr left;
    public final Operator op;
    public final Expr right;

    public Binary(Expr left, Operator op, Expr right) {
      this.left = left;
      this.op = op;
      this.right = right;
    }

    public String toString() {
      return "(" + left + " " + op + " " + right + ")";
    }
  }

  public static final class Call implements Expr {
    public final String name;
    public final List<Expr> args;

    public Call(String name, List<Expr> args) {
      this.name = name;
      this.args = List.copyOf(args);
    }

    public String toString() {
      return "Call(" + name + args + ")";
    }
  }
}
