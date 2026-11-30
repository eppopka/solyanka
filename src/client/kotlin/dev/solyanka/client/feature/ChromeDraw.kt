/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.client.feature

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier
import kotlin.math.*

/** Smooth alpha masks drawn through Minecraft's deferred GUI pipeline. */
object ChromeDraw {
 private const val SCALE=4
 private val masks=mutableMapOf<Pair<Int,Boolean>,Identifier>()
 private fun mask(radius:Int,border:Boolean):Identifier = masks.getOrPut(radius to border) {
  val side=(radius*2+1)*SCALE
  val img=NativeImage(side,side,false)
  val half=side/2.0;val r=radius*SCALE.toDouble()
  for(y in 0 until side) for(x in 0 until side) {
   val dx=abs(x+.5-half)-(half-r);val dy=abs(y+.5-half)-(half-r)
   val distance=hypot(dx.coerceAtLeast(0.0),dy.coerceAtLeast(0.0))+min(max(dx,dy),0.0)-r
   val alpha=dev.solyanka.gfx.ChromeCoverage.alpha(distance,SCALE,border)
   img.setPixel(x,y,(alpha shl 24) or 0xffffff)
  }
  val id=Identifier.fromNamespaceAndPath("solyanka","generated/chrome_${radius}_${if(border) "border" else "fill"}")
  val texture=try {DynamicTexture({"solyanka smooth chrome"},img)} catch(e:Exception) {img.close();throw e}
  try {Minecraft.getInstance().textureManager.register(id,texture)} catch(e:Exception) {texture.close();throw e}
  id
 }
 private fun shape(g:GuiGraphicsExtractor,x:Int,y:Int,w:Int,h:Int,color:Int,radius:Int,border:Boolean) {
  if(w<=0 || h<=0 || color ushr 24==0) return
  // shortcut: radii above 64 use 64, upgrade if larger curved panels are needed.
  val r=radius.coerceIn(0,minOf(w,h)/2).coerceAtMost(64)
  if(r==0) {if(border && w>1 && h>1) {g.fill(x,y,x+w,y+1,color);g.fill(x,y+h-1,x+w,y+h,color);if(h>2) {g.fill(x,y+1,x+1,y+h-1,color);g.fill(x+w-1,y+1,x+w,y+h-1,color)}} else g.fill(x,y,x+w,y+h,color);return}
  val id=mask(r,border);val side=(2*r+1)*SCALE
  val widths=intArrayOf(r,w-2*r,r);val heights=intArrayOf(r,h-2*r,r)
  val us=intArrayOf(0,r*SCALE,(r+1)*SCALE);val vs=us
  val source=intArrayOf(r*SCALE,SCALE,r*SCALE)
  var py=y
  for(row in 0..2) {var px=x
   for(col in 0..2) {val dw=widths[col];val dh=heights[row]
    if(dw>0 && dh>0) g.blit(RenderPipelines.GUI_TEXTURED,id,px,py,us[col].toFloat(),vs[row].toFloat(),dw,dh,source[col],source[row],side,side,color)
    px+=dw
   };py+=heights[row]
  }
 }
 fun outline(g:GuiGraphicsExtractor,x:Int,y:Int,w:Int,h:Int,color:Int,radius:Int=5)=shape(g,x,y,w,h,color,radius,true)
 fun panel(g:GuiGraphicsExtractor,x:Int,y:Int,w:Int,h:Int,fill:Int,border:Int,radius:Int=5) {
  shape(g,x,y,w,h,fill,radius,false);shape(g,x,y,w,h,border,radius,true)
 }
 fun gradientPanel(g:GuiGraphicsExtractor,x:Int,y:Int,w:Int,h:Int,top:Int,bottom:Int,border:Int,radius:Int=5) {
  panel(g,x,y,w,h,dev.solyanka.gfx.ToggleAnimation.mix(top,bottom,.5),border,radius)
 }
}
