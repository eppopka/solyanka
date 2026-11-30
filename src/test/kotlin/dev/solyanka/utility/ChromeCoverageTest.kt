package dev.solyanka.utility

import dev.solyanka.gfx.ChromeCoverage
import kotlin.test.*

class ChromeCoverageTest {
 @Test fun `edge has partial coverage and border keeps interior transparent`() {
  assertEquals(0,ChromeCoverage.alpha(4.0,4,false))
  assertTrue(ChromeCoverage.alpha(0.0,4,false) in 1..254)
  assertEquals(255,ChromeCoverage.alpha(-8.0,4,false))
  assertEquals(0,ChromeCoverage.alpha(-8.0,4,true))
  assertTrue(ChromeCoverage.alpha(-2.0,4,true)>0)
 }
}
