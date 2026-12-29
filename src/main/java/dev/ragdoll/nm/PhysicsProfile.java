package dev.ragdoll.nm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/** Select a complete profile before touching the process-wide state in the SDK. */
record PhysicsProfile(Path gtaSource) {
    boolean standalone() { return gtaSource == null; }

    static PhysicsProfile select(Path config, Path data, Properties options) {
        String mode = options.getProperty("profile", "auto").trim().toLowerCase(Locale.ROOT);
        if (mode.equals("standalone")) return new PhysicsProfile(null);
        if (!mode.equals("auto") && !mode.equals("gta")) {
            throw new IllegalArgumentException("Unknown profile=" + mode + " (use auto, standalone or gta)");
        }
        Path cache = data.resolve(NmSystem.NUMBERS_FILE).toAbsolutePath();
        String gta = options.getProperty("gta", "").trim();
        Path source = gta.isEmpty() ? cache : config.resolve(gta).toAbsolutePath();
        // Respect existing installations. If the player moved GTA IV, prefer their complete local export.
        if (mode.equals("auto") && !available(source)) source = cache;
        if (available(source)
                && Files.isRegularFile(data.resolve("character.xrt"))
                && Files.isRegularFile(data.resolve("taskparams.txt"))
                && Files.isRegularFile(data.resolve("build.txt"))) {
            return new PhysicsProfile(source);
        }
        if (mode.equals("gta")) {
            throw new IllegalStateException("Incomplete local GTA IV profile in " + data
                    + ". Check gta= and nm=, or set profile=standalone.");
        }
        return new PhysicsProfile(null);
    }

    private static boolean available(Path path) {
        return Files.isRegularFile(path) || Files.isRegularFile(path.resolve("GTAIV.exe"))
                || Files.isRegularFile(path.resolve("default.xex"));
    }
}
