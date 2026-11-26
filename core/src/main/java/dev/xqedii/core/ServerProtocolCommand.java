package dev.xqedii.core;

import java.io.IOException;
import java.util.Locale;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;

final class ServerProtocolCommand extends Command {
  private final LabyViaFabricPlus addon;

  ServerProtocolCommand(LabyViaFabricPlus addon) {
    super("labyvfp");
    this.addon = addon;
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    if (arguments.length != 3) {
      displayMessage(Component.text("Usage: /labyvfp <host> <port> <1.8.9|26.3|clear|show>"));
      return true;
    }
    try {
      String host = arguments[0];
      int port = Integer.parseInt(arguments[1]);
      if (port < 1 || port > 65535) {
        throw new IllegalArgumentException("Invalid port");
      }
      String action = arguments[2].toLowerCase(Locale.ROOT);
      if ("show".equals(action)) {
        displayMessage(Component.text("Protocol: " + addon.servers().get(host, port)));
        return true;
      }
      if ("1.8".equals(action)) {
        action = "1.8.9";
      }
      MinecraftVersion version = "clear".equals(action) ? null
          : MinecraftVersion.valueOf("V" + action.replace('.', '_').toUpperCase(Locale.ROOT));
      addon.servers().set(host, port, version);
      displayMessage(Component.text(version == null ? "Server override cleared" : "Server protocol saved: " + version));
    } catch (IllegalArgumentException e) {
      displayMessage(Component.text("Invalid port or version. Use a version from the addon settings."));
    } catch (IOException e) {
      addon.warnOnce("Could not save server protocol", e);
      displayMessage(Component.text("Could not save server protocol"));
    }
    return true;
  }
}
