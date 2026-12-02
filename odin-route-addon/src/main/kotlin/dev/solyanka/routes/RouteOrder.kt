package dev.solyanka.routes

object RouteOrder {
 private val numbers=Regex("(?<!\\d)(\\d+(?:\\s*/\\s*\\d+)*)(?!\\d)")
 fun numbers(title:String):List<Int> = numbers.find(title)?.groupValues?.get(1)?.split('/')?.mapNotNull {it.trim().toIntOrNull()?.takeIf {n->n in 1..10000}}?.distinct()?.take(32) ?: emptyList()
 fun advance(current:Int,steps:List<Int>,near:Set<Int>):Int {
  if(steps.isEmpty())return -1
  val safe=current.coerceIn(-1,steps.lastIndex)
  if(safe<0)return steps.indices.firstOrNull {steps[it] in near} ?: -1
  if(safe<steps.lastIndex && steps[safe+1] in near && steps[safe+1]!=steps[safe])return safe+1
  return safe
 }
}
