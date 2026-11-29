package dev.kaldiroglu.dp.structural.facade.notification.solution1;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated result from a notify() call — which channels succeeded or failed.
 */
public class NotificationResult {
    private final Map<String, Boolean> results;

    public NotificationResult() {
        // Insertion order: the order the facade tries the channels (email, sms, slack,
        // push), so toString always prints the same line.
        this.results = new LinkedHashMap<>();
    }

    public void record(String channel, boolean success) {
        results.put(channel, success);
    }

    public boolean allSucceeded() {
        return results.values().stream().allMatch(Boolean::booleanValue);
    }

    public Map<String, Boolean> getResults() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(results));
    }

    @Override
    public String toString() {
        return "NotificationResult" + results;
    }
}
