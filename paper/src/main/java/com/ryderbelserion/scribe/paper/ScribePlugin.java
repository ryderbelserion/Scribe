package com.ryderbelserion.scribe.paper;

import com.ryderbelserion.scribe.Scribe;
import com.ryderbelserion.scribe.objects.ScribeLogger;
import com.ryderbelserion.scribe.objects.other.Note;
import com.ryderbelserion.scribe.objects.other.Pen;
import org.bukkit.plugin.java.JavaPlugin;

public class ScribePlugin extends JavaPlugin {

    public ScribePlugin() {
        final Scribe scribe = new Scribe(
                getName(),
                "Plugin thread",
                Pen.of().add("console", "[{name}] {color}{message}{separator}{reset}").add("file", "[{date}] [{prefix}/{color}{level}{reset}]: {color}{message}{separator}{reset}"),
                getDataPath().resolve("logs").resolve("latest.log")
        );

        final ScribeLogger logger = scribe.get();

        logger.warn(Note.of("This is a test with {0} for {1}!"), "Scribe", "placeholders");
    }

    @Override
    public void onEnable() {

    }
}