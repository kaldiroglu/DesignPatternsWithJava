# Flyweight Pattern (Structural) — GoF's Document Editor Example

*For further enquiry please contact Akin Kaldiroglu at akin@kaldiroglu.dev*

**Project:** Structural Design Patterns course — Flyweight
**Created:** 2026-06-22
**Source:** Gamma, Helm, Johnson, Vlissides, *Design Patterns: Elements of Reusable Object-Oriented Software*, **Flyweight, pp. 195–206**.

This package reproduces GoF's motivating example for Flyweight: a document editor that uses an object for every character (Motivation, pp. 195–197; Sample Code, pp. 201–205). The Flyweight chapter calls it a document editor, not Lexi. Lexi is the case study in chapter 2, which leaves Flyweight "as an exercise for the reader" (p. 39).

---

## Why Flyweight? (the problem, p. 195)

A document editor would like to treat *everything* — including every single character — as an object, so that the same machinery handles text, lines, figures, and tables uniformly. But a naive design allocates one object **per character occurrence**. A modest document has hundreds of thousands of characters, so this explodes memory.

> *Intent (p. 195): "Use sharing to support large numbers of fine-grained objects efficiently."*

**Flyweight's idea:** create one shared object per *distinct* character and reuse it everywhere that character appears.

### Intrinsic vs. extrinsic state (the heart of the pattern, p. 196)

| State | Meaning | Where it lives | Example here |
|-------|---------|----------------|--------------|
| **Intrinsic** | Context-independent; can be shared | Inside the flyweight | the character code (`'a'`) |
| **Extrinsic** | Context-dependent; *cannot* be shared | Supplied by the client at call time | the font, the position |

Because a `CharacterGlyph`'s only stored state is its code, one `CharacterGlyph('a')` can serve **every** 'a' in the document. The font and position differ per occurrence, so they are passed *into* `draw()` via a `GlyphContext` rather than stored.

---

## Structure → Participants (pp. 198–199)

| GoF participant | This example |
|-----------------|--------------|
| **Flyweight** | `Glyph` (abstract) |
| **ConcreteFlyweight** | `CharacterGlyph` — GoF's *Character* (intrinsic state = char code, shared) |
| **UnsharedConcreteFlyweight** | `Row`, `Column` (own their children, not shared) |
| **FlyweightFactory** | `GlyphFactory` (pools and shares `CharacterGlyph`s) |
| **Client** | `FontRangesMain` and `SharingCountMain`, with `GlyphContext` holding the extrinsic state |

> **Note on fidelity:** GoF store the per-position font in a compact **BTree** (p. 202). This package uses a plain `index → Font` map inside `GlyphContext` instead, because it is simpler to read; GoF do not suggest it. Everything else follows the book's structure.
>
> **Naming:** GoF's *Character* participant is named `CharacterGlyph` here so it does not clash with `java.lang.Character`. The method names (`createCharacter`, …) keep the domain word "character".

---

## UML Class Diagram

The rendered diagram is [`uml/Flyweight - Glyphs - Class Diagram.png`](uml/Flyweight%20-%20Glyphs%20-%20Class%20Diagram.png), from the PlantUML source beside it. [`uml/flyweight.puml`](uml/flyweight.puml) (PlantUML) and [`uml/flyweight.mmd`](uml/flyweight.mmd) (Mermaid) are a fuller diagram with every member. The Mermaid version inline:

```mermaid
classDiagram
    class Glyph {
        <<abstract>>
        +draw(Window w, GlyphContext c)
        +insert(Glyph g)
        +child(int i) Glyph
        +childCount() int
    }
    class CharacterGlyph {
        -char charcode
        +draw(Window w, GlyphContext c)
    }
    class Row {
        -List~Glyph~ children
        +draw(Window w, GlyphContext c)
    }
    class Column {
        -List~Glyph~ children
        +draw(Window w, GlyphContext c)
    }
    class GlyphContext {
        -int index
        -Map~int,Font~ fonts
        +next(int step)
        +setFont(Font f, int span)
        +getFont() Font
    }
    class GlyphFactory {
        -Map~char,CharacterGlyph~ characters
        +createCharacter(char c) CharacterGlyph
        +createRow() Row
        +createColumn() Column
    }
    class Font {
        -String name
    }
    class Window {
        +draw(char c, Font f)
        +newLine()
    }

    Glyph <|-- CharacterGlyph : ConcreteFlyweight (GoF Character)
    Glyph <|-- Row : UnsharedConcreteFlyweight
    Glyph <|-- Column : UnsharedConcreteFlyweight
    Glyph o-- "0..*" Glyph : children
    GlyphFactory o-- "0..*" CharacterGlyph : pools (shares)
    GlyphFactory ..> Row : creates
    GlyphFactory ..> Column : creates
    GlyphContext o-- "0..*" Font
    CharacterGlyph ..> GlyphContext : reads font
    CharacterGlyph ..> Window : renders on
```

---

## What the demo shows

`SampleDocument` builds the two-line document `flyweight is a nice solution` / `lightweight is also a nice solution`. `FontRangesMain` assigns line 1 to **Times** and line 2 to **Courier** (extrinsic state set on the `GlyphContext`), renders it, and prints the font of every character. `SharingCountMain` prints the saving:

```
Character occurrences in document : 63
Distinct Character flyweights     : 16
Objects saved by sharing          : 47
```

The letter **`i`** is drawn in *Times* on line 1 and in *Courier* on line 2, from the same shared object. The font is never inside the flyweight.

---

## Project layout

```
gof/
├── README.md               <- you are here (topic overview + UML)
├── Glyph.java              <- Flyweight
├── CharacterGlyph.java     <- ConcreteFlyweight (GoF's Character)
├── Row.java, Column.java   <- UnsharedConcreteFlyweight
├── GlyphFactory.java       <- FlyweightFactory
├── GlyphContext.java       <- the extrinsic state: the font of each position
├── Font.java, Window.java  <- a font value and a drawing surface
├── SampleDocument.java     <- the two-line document both runs use
├── FontRangesMain.java     <- run: the font of every character
├── SharingCountMain.java   <- run: characters against objects
└── uml/
    ├── Flyweight - Glyphs - Class Diagram.puml / .svg / .png
    ├── flyweight.puml      <- PlantUML source, every member
    └── flyweight.mmd       <- Mermaid source
```

The tests are in `src/test/java/dev/kaldiroglu/dp/structural/flyweight/GlyphFlyweightTest.java`.

---

## Run it with

From the repository root:

```bash
mvn -q test -Dtest=GlyphFlyweightTest     # run the unit tests

mvn -q compile
mvn -q exec:java -Dexec.mainClass=dev.kaldiroglu.dp.structural.flyweight.gof.FontRangesMain
mvn -q exec:java -Dexec.mainClass=dev.kaldiroglu.dp.structural.flyweight.gof.SharingCountMain

# or, after compiling, without Maven
java -cp target/classes dev.kaldiroglu.dp.structural.flyweight.gof.SharingCountMain
```
