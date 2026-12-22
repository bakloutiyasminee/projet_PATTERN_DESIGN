package maintenance;

import java.time.LocalDateTime;

/** Ligne du journal de maintenance. */
public record Intervention(LocalDateTime date, String description) {
}
