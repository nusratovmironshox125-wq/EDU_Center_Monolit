package uz.educenter.info.time.source;

import java.time.Instant;
import java.time.ZoneId;

/**
 * A trusted time server outside the application (DIP: the service does not know which server it is).
 */
public interface ExternalTimeSource {

    /** Current moment according to the server. Throws {@link TimeSourceException} when it cannot answer. */
    Instant now(ZoneId zone);

    /** Short name shown to the user, e.g. {@code timeapi.io}. */
    String name();
}
