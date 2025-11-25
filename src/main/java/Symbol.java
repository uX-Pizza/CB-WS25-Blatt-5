public class Symbol {
  public String name;
  public PrimType type;
  public Scope scope;

  public Symbol(String name, PrimType type, Scope scope) {
    this.name = name;
    this.type = type;
    this.scope = scope;
  }
}
