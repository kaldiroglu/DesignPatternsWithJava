<!--
Model: Claude Opus 5 (claude-opus-5)
Created: 2026-07-28
-->

# `composite.graphic` — shapes on a canvas

*For further enquiry please contact Akin Kaldiroglu at akin@kaldiroglu.dev*

Four leaf shapes and a canvas that holds them — and holds other canvases, which is the whole
point. `shapeCount()` is the payoff: a leaf answers 1, a canvas adds up its children, and a
client asks one object for a number that covers the whole tree.

## The design decision

Child management is on **`CompositeGraphic`**, not on `Graphic`. That is the **safe** side
of GoF's implementation issue 4 (declaring the child management operations, p. 167), and the opposite of what the book recommends:

- **The gain.** `new Circle(..).addGraphic(..)` does not compile. The mistake is caught by
  the compiler rather than by a run-time exception.
- **The bill.** A client that *builds* a tree has to hold a `CompositeGraphic`, so
  uniformity is lost exactly where the structure is assembled.

`composite.bom` and `composite.fileSystem` take the same side. `composite.gof` and
`composite.hw.surveyform` take the transparent side, so the repository contains both answers and they can be compared rather than asserted.

## What the code does

| Class | Role |
|---|---|
| `Graphic` | **Component** — `draw()`, `erase()`, `paint()` and `shapeCount()`; no child management |
| `Circle` · `Ellipse` · `Rectangle` · `Triangle` | **Leaf** — draw themselves and count as one |
| `CompositeGraphic` | Child management: `addGraphic`, `removeGraphic`, `getGraphics`, `listGraphic` |
| `Canvas` | **Composite** — holds graphics and answers by asking them |

`shapeCount()` is the aggregate worth having: a canvas reports every shape beneath it,
however deep the nesting goes, and `listGraphic()` prints the tree with indentation using the
same recursion.

## Run it with

```bash
mvn -o test -Dtest=GraphicCompositeTest        # 7 tests
G=dev.kaldiroglu.dp.structural.composite.graphic
java -cp target/classes $G.DrawMain         # list the tree, then draw it
java -cp target/classes $G.ShapeCountMain   # the roll-up across two levels
java -cp target/classes $G.SafetyMain       # what the client must know
```
