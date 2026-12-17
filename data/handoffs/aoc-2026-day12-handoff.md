# Handoff: AoC 2026 Day 12, Part 1

## Zusammenarbeit

- Auf Deutsch kommunizieren und den Ansatz gemeinsam besprechen.
- Der Nutzer implementiert selbst; Änderungen am Lösungscode nur auf ausdrückliche Aufforderung übernehmen.
- Kleine, konkrete Hilfestellungen geben und vorhandenen Code erklären. Keine unerbetenen Lösungen in einer anderen Programmiersprache.

## Aufgabe und vereinbarter Ansatz

- Raum `T` achtmal rekursiv expandieren; erst danach das mondäne Schema als Wände (`#`) und Gänge (`.`) einsetzen. Gesucht ist die minimale Schrittzahl vom linken zum rechten Rand.
- Die vollständig expandierte Karte nicht erzeugen und nicht auf einzelnen Zellen der fertigen Karte suchen.
- Räume durch ihre Randöffnungen und die kürzesten Distanzen zwischen allen erreichbaren Paaren dieser Öffnungen darstellen. Jede Öffnung ist ein eigener Knoten; auch Verbindungen zwischen Öffnungen derselben Seite sind relevant. Für ein festes Paar genügt die kürzeste Distanz; andere Paare dürfen nicht verworfen werden.
- Basis: Distanzen im mondänen Schema per Breitensuche bestimmen.
- Rekursiver Schritt: Die reduzierten Teilräume gemäß rekursivem Schema zusammensetzen, zueinander passende Randzellen benachbarter Teilräume mit Kosten 1 verbinden und auf dem gewichteten Graphen die Distanzen zwischen den Randöffnungen des übergeordneten Raums bestimmen. Gleiche Raum-/Tiefenkombinationen wiederverwenden.
- Nach acht Ebenen für `T` die kleinste Distanz zwischen einer linken und einer rechten Öffnung bestimmen. Exakte Start-/Ziel- und Schrittzählungsregeln bei Bedarf anhand der Aufgabenstellung klären.
- Bewusst offene Frage: Die Zahl der Randöffnungen und ihrer Paare kann stark wachsen. Zunächst mit der vollständigen Verbindungstabelle beginnen und das Wachstum je Ebene beobachten; bei Bedarf später eine kompaktere Darstellung untersuchen.

## Aktueller Stand

- Lösung und Parser: `src\de\werner\adventofcode\year2026\Day12.kt`.
- Eingaben: `data\2026\Day12_test.txt` und `data\2026\Day12.txt`. Der Testinput hat vier Räume mit 5×5-Schemas; der eigentliche Input 36 Räume mit 19×19-Schemas.
- Der Nutzer hat `Room` und einen indexbasierten Parser für `Map<Char, Room>` geschrieben. `skipEmptyLines()` überspringt Leerzeilen; beide Schemas werden getrennt gesammelt. `solvePart1` ruft den Parser auf und gibt noch `0L` zurück. Die erwartete Testantwort steht bereits im Code.
- Parsing und Distanzberechnung sollen getrennt bleiben, da Distanzen auch von der Rekursionstiefe abhängen.
- Der Parser wurde in der Unterhaltung noch nicht durch einen Test verifiziert. Die zuletzt besprochenen Alternativen mit `state % 3` bzw. in Blöcke zerlegtem Input erschienen dem Nutzer nicht übersichtlicher; der bestehende Parser ist die aktuelle Wahl.

## Nächster Schritt

Mit dem Nutzer beim Parser weitermachen: zuerst gemeinsam prüfen, ob der Testinput die erwarteten vier Labels und je zwei 5×5-Schemas liefert. Anschließend die Darstellung der Randöffnungen und Distanzen für die mondänen Räume besprechen. Nicht ohne Aufforderung implementieren.

Beim Zählen der Ebenen aufpassen: Bei acht Ersetzungen durch jeweils ein 5×5-Schema und einem anschließenden mondänen 5×5-Schema wäre die Seitenlänge rechnerisch 5⁹. Die anfangs genannte Zahl 9.765.625 entspricht 5¹⁰; die konkrete Konvention gegebenenfalls anhand der Aufgabe prüfen.

## Suggested skills

- Keine spezielle Skill erforderlich. Die `debug`-Skill nur verwenden, falls der Nutzer ausdrücklich Debugging oder die Untersuchung unerwarteten Laufzeitverhaltens verlangt.
