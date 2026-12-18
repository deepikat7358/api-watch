
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import org.springframework.stereotype.Component;

@Component
public class StatusClassifier {

    public enum Status {
        UP,
        DOWN,
        SLOW
    }

    public Status classify(ProbeResult result, long slowThresholdMs) {

        if (result == null) {
            return Status.DOWN;
        }

        if (slowThresholdMs < 0) {
            throw new IllegalArgumentException(
                    "Slow threshold cannot be negative"
            );
        }

        if (!result.isSuccessful()) {
            return Status.DOWN;
        }

        if (result.getResponseTimeMs() > slowThresholdMs) {
            return Status.SLOW;
        }

        return Status.UP;
    }
}

