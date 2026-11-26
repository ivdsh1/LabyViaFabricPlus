package dev.xqedii.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ServerProtocolsSmoke {
  public static void main(String[] args) throws Exception {
    Path folder = Files.createTempDirectory("labyvfp-test");
    Path file = folder.resolve("servers.properties");
    try {
      ServerProtocols store = new ServerProtocols(file);
      store.load();
      store.set("Example.org", 25565, MinecraftVersion.V1_8_9);
      store.set("example.org", 25566, MinecraftVersion.V26_3);
      ServerProtocols reloaded = new ServerProtocols(file);
      reloaded.load();
      check(reloaded.get("EXAMPLE.ORG", 25565) == MinecraftVersion.V1_8_9);
      check(reloaded.get("example.org", 25566) == MinecraftVersion.V26_3);
      check(reloaded.get("example.org", 25567) == null);
      reloaded.set("example.org", 25565, null);
      store.load();
      check(store.get("example.org", 25565) == null);
      check(store.get("example.org", 25566) == MinecraftVersion.V26_3);
      System.out.println("Server protocol persistence passed");
    } finally {
      Files.deleteIfExists(file);
      Files.deleteIfExists(folder);
    }
  }

  private static void check(boolean condition) {
    if (!condition) {
      throw new AssertionError("Incorrect server protocol storage");
    }
  }
}
