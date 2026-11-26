package dev.xqedii.core;

import java.lang.reflect.Method;

/**
 * Optional runtime link to the installed mod. The 4.x and 5.x entry points differ,
 * and bundling either API would introduce duplicate classes into the client.
 */
final class ViaBridge {
  private final Class<?> protocol;
  private final Object api;
  private final Method setTarget;

  ViaBridge() throws ReflectiveOperationException {
    Class<?> entry = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus");
    Method accessor;
    try {
      accessor = entry.getMethod("api");
    } catch (NoSuchMethodException ignored) {
      accessor = entry.getMethod("getImpl");
    }
    api = accessor.invoke(null);
    if (api == null) {
      throw new IllegalStateException("ViaFabricPlus is not initialized");
    }
    protocol = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion",
        true, entry.getClassLoader());
    setTarget = accessor.getReturnType().getMethod("setTargetVersion", protocol);
  }

  Object resolve(MinecraftVersion version) throws ReflectiveOperationException {
    Object target = protocol.getMethod("getProtocol", int.class)
        .invoke(null, version.getProtocolId());
    return Boolean.TRUE.equals(protocol.getMethod("isKnown").invoke(target)) ? target : null;
  }

  void setGlobal(Object target) throws ReflectiveOperationException {
    setTarget.invoke(api, target);
  }

  void setServer(Object serverData, Object target) throws ReflectiveOperationException {
    // Public 5.x API; the data is the exact instance used by ConnectScreen.
    ClassLoader loader = protocol.getClassLoader();
    Class<?> apiType = Class.forName("com.viaversion.viafabricplus.api.ViaFabricPlusAPI", true, loader);
    Class<?> translationType = Class.forName(
        "com.viaversion.viafabricplus.api.protocoltranslator.ProtocolTranslation", true, loader);
    Object translation = apiType.getMethod("protocolTranslation").invoke(api);
    Class<?> dataType = Class.forName("net.minecraft.client.multiplayer.ServerData", true,
        serverData.getClass().getClassLoader());
    translationType.getMethod("setServerVersion", dataType, protocol).invoke(translation, serverData, target);

    // ViaFabricPlus 5.1.4 deliberately ignores per-server selections made before
    // vanilla direct connect. Clear this marker only for an explicit addon override.
    Class<?> access = Class.forName(
        "com.viaversion.viafabricplus.injection.access.core.IServerData", true, loader);
    access.getMethod("viaFabricPlus$passDirectConnectScreen", boolean.class).invoke(serverData, false);
  }
}
