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

  ServerSelection setServer(Object serverData, Object target) throws ReflectiveOperationException {
    // Public 5.x API; the data is the exact instance used by ConnectScreen.
    ClassLoader loader = protocol.getClassLoader();
    Class<?> apiType = Class.forName("com.viaversion.viafabricplus.api.ViaFabricPlusAPI", true, loader);
    Class<?> translationType = Class.forName(
        "com.viaversion.viafabricplus.api.protocoltranslator.ProtocolTranslation", true, loader);
    Object translation = apiType.getMethod("protocolTranslation").invoke(api);
    Class<?> dataType = Class.forName("net.minecraft.client.multiplayer.ServerData", true,
        serverData.getClass().getClassLoader());
    Method getVersion = translationType.getMethod("serverVersion", dataType);
    Method setVersion = translationType.getMethod("setServerVersion", dataType, protocol);

    // ViaFabricPlus 5.1.4 deliberately ignores per-server selections made before
    // vanilla direct connect. Clear this marker only for an explicit addon override.
    Class<?> access = Class.forName(
        "com.viaversion.viafabricplus.injection.access.core.IServerData", true, loader);
    Method wasDirect = access.getMethod("viaFabricPlus$passedDirectConnectScreen");
    Method markDirect = access.getMethod("viaFabricPlus$passDirectConnectScreen", boolean.class);
    Object previousVersion = getVersion.invoke(translation, serverData);
    boolean previousDirect = Boolean.TRUE.equals(wasDirect.invoke(serverData));
    setVersion.invoke(translation, serverData, target);
    try {
      markDirect.invoke(serverData, false);
    } catch (ReflectiveOperationException | RuntimeException e) {
      setVersion.invoke(translation, serverData, previousVersion);
      throw e;
    }
    return () -> {
      if (getVersion.invoke(translation, serverData) == target) {
        setVersion.invoke(translation, serverData, previousVersion);
        markDirect.invoke(serverData, previousDirect);
      }
    };
  }
  @FunctionalInterface
  interface ServerSelection {
    void restore() throws ReflectiveOperationException;
  }
}
