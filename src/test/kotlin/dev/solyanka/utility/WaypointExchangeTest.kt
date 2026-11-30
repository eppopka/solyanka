package dev.solyanka.utility

import kotlin.test.*
import com.google.gson.JsonParser
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.io.ByteArrayInputStream

class WaypointExchangeTest {
 private val area="@skyblock:Crystal Hollows"
 private val points=listOf(Waypoint(GridPos(12,70,-8),0xff00ff00.toInt(),title="1"),Waypoint(GridPos(-3,71,20),0xff00ff00.toInt(),title="2"))
 @Test fun `skyhanni routes round trip and retain order`() {
  val share=WaypointExchange.export(mapOf(area to points),area,"SkyHanni","")
  val first=JsonParser.parseString(share).asJsonObject["waypoints"].asJsonArray[0].asJsonObject
  assertEquals("1",first["options"].asJsonObject["name"].asString)
  assertEquals(points,WaypointExchange.import(share,area)[area])
  assertEquals(points,WaypointExchange.import(JsonParser.parseString(share).asJsonObject["waypoints"].toString(),area)[area])
  assertFails {WaypointExchange.import(share,null)}
 }
 @Test fun `skyblocker v1 has real wire fields and round trips`() {
  val share=WaypointExchange.export(mapOf(area to points),area,"Skyblocker","crystal_hollows")
  val json=GZIPInputStream(ByteArrayInputStream(Base64.getDecoder().decode(share.removePrefix("[Skyblocker-Waypoint-Data-V1]")))).bufferedReader().use {it.readText()}
  val group=JsonParser.parseString(json).asJsonArray[0].asJsonObject
  assertEquals("crystal_hollows",group["island"].asString)
  assertEquals(3,group["waypoints"].asJsonArray[0].asJsonObject["pos"].asJsonArray.size())
  assertEquals(points,WaypointExchange.import(share,area)[area])
  assertFails {WaypointExchange.export(mapOf(area to points),area,"Skyblocker","wrong_island")}
 }
 @Test fun `invalid or out of area data is rejected`() {
  assertFails {WaypointExchange.import("{\"waypoints\":[{\"x\":999999,\"y\":0,\"z\":0}]}",area)}
  assertFails {WaypointExchange.export(mapOf("Some room" to points),area,"SkyHanni","")}
 }
}
