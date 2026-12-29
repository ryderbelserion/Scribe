import com.ryderbelserion.scribe.Scribe;
import client.debug.DebugLogger;
import com.ryderbelserion.scribe.objects.ScribeLogger;

void main() {
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        final ScribeLogger logger = Scribe.get();

        logger.warning("Shutting down!");
        logger.getChild("Debug").warning("Shutting down!");

        logger.close();
    }));

    Scribe.add("default", new ScribeLogger("scribe", "Client thread").withFileHandler(
            "logs/latest.log",
            4000, // 4kb limit before rolling over.
            true,
            false
    ).build());

    final ScribeLogger logger = Scribe.get();

    logger.addChild("Debug", new DebugLogger(logger));

    logger.warning("Guten Tag!!");

    logger.getChild("Debug").warning("Guten Tag!");
}