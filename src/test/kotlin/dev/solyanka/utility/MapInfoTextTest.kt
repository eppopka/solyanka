package dev.solyanka.utility

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapInfoTextTest {
 @Test fun `odin colors and flags follow dungeon state`() {
  val rows=MapInfoText.sections(20,DungeonScore(300,30,24,30,true),0,5,7,true,false,true,true)
  assertEquals("§7Secrets: §b20§7-§e4§7-§c30",rows[0])
  assertEquals("§7Score~: §a300",rows[1])
  assertEquals("§7Deaths: §a0",rows[2])
  assertEquals("§aM §8| §cP §8| §aB",rows[3])
  assertEquals("§7Crypts: §a5",rows[4])
  assertTrue(MapInfoText.sections(null,null,null,null,1,false,false,false,true)[1].endsWith("§e?"))
 }
}
