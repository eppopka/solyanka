/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.gfx

object ChromeCoverage {
 fun alpha(distance:Double,scale:Int,border:Boolean):Int {
  val outer=(.5-distance/scale).coerceIn(0.0,1.0)
  val inner=(.5-(distance+scale)/scale).coerceIn(0.0,1.0)
  return ((if(border) (outer-inner).coerceAtLeast(0.0) else outer)*255).toInt()
 }
}
