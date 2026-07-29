package com.siberanka.interactiveholograms.api.utils.config;

import com.siberanka.interactiveholograms.api.utils.Log;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/** Preserves operator comments while appending newly introduced top-level defaults. */
public final class ConfigDefaultsMigrator {

    private static final int MAX_CONFIG_BYTES = 16 * 1024 * 1024;
    private static final String SECTION_START = "# Advanced global performance controls.";
    private static final String SECTION_END = "# Temporary packet damage numbers.";

    private ConfigDefaultsMigrator() {
    }

    public static boolean ensureExperimentalOptimizations(JavaPlugin plugin, FileConfig config) {
        if (config.contains("experimental-optimizations")) {
            return false;
        }

        Path configPath = config.getFile().toPath().toAbsolutePath().normalize();
        Path directory = configPath.getParent();
        Path temporary = directory.resolve(configPath.getFileName() + ".tmp-" + UUID.randomUUID());
        try {
            byte[] existingBytes = Files.readAllBytes(configPath);
            if (existingBytes.length > MAX_CONFIG_BYTES) {
                throw new IOException("config.yml exceeds the 16 MiB migration limit");
            }

            String defaults;
            try (InputStream input = plugin.getResource("config.yml")) {
                if (input == null) {
                    throw new IOException("bundled config.yml resource is missing");
                }
                defaults = readUtf8(input);
            }
            String section = extractExperimentalSection(defaults);
            String existing = new String(existingBytes, StandardCharsets.UTF_8);
            String separator = existing.endsWith("\n") || existing.endsWith("\r") ? "\n" : "\n\n";
            byte[] migrated = (existing + separator + section + "\n").getBytes(StandardCharsets.UTF_8);

            Path backup = directory.resolve("config.backup-" + System.currentTimeMillis() + ".yml");
            Files.copy(configPath, backup, StandardCopyOption.COPY_ATTRIBUTES);
            Files.write(temporary, migrated, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            moveAtomically(temporary, configPath);
            Log.info("Added missing experimental-optimizations defaults to config.yml; backup: %s",
                    backup.getFileName());
            return true;
        } catch (IOException exception) {
            Log.warn("Could not append experimental optimization defaults to config.yml.", exception);
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException ignored) {
                // The unique temporary file is harmless and can be removed manually.
            }
            return false;
        }
    }

    static String extractExperimentalSection(String defaults) throws IOException {
        int start = defaults.indexOf(SECTION_START);
        int end = defaults.indexOf(SECTION_END, start);
        if (start < 0 || end <= start) {
            throw new IOException("experimental optimization section markers are missing");
        }
        return defaults.substring(start, end).trim();
    }

    private static String readUtf8(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8_192];
        int read;
        while ((read = input.read(buffer)) >= 0) {
            output.write(buffer, 0, read);
            if (output.size() > MAX_CONFIG_BYTES) {
                throw new IOException("bundled config.yml exceeds the migration limit");
            }
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void moveAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ignored) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
