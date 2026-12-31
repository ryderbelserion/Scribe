package client.debug;

import com.ryderbelserion.scribe.objects.ScribeLogger;
import com.ryderbelserion.scribe.objects.other.Pen;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class DebugLogger extends ScribeLogger {

    private final Logger logger;

    public DebugLogger(final Logger logger) {
        super(logger.getName() + ".Debug", null, Pen.of());

        setLevel(logger.getLevel());

        this.logger = logger;
    }

    @Override
    public void log(final LogRecord record) {
        if (!this.logger.isLoggable(record.getLevel())) {
            return;
        }

        record.setMessage("[Debug] %s".formatted(record.getMessage()));

        this.logger.log(record);
    }
}