package dev.ragdoll.nm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class PhysicsProfileTest {
    @TempDir Path config;
    final Properties options = new Properties();

    private PhysicsProfile select() {
        return PhysicsProfile.select(config, config.resolve("模型"), options);
    }

    private Path export() throws IOException {
        Path data = Files.createDirectory(config.resolve("模型"));
        for (String name : new String[]{"character.xrt", "build.txt", "taskparams.txt"}) {
            Files.createFile(data.resolve(name));
        }
        return data;
    }

    @Test void freshAndIncompleteInstallsNeedNoGame() throws IOException {
        assertTrue(select().standalone());
        Files.createFile(Files.createDirectory(config.resolve("模型")).resolve("numbers.kv"));
        assertTrue(select().standalone());
        options.setProperty("profile", "gta");
        assertThrows(IllegalStateException.class, this::select);
    }

    @Test void autoKeepsAnExistingExportAndSurvivesMovingTheGame() throws IOException {
        Path numbers = Files.createFile(export().resolve("numbers.kv"));
        assertEquals(numbers, select().gtaSource());
        options.setProperty("gta", "game");
        assertEquals(numbers, select().gtaSource());
        Path game = Files.createDirectory(config.resolve("game"));
        assertEquals(numbers, select().gtaSource());
        Files.createFile(game.resolve("GTAIV.exe"));
        assertEquals(game, select().gtaSource());
        options.setProperty("profile", "standalone");
        assertTrue(select().standalone());
    }

    @Test void explicitProfileDoesNotSilentlyChangeOnBadConfig() throws IOException {
        Path named = Files.createFile(export().resolve("local-numbers"));
        options.setProperty("profile", "gta");
        options.setProperty("gta", "模型/local-numbers");
        assertEquals(named, select().gtaSource());
        options.setProperty("profile", "typo");
        assertThrows(IllegalArgumentException.class, this::select);
    }
}
