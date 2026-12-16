# Common

Wiederverwendbare Hilfsklassen und Erweiterungsfunktionen fuer Advent-of-Code-Loesungen.

Die meisten Dateien deklarieren `package de.werner.adventofcode.common`. Einige Erweiterungsdateien haben keine explizite Package-Deklaration und befinden sich daher im Kotlin-Default-Package.

## Datenklassen

### `Point2D`

Repraesentiert einen zweidimensionalen Ganzzahlpunkt mit den Koordinaten `x` und `y`.

| Element | Beschreibung |
|---|---|
| `Point2D(x: Int, y: Int)` | Erstellt einen Punkt aus zwei Koordinaten. |
| `Point2D(pair: Pair<Int, Int>)` | Erstellt einen Punkt aus einem Zahlenpaar. |
| `plus(inc: Point2D)` | Addiert die Koordinaten zweier Punkte. |
| `minus(inc: Point2D)` | Subtrahiert die Koordinaten eines anderen Punkts. |
| `neighbors4()` | Gibt die vier Nord/Sued/Ost/West-Nachbarn sortiert zurueck. |
| `twoStepNeighbors()` | Gibt Nachbarn im Abstand 2 auf den vier Achsen zurueck. |
| `neighbors8()` | Gibt alle acht Nachbarn einschließlich der Diagonalen sortiert zurueck. |
| `neighbors4AndSelf()` | Gibt die vier Nachbarn und den eigenen Punkt sortiert zurueck. |
| `neighbors8AndSelf()` | Gibt die acht Nachbarn und den eigenen Punkt sortiert zurueck. |
| `distanceTo(other: Point2D)` | Berechnet den Manhattan-Abstand. |
| `slopeTo(other: Point2D)` | Gibt die Differenz `other - this` als `Point2D` zurueck. |

Die verschachtelte Klasse `Point2DComparator` sortiert Punkte zuerst nach `y` und danach nach `x`.

### `Point3D`

Repraesentiert einen dreidimensionalen Ganzzahlpunkt.

| Element | Beschreibung |
|---|---|
| `Point3D(x: Int, y: Int, z: Int)` | Erstellt einen Punkt aus drei Koordinaten. |
| `plus(inc: Point3D)` | Addiert die Koordinaten zweier Punkte. |
| `minus(inc: Point3D)` | Subtrahiert die Koordinaten eines anderen Punkts. |
| `distanceTo(other: Point3D)` | Berechnet den euklidischen Abstand als `Double`. |

### `Interval<T>`

Repraesentiert ein geschlossenes Intervall, dessen untere Grenze `start` nicht groesser als seine obere Grenze `end` sein darf.

| Element | Beschreibung |
|---|---|
| `contains(value: T)` | Prueft mit `value in interval`, ob ein Wert innerhalb der Grenzen liegt. |
| `overlaps(other: Interval<T>)` | Prueft, ob sich zwei Intervalle ueberlappen. |

### `Area<T>`

Wendet eine zweidimensionale Liste aus Mutables (`points`) an. Die erste Dimension ist die Zeile und die zweite die Spalte.

| Element | Beschreibung |
|---|---|
| `at(p: Point2D)` | Liefert den Wert an `p` oder `null`, wenn die Position ausserhalb liegt. |
| `setValue(p: Point2D, v: T)` | Setzt einen Wert innerhalb des Bereichs; ausserhalb wird nichts geaendert. |
| `Area.Factory.toIntArea(input: List<String>)` | Wandelt Ziffern pro Zeichen in eine `Area<Int>` um. |
| `Area.Factory.toBinaryArea(input: List<String>, one: Char, zero: Char)` | Wandelt das `one`-Zeichen zu `1` und das `zero`-Zeichen zu `0` um. Andere Zeichen werden als `0` behandelt. |

## Weitere Klassen

### `Line`

Verarbeitet eine Linie aus zwei durch Komma getrennten Punkten. Der Konstruktor erwartet eine Liste mit genau zwei Eintraegen im Format `"x,y"` und `"x,y"`.

| Methode | Beschreibung |
|---|---|
| `isHorizontal()` | Prueft, ob beide Punkte dieselbe y-Koordinate haben. |
| `isVertical()` | Prueft, ob beide Punkte dieselbe x-Koordinate haben. |
| `contains(point: Point2D)` | Prueft, ob ein Punkt auf der berechneten Linie liegt. |
| `getYAt(x: Int)` | Berechnet die y-Koordinate fuer eine x-Koordinate. |
| `getAllIntegerPoints()` | Liefert alle ganzzahligen Linienpunkte zwischen den Endpunkten. |
| `toString()` | Gibt die Linie als `"(x, y) -> (x, y)"` aus. |

### `MyStack<E>`

Ein einfacher stapelbasierter `Collection<E>`-Container. Die interne Reihenfolge entspricht dem Einfuegen; das letzte Element ist die Spitze.

| Methode | Beschreibung |
|---|---|
| `push(element: E)` | Legt ein Element auf den Stapel. |
| `peek()` | Liefert das oberste Element, ohne es zu entfernen. |
| `pop()` | Entfernt und liefert das oberste Element. |
| `isEmpty()` | Prueft, ob der Stapel leer ist. |
| `contains(element: E)` | Prueft auf Enthaltensein. |
| `containsAll(elements: Collection<E>)` | Prueft, ob alle angegebenen Elemente enthalten sind. |
| `iterator()` | Liefert einen Iterator ueber die gespeicherten Elemente. |
| `size` | Liefert die Anzahl gespeicherter Elemente. |

