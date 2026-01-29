package academy.validation;

import academy.model.Format;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FormatValidator {
    private static final Logger log = LoggerFactory.getLogger(FormatValidator.class);

    public static Format getFormat(String formatName) {
        try {
            return Format.fromName(formatName);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            throw e;
        }
    }
}
