package dev.solyanka.routes

import com.odtheking.odin.events.RenderExtractEvent
import com.odtheking.odin.events.core.EventBus
import com.odtheking.odin.events.core.on
import com.odtheking.odin.utils.Colors
import com.odtheking.odin.utils.render.drawLine
import com.odtheking.odin.utils.skyblock.dungeon.DungeonUtils
import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.Minecraft
import net.minecraft.world.phys.Vec3

object OdinRoutes:ClientModInitializer {
 private var room:Any?=null
 private var signature:List<Pair<Int,Vec3>> = emptyList()
 private var cursor=-1
 override fun onInitializeClient() {
  on<RenderExtractEvent> {
   val current=DungeonUtils.currentRoom
   val player=Minecraft.getInstance().player
   if(!DungeonUtils.inClear || current==null || player==null) {room=null;signature=emptyList();cursor=-1;return@on}
   val points=current.waypoints.flatMap {w->
    val pos=Vec3.atCenterOf(w.blockPos)
    RouteOrder.numbers(w.title.orEmpty()).map {it to pos}
   }.sortedWith(compareBy<Pair<Int,Vec3>> {it.first}.thenBy {it.second.x}.thenBy {it.second.y}.thenBy {it.second.z})
   if(room!==current || points!=signature) {room=current;signature=points;cursor=-1}
   if(points.size<2)return@on
   val steps=points.indices.toList()
   val near=steps.filter {points[it].second.distanceToSqr(player.position())<=4.0}.toSet()
   cursor=RouteOrder.advance(cursor,steps,near)
   points.drop(cursor.coerceAtLeast(0)).zipWithNext().forEach {(a,b)->drawLine(listOf(a.second,b.second),Colors.MINECRAFT_AQUA,false,3f)}
  }
  EventBus.subscribe(this)
 }
}
