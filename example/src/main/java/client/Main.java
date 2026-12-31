import client.debug.DebugLogger;
import com.ryderbelserion.scribe.Scribe;
import com.ryderbelserion.scribe.objects.ScribeLogger;
import com.ryderbelserion.scribe.objects.other.Note;
import com.ryderbelserion.scribe.objects.other.Pen;

void main() {
    final Scribe scribe = new Scribe("scribe", "Client thread", Pen.of().withConsole("[{date}] [{prefix}/{color}{level}{reset}]: {color}{message}{reset}{separator}"),
            Path.of("client").resolve("logs").resolve("latest.log"), 4000, true, false);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        final ScribeLogger logger = scribe.get();

        logger.warning("Shutting down!");
        logger.getChild("Debug").warn(Note.of("Shutting down!"));

        scribe.purge();
    }));

    final ScribeLogger logger = scribe.get();

    logger.addChild("Debug", new DebugLogger(logger));

    logger.warn(Note.of("This is a test with {0} for {1}!"), "Scribe", "placeholders");

    logger.getChild("Debug").info(Note.of("Guten Tag! Today is a {0} day!"), "good");
}