# Aufgabe 1:
Die Grammatik erstellt eine Sprache die sehr ähnlich zu C ist. Es gibt 3 primitive Datentypen ("int", "String", "Boolean"), es können Funktionen deklariert werden und es gibt if-Statements und while-Schleifen.
Kommentare werden mit "#" eingeleitet und "True" und "False" werden mit "T" und "F" abgekürzt.

Die erstellten Beispielprogramme befinden sich in res/minic/


# Aufgabe 2/3:
Der AST und die Symboltabelle konnten durch Main.java getestet werden.


# Aufgabe 4:
Ich habe die Verbindung zwischen AST und Symboltabelle nur begrenzt hinbekommen, das Matchen der Funktion zum Ast funktioniert so halb zuverlässig, aber das spätere Auflösen im zweiten Durchlauf funktioniert nicht.
Ich verstehe, dass durch den zweiten Durchlauf sichergestellt werden soll, dass Funktionen, die vor der Definition aufgerufen werden, normal akzeptiert werden.
Außerdem habe ich verstanden, dass eine verknüpfung notwendig ist, damit beim zweiten durchlauf nachvollziehbar ist, aus welchem Scope die Funktion aufgerufen werden soll, da dies im "umgekehrten" Baum nicht eindeutig nachweisbar wäre.
