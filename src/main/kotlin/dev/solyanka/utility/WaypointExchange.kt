/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.utility

import com.google.gson.*
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.math.roundToInt

/** Clipboard formats for world coordinates. External routes are bound to the current area. */
object WaypointExchange {
 private const val PREFIX="[Skyblocker-Waypoint-Data-V1]"
 private val islands=setOf("dynamic","garden","hub","farming_1","foraging_1","combat_1","combat_2","combat_3","crimson_isle","mining_1","mining_2","mining_3","fishing_1","dungeon_hub","winter","rift","dark_auction","crystal_hollows","dungeon","kuudra","mineshaft","foraging_2","foraging_3","safari","lotus_atoll")
 private val gson=Gson()
 private fun json(text:String):JsonElement {
  require(text.length<=WaypointCodec.LIMIT) {"Clipboard is too large"}
  val decoded=if(text.startsWith(PREFIX)) {
   val bytes=Base64.getDecoder().decode(text.removePrefix(PREFIX))
   GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readNBytes(WaypointCodec.LIMIT+1).also { data->require(data.size<=WaypointCodec.LIMIT) {"Expanded route is too large"} }.toString(Charsets.UTF_8) }
  } else text
  return JsonParser.parseString(decoded)
 }
 fun import(text:String,area:String?):WayPack {
  val input=text.trim()
  if(!input.startsWith(PREFIX) && !input.startsWith("[") && !input.startsWith("{\"waypoints\"") && !input.matches(Regex("(?s)^\\{\\s*\"waypoints\"\\s*:.*"))) return WaypointCodec.decode(input)
  val key=area ?: error("Enter the target SkyBlock area before importing a world route")
  val root=json(input);val skyblocker=input.startsWith(PREFIX)
  val points=if(skyblocker) {
   require(root.isJsonArray && root.asJsonArray.size()<=512)
   val groups=root.asJsonArray.map {it.asJsonObject}
   require(groups.map {it["island"].asString}.distinct().size<=1) {"Import one Skyblocker island at a time"}
   require(groups.size<=1) {"Import one Skyblocker group at a time"}
   groups.flatMap {group->group["waypoints"].asJsonArray.map {it to (group["renderThroughWalls"]?.asBoolean ?: true)}}
  } else {
   val array=if(root.isJsonArray) root.asJsonArray else root.asJsonObject["waypoints"].asJsonArray
   array.map {it to true}
  }
  require(points.size<=2000) {"Too many waypoints"}
  val ways=points.mapIndexed {index,(element,throughWalls)->
   val o=element.asJsonObject
   fun integer(v:JsonElement)=v.asBigDecimal.intValueExact()
   val p=if(skyblocker) {val pos=o["pos"].asJsonArray;require(pos.size()==3);GridPos(integer(pos[0]),integer(pos[1]),integer(pos[2]))} else GridPos(integer(o["x"]),integer(o["y"]),integer(o["z"]))
   val original=if(skyblocker) {val n=o["name"];if(n.isJsonPrimitive) n.asString else n.asJsonObject["text"]?.asString ?: error("Unsupported waypoint name component")} else o["options"]?.asJsonObject?.get("name")?.asString ?: (index+1).toString()
   val ordered=skyblocker && (root.asJsonArray[0].asJsonObject["ordered"]?.asBoolean ?: false)
   val name=if(ordered && original!=(index+1).toString()) "${index+1} $original" else original
   require(name.length<=128 && name.none {it=='\n' || it=='\r'})
   if(skyblocker) require(o["shouldRender"]?.asBoolean==true) {"Enable all Skyblocker waypoints before exporting them"}
   val rgb=if(skyblocker) {val c=o["colorComponents"].asJsonArray;require(c.size()==3);c.map {it.asDouble}} else listOf(o["r"]?.asDouble ?: 0.0,o["g"]?.asDouble ?: 1.0,o["b"]?.asDouble ?: 0.0)
   require(rgb.all {it.isFinite() && it in 0.0..1.0})
   val alpha=if(skyblocker) o["alpha"].asDouble else 1.0;require(alpha.isFinite() && alpha in 0.0..1.0)
   val color=((alpha*255).roundToInt() shl 24) or ((rgb[0]*255).roundToInt() shl 16) or ((rgb[1]*255).roundToInt() shl 8) or (rgb[2]*255).roundToInt()
   Waypoint(p,color,depth=!throughWalls,title=name)
  }
  return WaypointCodec.decode(WaypointCodec.encode(mapOf(key to ways)))
 }
 fun export(pack:WayPack,area:String?,format:String,island:String):String {
  if(format=="Odin") return WaypointCodec.encode(pack,true)
  val key=area ?: error("Enter the SkyBlock area to export a world route")
  val points=pack[key]?.takeIf {it.isNotEmpty()} ?: error("This pack has no waypoints in the current area")
  val array=JsonArray()
  points.forEachIndexed {i,w->
   val o=JsonObject();val p=w.blockPos
   if(format=="Skyblocker") {
    o.add("pos",JsonArray().apply {add(p.x);add(p.y);add(p.z)})
    o.addProperty("name",w.title.ifBlank {"${i+1}"})
    o.add("colorComponents",JsonArray().apply {add((w.color ushr 16 and 255)/255.0);add((w.color ushr 8 and 255)/255.0);add((w.color and 255)/255.0)})
    o.addProperty("alpha",(w.color ushr 24)/255.0);o.addProperty("shouldRender",true)
   } else {
    o.addProperty("x",p.x);o.addProperty("y",p.y);o.addProperty("z",p.z)
    o.addProperty("r",(w.color ushr 16 and 255)/255.0);o.addProperty("g",(w.color ushr 8 and 255)/255.0);o.addProperty("b",(w.color and 255)/255.0)
    o.add("options",JsonObject().apply {addProperty("name",(i+1).toString())})
   }
   array.add(o)
  }
  if(format=="SkyHanni") return gson.toJson(JsonObject().apply {add("waypoints",array)})
  require(format=="Skyblocker");require(island in islands) {"Enter a valid Skyblocker island ID, e.g. crystal_hollows or mining_3"}
  val group=JsonObject().apply {addProperty("name","Solyanka");addProperty("island",island);add("waypoints",array);addProperty("ordered",true);addProperty("renderThroughWalls",true)}
  val bytes=gson.toJson(JsonArray().apply {add(group)}).toByteArray(Charsets.UTF_8)
  val out=ByteArrayOutputStream();GZIPOutputStream(out).use {it.write(bytes)}
  return PREFIX+Base64.getEncoder().encodeToString(out.toByteArray())
 }
}
