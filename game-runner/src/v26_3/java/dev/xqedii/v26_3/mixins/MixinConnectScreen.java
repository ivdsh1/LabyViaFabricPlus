package dev.xqedii.v26_3.mixins;

import dev.xqedii.core.LabyViaFabricPlus;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.ConnectScreen$1")
public abstract class MixinConnectScreen {
  @Shadow @Final private ServerData val$server;
  @Shadow @Final private ServerAddress val$hostAndPort;

  @Unique private Runnable labyvfp$restore;

  @Inject(method = "run", at = @At("HEAD"))
  private void labyvfp$prepare(CallbackInfo ci) {
    LabyViaFabricPlus addon = LabyViaFabricPlus.get();
    if (addon != null) {
      labyvfp$restore = addon.prepareConnection(val$hostAndPort.getHost(), val$hostAndPort.getPort(), val$server);
    }
  }
  @Inject(method = "run", at = @At("RETURN"))
  private void labyvfp$restore(CallbackInfo ci) {
    if (labyvfp$restore != null) {
      labyvfp$restore.run();
      labyvfp$restore = null;
    }
  }
}
