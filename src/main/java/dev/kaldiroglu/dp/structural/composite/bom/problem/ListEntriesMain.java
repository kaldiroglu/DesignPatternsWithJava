package dev.kaldiroglu.dp.structural.composite.bom.problem;

import dev.kaldiroglu.dp.structural.composite.bom.solution.BomComponent;
import dev.kaldiroglu.dp.structural.composite.bom.solution.BomLine;
import dev.kaldiroglu.dp.structural.composite.bom.solution.ProductCatalog;

/** What the missing quantity costs: one list entry per spoke, and two copies of the wheel. */
public class ListEntriesMain {

    public static void main(String[] args) {
        Assembly bicycle = NaiveProductCatalog.cityBicycle().bicycle();
        BomComponent compositeBicycle = ProductCatalog.cityBicycle().bicycle();

        System.out.println("=== ...and pays for every duplicated list entry ===");
        System.out.printf("Child-list entries walked per query: %d%n", listEntries(bicycle));
        System.out.printf("(the Composite version walks %d)%n", compositeLines(compositeBicycle));
    }

    /** Counts the child-list entries any full traversal has to walk. */
    private static int listEntries(Assembly assembly) {
        int entries = assembly.parts().size() + assembly.subAssemblies().size();
        for (Assembly sub : assembly.subAssemblies()) {
            entries += listEntries(sub);
        }
        return entries;
    }

    /** Counts the lines a full traversal of the Composite version walks. */
    private static int compositeLines(BomComponent component) {
        int lines = component.lines().size();
        for (BomLine line : component.lines()) {
            lines += compositeLines(line.component());
        }
        return lines;
    }
}
