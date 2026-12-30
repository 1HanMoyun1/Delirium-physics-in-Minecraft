package dev.ragdoll.forge.client;

/** The particle shader discards fragments below 0.1 alpha. All four lobes shrink together. */
final class WaterBloodFade {
    static final double CUTOFF = .1;
    static final double MAX_CLOUD = 1 + 3 * .45;

    private WaterBloodFade() {}

    static double radius(double time) { return .16 + .065 * Math.sqrt(time + 1); }

    static double opacity(double strength, double time, double radius) {
        return strength * .5 / (.5 + radius * radius) * Math.pow(Math.max(0, 1 - time / 300), 1.4);
    }

    static boolean visible(double strength, double time) {
        return MAX_CLOUD * opacity(strength, time, radius(time)) >= CUTOFF;
    }
}
