package dev.kaldiroglu.dp.structural.bridge.gof.solution;

import dev.kaldiroglu.dp.structural.bridge.gof.Canvas;

/**
 * The <b>Implementor</b> (GoF p. 154): the interface for window implementations.
 * <p>
 * Read the method names. They are <em>device primitives</em> — the smallest operations a
 * windowing system can be asked for — not window operations. GoF is explicit about this
 * in the Participants entry for Implementor (p. 154):
 * <blockquote>
 * "Typically the Implementor interface provides only primitive operations, and Abstraction
 * defines higher-level operations based on these primitives."
 * </blockquote>
 * Their sample code calls WindowImp "the abstract class that declares an interface to the
 * underlying windowing system" (p. 157).
 * That split is the solution. If this interface grew a {@code drawIcon()} method it would
 * stop being an implementor and start being a second copy of the abstraction.
 */
public interface WindowImp {

    /** The name of the windowing system behind this implementation. */
    String platform();

    void deviceRect(Canvas canvas, int x, int y, int width, int height);

    void deviceText(Canvas canvas, int x, int y, String text);

    /** Bring the window to the front. Recorded rather than drawn, so tests can see it. */
    void deviceRaise();

    void deviceLower();

    /** What the platform has been asked to do, in order. */
    java.util.List<String> journal();
}
