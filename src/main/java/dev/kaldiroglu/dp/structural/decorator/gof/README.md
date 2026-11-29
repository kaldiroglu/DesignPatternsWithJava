<!--
Model: Claude Opus 5 (claude-opus-5)
Created: 2026-07-28
-->

# `decorator.gof` — the two examples from the book

*For further enquiry please contact Akin Kaldiroglu at akin@kaldiroglu.dev*

**Source:** *Design Patterns: Elements of Reusable Object-Oriented Software* — Decorator,
pp. 175–184.

Both examples the chapter gives, each implemented twice: once by **subclassing**
(`problem`) and once by **decorating** (`solution`). A comparison test proves the two
produce identical output, so every remaining difference is a difference of design.

## Layout

```
gof/
├── uml/                  6 diagrams, .puml + .png
├── visual/               Canvas, TextLayout, Main
│   ├── problem/          TextView + 4 subclasses, Main
│   └── solution/         VisualComponent, TextView, Decorator, Border, Scroll, Main
└── stream/               Stream, Codecs, Main
    ├── problem/          FileStream, SocketStream + 4 subclasses, Main
    └── solution/         FileStream, SocketStream, StreamDecorator, Compressing, ASCII7, Main
```

## Example 1 — VisualComponent (Motivation, p. 175)

**`problem`** — five classes for two embellishments. `drawScrollbar` appears **three
times**, because no class can inherit from both parents, and the same two embellishments
in the other order draw a different picture, so that needs its own class too.

**`solution`** — four classes covering every combination.

Both render onto a character `Canvas`, so the tests assert the actual picture:

```
Border(Scroll(text))    Scroll(Border(text))    Border(Border(text))

+------+                +-----+^                +-------+
|hello^|                |hello|#                |+-----+|
|therev|                |there|#                ||hello||
+------+                +-----+v                ||there||
                                                |+-----+|
                                                +-------+
```

The third is GoF consequence 1 (more flexibility than static inheritance): "Decorators
also make it easy to add a property twice" (p. 178). It costs nothing.

## Example 2 — Stream (Known Uses, pp. 183–184)

GoF's `HandleBufferFull` mechanic is kept rather than simplified away: it is what makes
these decorators interesting, because they transform the **buffer** on its way out rather
than merely observing the call. GoF's chain on p. 184 is written the same way here; only
the text written to the stream is different:

```java
Stream aStream = new CompressingStream(new ASCII7Stream(new FileStream()));
aStream.putInt(12);
aStream.putString(" aaa café");
aStream.close();                       // -> "12 3a cafe"
```

This example carries an ordering lesson the visual one cannot. Folding `ä` to `a` next to
an existing `a` creates a run that compression can only exploit if it runs *after* the
folding:

| Chain | Input `"aä"` | Output |
|---|---|---|
| `Compressing(ASCII7(file))` | compress first — two different characters | `aa` |
| `ASCII7(Compressing(file))` | fold first — compression finds a run | `2a` |

## What the tests establish — 34 tests

| Test | Count | Point |
|---|---|---|
| `VisualProblemTest` | 5 | Each subclass draws what its name says; the two orders are two classes and two pictures; a view cannot get a border after it is built; three classes declare `drawScrollbar`, and the run prints "three times"; the run's "Four subclasses" and "eleven more classes" are counted from the package |
| `VisualSolutionTest` | 7 | One decorator adds one responsibility; two decorators in two orders give two pictures; a border twice (GoF consequence 1, more flexibility than static inheritance); decoration at run time; the decorated component is a different object (GoF consequence 3, a decorator and its component aren't identical); a decorator needs a component; `solution.Main` prints the three pictures |
| `DesignComparisonTest` | 3 | Both designs draw the same picture in both orders; five classes against four, counted from the packages, and a third embellishment costs eleven classes against one |
| `SkinAndGutsTest` | 5 | The switching and the styled border draw the same pictures for every style; the three styles differ; a fourth style is a new class; `StyledBorderDecorator` names no concrete style; the component is still unaware of the border |
| `StreamTest` | 14 | The codecs; each subclass and each decorator writes the bytes it should; GoF's chain from p. 184; `SampleCodeMain` prints `12 3a cafe`; the two orders give different bytes; buffers flush on `close()` and when full; both designs write the same bytes; the heading names Known Uses; the counts that `problem.Main` and `solution.Main` print are counted from the packages; `CompressingSocketStream` repeats the body of `CompressingFileStream` |

## Run it with

```bash
mvn -o test -Dtest='VisualProblemTest,VisualSolutionTest,DesignComparisonTest,StreamTest'

G=dev.kaldiroglu.dp.structural.decorator.gof
java -cp target/classes $G.visual.problem.Main    # one subclass per combination
java -cp target/classes $G.visual.solution.Main   # the same pictures, from two decorators
java -cp target/classes $G.stream.problem.Main    # one subclass per pair
java -cp target/classes $G.stream.solution.Main   # two decorators over any destination

java -cp target/classes $G.visual.Main            # both designs, in order
java -cp target/classes $G.stream.Main            # both designs, in order

plantuml -tpng uml/**/*.puml
```