## Erweiterungsfunktionen

### Allgemeine Hilfsfunktionen

| Funktion | Beschreibung |
|---|---|
| `readInput(name: String)` | Liest `data/<name>.txt` zeilenweise. |
| `String.md5()` | Berechnet den 32-Zeichen-MD5-Hash des Strings. |
| `Any?.println()` | Gibt den Wert auf der Standardausgabe aus. |
| `timing(block: () -> T)` | Fuehrt einen Block aus und gibt seine Laufzeit in Millisekunden aus; der Rueckgabewert des Blocks bleibt erhalten. |

Typealiases in `Utils.kt`: `Graph = Map<String, List<String>>`, `Path = List<String>` und `Fold = Pair<Char, Int>`.

### Konsolenfarben

Die Konstanten `ANSI_RESET`, `ANSI_RED`, `ANSI_GREEN`, `ANSI_YELLOW` und `ANSI_BLUE` enthalten ANSI-Escape-Sequenzen. Die Erweiterungen `red()`, `green()`, `yellow()` und `blue()` umschliessen einen String mit der jeweiligen Farbe und einem Reset.

### Listen

| Funktion | Beschreibung |
|---|---|
| `MutableList<T>.move(item, newIndex)` | Verschiebt das erste Vorkommen eines Objekts an einen neuen Index. |
| `MutableList<T>.moveAt(oldIndex, newIndex)` | Verschiebt das Element an `oldIndex`. |
| `MutableList<T>.moveAll(newIndex, predicate)` | Verschiebt alle passenden Elemente zusammen an den angegebenen Zielbereich. |
| `MutableList<T>.moveUpAt(index)` | Verschiebt das Element an `index` um eine Position nach vorne. |
| `MutableList<T>.moveDownAt(index)` | Verschiebt das Element an `index` um eine Position nach hinten. |
| `MutableList<T>.moveUp(item)` | Verschiebt das erste Vorkommen nach vorne und meldet Erfolg als `Boolean`. |
| `MutableList<T>.moveDown(item)` | Verschiebt das erste Vorkommen nach hinten und meldet Erfolg als `Boolean`. |
| `MutableList<T>.swap(indexOne, indexTwo)` | Tauscht Elemente anhand ihrer Indizes. |
| `MutableList<T>.swap(itemOne, itemTwo)` | Tauscht die Elemente anhand ihrer Werte. |
| `List<T>.partitionGroups(divider)` | Teilt eine Liste vor jedem Divider auf. Leere Gruppen werden fuer aufeinanderfolgende Divider erzeugt; ein nachgestellter Divider erzeugt keine Zusatzgruppe. |

`List<String>.at(point: Point2D)` liefert das Zeichen an der Punktposition; `isOnMap(point: Point2D)` prueft, ob die Position innerhalb der zweidimensionalen Liste liegt.

### Nested Lists und Suchrichtungen

Fuer `List<List<T>>` erzeugen die folgenden Funktionen Sequenzen zusammen mit Startposition und Richtung als `Triple<Sequenz, Start-Paar, Richtungs-Paar>`:

| Funktion | Ergebnis |
|---|---|
| `getRows()` | Alle Zeilen; Start `(Zeile, 0)`, Richtung `(0, 1)`. |
| `getColumns()` | Alle Spalten; Start `(0, Spalte)`, Richtung `(1, 0)`. |
| `getNWSODiagonals(wordLength)` | Nordwest-Suedost-Diagonalen mit mindestens `wordLength` Elementen. |
| `getNOSWDiagonals(wordLength)` | Nordost-Suedwest-Diagonalen mit mindestens `wordLength` Elementen. |

Die String-Varianten `getStringRows`, `getStringColumns`, `getStringNWSODiagonals` und `getStringNOSWDiagonals` liefern dieselben Sequenzen als `String`.

### ArrayDeque

| Funktion | Beschreibung |
|---|---|
| `ArrayDeque<T>.push(item)` | Fuegt ein Element vorne ein. |
| `ArrayDeque<T>.pop()` | Entfernt und liefert das erste Element. |
| `ArrayDeque<T>.peek()` | Liefert das erste Element, ohne es zu entfernen. |

### Intervalle und vergleichbare Werte

| Funktion | Beschreibung |
|---|---|
| `mergeIntervals(intervals, areAdjacent)` | Sortiert und verschmilzt ueberlappende Intervalle. Die optionale Funktion `areAdjacent` kann Nachbarschaft ebenfalls als Zusammenfuehrungsgrund behandeln. |
| `topMax(n, collection)` | Liefert die hoechstens `n` groessten Elemente absteigend sortiert. |
| `topMin(n, collection)` | Liefert die hoechstens `n` kleinsten Elemente aufsteigend sortiert. |

### SNAFU-Zahlen

| Funktion | Beschreibung |
|---|---|
| `String.parseSNAFU()` | Wandelt einen String mit den Ziffern `=` (`-2`), `-` (`-1`), `0`, `1` oder `2` in einen `Long` um. Ungueltige Zeichen werfen `NumberFormatException`. |
| `Long.toSNAFU()` | Wandelt eine Ganzzahl in ihre SNAFU-Darstellung um. |
