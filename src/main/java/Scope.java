import java.util.HashMap;

public class Scope {
  public Scope enclosingScope;
  private HashMap<String, Symbol> symbols;

  public Scope(Scope enclosingScope) {
    this.enclosingScope = enclosingScope;
    this.symbols = new HashMap<>();
  }

  public Symbol resolve(String name) {
    if (symbols.containsKey(name)) {
      return symbols.get(name);
    } else if (enclosingScope != null) {
      return enclosingScope.resolve(name);
    } else {
      return null;
    }
  }

  public void bind(Symbol symbol) {
    symbols.put(symbol.name, symbol);
  }
}
