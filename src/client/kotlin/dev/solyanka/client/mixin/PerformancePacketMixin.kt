/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.client.mixin

import dev.solyanka.client.feature.PerformanceHud
import io.netty.channel.ChannelHandlerContext
import net.minecraft.client.Minecraft
import net.minecraft.network.Connection
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSetTimePacket
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(value=[Connection::class],priority=2000)
abstract class PerformancePacketMixin {
 @Inject(method=["channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V"],at=[At("HEAD")])
 private fun solyankaTime(ctx:ChannelHandlerContext,packet:Packet<*>,ci:CallbackInfo) {
  if(packet !is ClientboundSetTimePacket)return
  val received=System.nanoTime();val connection=this as Any as Connection;val c=Minecraft.getInstance()
  c.execute {if(connection.packetListener===c.connection && c.level!=null) PerformanceHud.observe(packet.gameTime(),received)}
 }
}
