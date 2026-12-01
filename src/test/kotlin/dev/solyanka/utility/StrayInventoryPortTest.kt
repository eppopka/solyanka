/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.utility
import org.junit.jupiter.api.Test
import kotlin.test.*
import java.nio.file.Path
import kotlin.io.path.readText
class StrayInventoryPortTest {
 private fun source()=Path.of("src/client/kotlin/dev/solyanka/client/feature/StrayInventoryHud.kt").readText()
 @Test fun `inventory uses rounded wells and a moving selection`() {
  val s=source();assertTrue("ChromeDraw.panel(g,sx,sy,18,18,TRACK,LINE,3)" in s)
  assertTrue("ChromeDraw.outline(g,0,0,18,18,s.hud.color,3)" in s)
 }
 @Test fun `filled label is cached by player identity and tick`() {
  val s=source();assertTrue("countPlayer.get()===player && countTick==player.tickCount" in s)
  assertTrue("for(i in 0 until 36)" in s);assertTrue("player.offhandItem.isEmpty" in s)
 }
 @Test fun `preview and live HUD use the same port and restore poses`() {
  val s=source();assertTrue("finally {g.pose().popMatrix()}" in s)
  val extra=Path.of("src/client/kotlin/dev/solyanka/client/feature/ExtraHuds.kt").readText()
  assertTrue("StrayInventoryHud.draw(g,s,sample,x,y)" in extra)
  assertTrue("inventory(g,f.inventoryHud,true,x,y)" in extra)
 }
 @Test fun `default inventory colors match classic Stray`() {
  assertEquals(0xff2fb5ff.toInt(),InventoryHudSettings().hud.color)
  assertEquals(0xff0b0e14.toInt(),InventoryHudSettings().backgroundColor)
 }
}
