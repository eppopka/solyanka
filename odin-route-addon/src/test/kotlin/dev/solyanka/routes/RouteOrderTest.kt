package dev.solyanka.routes
import kotlin.test.*
class RouteOrderTest {
 @Test fun `numbers and progression`() {
  assertEquals(listOf(2,4),RouteOrder.numbers("2 / 4 chest"))
  assertEquals(emptyList(),RouteOrder.numbers("chest"))
  assertEquals(0,RouteOrder.advance(-1,listOf(0,1,2),setOf(0)))
  assertEquals(0,RouteOrder.advance(0,listOf(0,1,2),setOf(2)))
  assertEquals(1,RouteOrder.advance(0,listOf(0,1,2),setOf(1)))
 }
}
