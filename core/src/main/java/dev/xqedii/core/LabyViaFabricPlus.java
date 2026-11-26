package dev.xqedii.core;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.labymod.api.Constants;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.network.server.ServerLoginEvent;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class LabyViaFabricPlus extends LabyAddon<Configuration> {
  private static LabyViaFabricPlus instance;
  private final Set<String> warnings = new HashSet<>();
  private ServerProtocols servers;

  public LabyViaFabricPlus() {
    instance = this;
  }

  public static LabyViaFabricPlus get() {
    return instance;
  }

  @Override
  protected void enable() {
    servers = new ServerProtocols(Constants.Files.CONFIGS.resolve("xqedii").resolve("servers.properties"));
    try {
      servers.load();
    } catch (IOException e) {
      warnOnce("Could not load server protocols", e);
    }
    registerSettingCategory();
    registerListener(this);
    registerCommand(new ServerProtocolCommand(this));
    logger().info("LabyViaFabricPlus enabled (original author: Xqedii)");
  }

  @Subscribe
  public void onServerLogin(ServerLoginEvent event) {
    // Earlier clients retain the global selector; 26.3 also receives the exact
    // ServerData hook before ViaFabricPlus chooses the connection protocol.
    applyGlobal();
  }

  public Runnable prepareConnection(String host, int port, Object serverData) {
    if (servers == null || !configuration().enabled().get()) {
      return () -> {};
    }
    applyGlobal();
    MinecraftVersion selected = servers.get(host, port);
    if (selected == null) {
      return () -> {};
    }
    try {
      ViaBridge bridge = new ViaBridge();
      Object target = bridge.resolve(selected);
      if (target == null) {
        warnOnce("Unknown protocol: " + selected, null);
        return () -> {};
      }
      ViaBridge.ServerSelection selection = bridge.setServer(serverData, target);
      logger().info("Selected per-server protocol " + selected + " for " + host + ":" + port);
      return () -> {
        try {
          selection.restore();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
          warnOnce("Could not restore ViaFabricPlus server selection", e);
        }
      };
    } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
      warnOnce("ViaFabricPlus per-server integration unavailable", e);
      return () -> {};
    }
  }

  private void applyGlobal() {
    MinecraftVersion selected = configuration().version().get();
    if (!configuration().enabled().get() || selected == MinecraftVersion.VIAFABRICPLUS) {
      return;
    }
    try {
      ViaBridge bridge = new ViaBridge();
      Object target = bridge.resolve(selected);
      if (target == null) {
        warnOnce("Unknown protocol: " + selected, null);
        return;
      }
      bridge.setGlobal(target);
    } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
      warnOnce("ViaFabricPlus global integration unavailable", e);
    }
  }

  synchronized void warnOnce(String message, Throwable error) {
    if (warnings.add(message)) {
      logger().warn(message + (error == null ? "" : ": " + error));
    }
  }

  ServerProtocols servers() {
    return servers;
  }

  @Override
  protected Class<Configuration> configurationClass() {
    return Configuration.class;
  }
}
