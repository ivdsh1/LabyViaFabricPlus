package dev.xqedii.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Properties;

final class ServerProtocols {
  private final Path file;
  private Properties entries = new Properties();

  ServerProtocols(Path file) {
    this.file = file;
  }

  synchronized void load() throws IOException {
    if (Files.exists(file)) {
      Properties loaded = new Properties();
      try (InputStream input = Files.newInputStream(file)) {
        loaded.load(input);
      }
      entries = loaded;
    }
  }

  synchronized MinecraftVersion get(String host, int port) {
    String value = entries.getProperty(key(host, port));
    try {
      return value == null ? null : MinecraftVersion.valueOf(value);
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }

  synchronized void set(String host, int port, MinecraftVersion version) throws IOException {
    Properties updated = new Properties();
    updated.putAll(entries);
    if (version == null) {
      updated.remove(key(host, port));
    } else {
      updated.setProperty(key(host, port), version.name());
    }
    Files.createDirectories(file.getParent());
    Path temporary = Files.createTempFile(file.getParent(), "servers-", ".tmp");
    try {
      try (OutputStream output = Files.newOutputStream(temporary)) {
        updated.store(output, "LabyViaFabricPlus server protocols");
      }
      try {
        Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException ignored) {
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
      }
      entries = updated;
    } finally {
      Files.deleteIfExists(temporary);
    }
  }

  private static String key(String host, int port) {
    return host.toLowerCase(Locale.ROOT) + ":" + port;
  }
}
