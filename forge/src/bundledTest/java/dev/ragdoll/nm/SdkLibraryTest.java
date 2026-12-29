package dev.ragdoll.nm;

import com.sun.jna.Platform;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class SdkLibraryTest {
    @TempDir Path root;
    private static final byte[] SDK = {1, 3, 5, 7};

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static Path extract(Path dir, byte[] data, String hash) throws IOException {
        return SdkLibrary.install(dir, new ByteArrayInputStream(data), hash);
    }

    @Test void publishedResourceMatchesPinnedLibrary() throws Exception {
        try (InputStream sdk = SdkLibrary.class.getResourceAsStream(SdkLibrary.FILE)) {
            assertNotNull(sdk);
            assertEquals(SdkLibrary.SHA256, sha256(sdk.readAllBytes()));
        }
    }

    @Test void resolvesOnlyTheBundledSdkAndKeepsExistingProfileSettings() throws Exception {
        Assumptions.assumeTrue(Platform.isWindows() && Platform.is64Bit() && Platform.isIntel());
        Path config = Files.createDirectories(root.resolve("升级 实例/config/activeragdoll"));
        Path external = Files.writeString(config.resolve("other.dll"), "legacy");
        String profile = "library=other.dll\nprofile=standalone\nnm=saved-export\n";
        Path props = Files.writeString(config.resolve("activeragdoll.properties"), profile);

        SdkLibrary sdk = SdkLibrary.resolve(config);
        assertEquals(config.resolve("natives").resolve(SdkLibrary.SHA256).resolve(SdkLibrary.FILE), sdk.path());
        assertEquals(SdkLibrary.SHA256, sha256(Files.readAllBytes(sdk.path())));
        assertEquals("standalone", sdk.settings().getProperty("profile"));
        assertEquals("saved-export", sdk.settings().getProperty("nm"));
        assertEquals(profile, Files.readString(props));
        assertEquals("legacy", Files.readString(external));
    }

    @Test void upgradesLeaveExternalLibraryAndOldVersionsAlone() throws Exception {
        Path config = Files.createDirectories(root.resolve("测试 实例/config/activeragdoll"));
        Path foreign = Files.writeString(config.resolve(SdkLibrary.FILE), "user data");
        Path props = Files.writeString(config.resolve("activeragdoll.properties"), "library=other.dll");
        byte[] old = {2, 4};
        Path older = extract(config, old, sha256(old));
        Path installed = extract(config, SDK, sha256(SDK));
        assertEquals(config.resolve("natives").resolve(sha256(SDK)).resolve(SdkLibrary.FILE), installed);
        assertArrayEquals(old, Files.readAllBytes(older));
        assertArrayEquals(SDK, Files.readAllBytes(installed));
        assertEquals("user data", Files.readString(foreign));
        assertEquals("library=other.dll", Files.readString(props));
    }

    @Test void verifiedCacheNeedsNoSecondCopyAndCorruptionIsRepaired() throws Exception {
        String hash = sha256(SDK);
        Path dll = extract(root, SDK, hash);
        assertEquals(dll, SdkLibrary.install(root, InputStream.nullInputStream(), hash));
        Files.writeString(dll, "bad");
        assertThrows(IOException.class, () -> extract(root, new byte[1], hash));
        assertEquals("bad", Files.readString(dll));
        assertEquals(dll, extract(root, SDK, hash));
        assertArrayEquals(SDK, Files.readAllBytes(dll));
        try (var contents = Files.list(dll.getParent())) {
            assertEquals(1L, contents.count());
        }
    }

    @Test void refusesUnverifiedPayloadAndUnsafeCachePaths() throws Exception {
        String hash = sha256(SDK);
        assertThrows(IOException.class, () -> extract(root, SDK, "../wrong"));
        assertFalse(Files.exists(root.resolve("natives")));
        assertThrows(IOException.class, () -> extract(root, new byte[0], hash));
        Path target = root.resolve("natives").resolve(hash).resolve(SdkLibrary.FILE);
        assertFalse(Files.exists(target));
        Files.createDirectory(target);
        assertThrows(IOException.class, () -> extract(root, SDK, hash));
        assertTrue(Files.isDirectory(target));
    }

    @Test void simultaneousColdInstallsPublishOneCompleteFile() throws Exception {
        String hash = sha256(SDK);
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(6);
        var results = new ArrayList<Future<Path>>();
        try {
            for (int i = 0; i < 6; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    return extract(root, SDK, hash);
                }));
            }
            start.countDown();
            for (var result : results) assertArrayEquals(SDK, Files.readAllBytes(result.get()));
            try (var contents = Files.list(results.get(0).get().getParent())) {
                assertEquals(1L, contents.count());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
