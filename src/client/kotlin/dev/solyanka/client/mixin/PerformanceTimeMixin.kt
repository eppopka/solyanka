/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.client.mixin

import dev.solyanka.client.feature.PerformanceHud
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(ClientPacketListener::class)
abstract class PerformanceTimeMixin {
 @Inject(method=["handlePongResponse"],at=[At("TAIL")])
 private fun solyankaPong(packet:net.minecraft.network.protocol.ping.ClientboundPongResponsePacket,ci:CallbackInfo) {
  val received=net.minecraft.util.Util.getMillis();val c=Minecraft.getInstance()
  c.execute {if(c.connection===(this as Any)) PerformanceHud.pong(packet.time(),received)}
 }
}
