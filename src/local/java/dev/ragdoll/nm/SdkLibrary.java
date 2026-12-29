package dev.ragdoll.nm;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;

/** Only Fabric and explicitly private Forge builds can load a user-supplied SDK. */
public record SdkLibrary(Path path, Properties settings) {
    public static SdkLibrary resolve(Path config) throws IOException {
        var restored = BundledConfig.restore(config, SdkLibrary.class.getClassLoader());
        if (!restored.isEmpty()) org.slf4j.LoggerFactory.getLogger("activeragdoll")
                .info("Restored {} file(s) from the private JAR", restored.size());
        Properties settings = NmSystem.readSettings(config);
        Path path = config.resolve(settings.getProperty("library", "delirium_physics.dll"));
        return new SdkLibrary(path.toAbsolutePath(), settings);
    }
}
