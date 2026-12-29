import com.ryderbelserion.scribe.Scribe;
import client.debug.DebugLogger;
import com.ryderbelserion.scribe.objects.ScribeLogger;

void main() {
    final Scribe scribe = new Scribe("scribe", "Client thread", Path.of("logs").resolve("latest.log"), 4000, true, false);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        final ScribeLogger logger = scribe.get();

        logger.warning("Shutting down!");
        logger.getChild("Debug").warning("Shutting down!");

        logger.close();
    }));


    final ScribeLogger logger = scribe.get();

    logger.addChild("Debug", new DebugLogger(logger));

    logger.warning("Guten Tag!!");

    logger.getChild("Debug").warning("Guten Tag!");
}