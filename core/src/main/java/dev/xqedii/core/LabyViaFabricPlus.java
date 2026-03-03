package dev.xqedii.core;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class LabyViaFabricPlus extends LabyAddon<Configuration> {

  private static LabyViaFabricPlus instance;

  public LabyViaFabricPlus() {
    instance = this;
  }

  public static LabyViaFabricPlus get() {
    return instance;
  }

  @Override
  protected void enable() {
    this.registerSettingCategory();

    this.configuration().version().addChangeListener(version -> {
      if (!this.configuration().enabled().get()) return;

      ProtocolVersion proto = ProtocolVersion.getProtocol(version.getProtocolId());
      if (proto != null && proto.isKnown()) {
        ViaFabricPlus.getImpl().setTargetVersion(proto);
      } else {
        this.logger().error("Protocol ID " + version.getProtocolId() + " is unknown to ViaVersion!");
      }
    });

    this.logger().info("");
    this.logger().info("  _          _         __     ___       _____     _          _      ____  _           ");
    this.logger().info(" | |    __ _| |__  _   \\ \\   / (_) __ _|  ___|_ _| |__  _ __(_) ___|  _ \\| |_   _ ___ ");
    this.logger().info(" | |   / _` | '_ \\| | | \\ \\ / /| |/ _` | |_ / _` | '_ \\| '__| |/ __| |_) | | | | / __|");
    this.logger().info(" | |__| (_| | |_) | |_| |\\ V / | | (_| |  _| (_| | |_) | |  | | (__|  __/| | |_| \\__ \\");
    this.logger().info(" |_____\\__,_|_.__/ \\__, | \\_/  |_|\\__,_|_|  \\__,_|_.__/|_|  |_|\\___|_|   |_|\\__,_|___/");
    this.logger().info("                   |___/                                                              ");
    this.logger().info("");
    this.logger().info("The addon has been successfully launched!");
    this.logger().info("");
    this.logger().info("Download ViaFabricPlus: https://github.com/ViaVersion/ViaFabricPlus");
    this.logger().info("");
    this.logger().info("Author: Xqedii");
    this.logger().info("Contact: https://xqedii.dev");
    this.logger().info("");
  }

  @Override
  protected Class<Configuration> configurationClass() {
    return Configuration.class;
  }
}