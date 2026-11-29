package dev.kaldiroglu.dp.structural.flyweight.hw.log;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Thirty thousand log lines from three call sites. */
public class Main {

    private static final int ROUNDS = 10_000;

    public static void main(String[] args) {
        Clock clock = Clock.fixed(Instant.parse("2026-07-28T09:15:00Z"), ZoneOffset.UTC);
        Logger logger = new Logger(new LogSourceRegistry(), clock);

        for (int i = 0; i < ROUNDS; i++) {
            logger.log("INFO", "orders", "OrderService", "confirm", "OrderService.java",
                    "order " + i + " confirmed");
            logger.log("WARN", "orders", "OrderService", "retry", "OrderService.java",
                    "retrying order " + i);
            logger.log("INFO", "billing", "InvoiceService", "issue", "InvoiceService.java",
                    "invoice for order " + i);
        }

        Map<LogSource, Boolean> distinctObjects = new IdentityHashMap<>();
        Set<List<String>> callSites = new HashSet<>();
        for (LogEvent event : logger.events()) {
            LogSource source = event.source();
            distinctObjects.put(source, Boolean.TRUE);
            callSites.add(List.of(source.logger(), source.className(), source.methodName(),
                    source.fileName()));
        }

        System.out.printf("Log lines emitted        : %,d%n", logger.eventCount());
        System.out.println("Call sites in the code   : " + callSites.size());
        System.out.println("LogSource objects held   : " + distinctObjects.size());
        System.out.println();
        System.out.println("First line: " + logger.events().get(0).render());
    }
}
