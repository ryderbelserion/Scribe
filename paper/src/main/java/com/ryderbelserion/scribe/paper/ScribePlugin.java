package com.ryderbelserion.scribe.paper;

import com.ryderbelserion.scribe.Scribe;
import com.ryderbelserion.scribe.objects.ScribeLogger;
import com.ryderbelserion.scribe.objects.other.Note;
import com.ryderbelserion.scribe.objects.other.Pen;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

public class ScribePlugin extends JavaPlugin {

    private final ScribeLogger logger;
    private final Scribe scribe;

    public ScribePlugin() {
        this.scribe = new Scribe(
                getName(),
                "Plugin thread",
                Pen.of().withConsole("[{name}] {color}{message}{reset}{separator}").withFile("[{date}] [{prefix}/{color}{level}{reset}]: {color}{message}{reset}{separator}"),
                getDataPath().resolve("logs").resolve("latest.log")
        );

        final ScribeLogger logger = this.scribe.get();

        logger.warn(Note.of("This is a test with {0} for {1}!"), "Scribe", "placeholders");

        this.logger = logger;
    }

    @Override
    public void onEnable() {
        getLogger().warn("This is a test, {0}", "beans");
    }

    @Override
    public void onDisable() {
        this.scribe.purge();
    }

    @Override
    public @NonNull ScribeLogger getLogger() {
        return this.logger;
    }
}