/* SPDX-License-Identifier: GPL-3.0-only */
package dev.solyanka.utility

data class PerformanceSettings(val hud:HudSpec=HudSpec(x=12,y=12),val showFps:Boolean=true,val showPing:Boolean=true,val showTps:Boolean=true,
 val nameColor:Int=0xff3296dc.toInt(),val valueColor:Int=-1,val direction:String="horizontal",val metricColors:Boolean=false) {
 fun validate() {hud.validate();require(direction in listOf("horizontal","vertical"))}
}

class ServerPingEstimator {
 private var pending:Long?=null
 private var lastSample:Long?=null
 private val samples=ArrayDeque<Long>()
 fun reset() {pending=null;lastSample=null;samples.clear()}
 fun request(now:Long):Long? {
  if(pending?.let {now-it in 0..9999}==true) return null
  pending=now;return now
 }
 fun response(sent:Long,now:Long) {
  if(pending!=sent) return
  pending=null;val elapsed=now-sent
  if(elapsed !in 0..9999) return
  samples.addLast(elapsed);while(samples.size>20)samples.removeFirst();lastSample=now
 }
 fun value(now:Long):Long? = if(lastSample?.let {now-it in 0..10000}==true && samples.isNotEmpty()) samples.sum()/samples.size else null
}

/** Estimate server tick rate from elapsed monotonic time and world-game-time updates. */
class ServerTpsEstimator(private val maxSamples:Int=10,private val staleNanos:Long=5_000_000_000L) {
 private data class Sample(val ticks:Long,val nanos:Long)
 private val samples=ArrayDeque<Sample>()
 private var lastTime:Long?=null
 private var lastTicks:Long?=null
 private var cadenceMode:Boolean?=null
 var usingPacketCadence=false;private set
 var updates=0L;private set
 fun reset() {samples.clear();lastTime=null;lastTicks=null;cadenceMode=null;usingPacketCadence=false;updates=0}
 /** Some proxies freeze/rewind gameTime. Their normal time-update cadence is once per 20 ticks.
  * This opt-in fallback is a packet-cadence ESTIMATE, never a client tick counter or hard-coded TPS. */
 fun observe(ticks:Long,now:Long,cadenceFallback:Boolean=false) {
  val previousTime=lastTime;val previousTicks=lastTicks
  lastTime=now;lastTicks=ticks;updates++
  if(previousTime==null || previousTicks==null) return
  val elapsed=now-previousTime;val advance=ticks-previousTicks
  if(elapsed<=0 || elapsed>30_000_000_000L || (advance<0 && !cadenceFallback)) {samples.clear();cadenceMode=null;return}
  val cadence=cadenceFallback && advance<=0
  if(cadenceMode!=cadence)samples.clear()
  cadenceMode=cadence;usingPacketCadence=cadence
  samples.addLast(Sample(if(cadence)20L else advance,elapsed))
  while(samples.size>maxSamples.coerceAtLeast(1)) samples.removeFirst()
 }
 fun value(now:Long):Double? {
  val last=lastTime ?: return null
  if(now<last || now-last>staleNanos || samples.isEmpty()) return null
  val nanos=samples.sumOf {it.nanos};if(nanos<=0) return null
  return (samples.sumOf {it.ticks}.toDouble()*1_000_000_000.0/nanos).coerceIn(0.0,20.0)
 }
}

object PerformanceText {
 const val GOOD=0x80e0b0;const val WARN=0xf2c66d;const val BAD=0xf3acac
 /** Unknown and local measurements retain the user's configured text color. */
 fun metricColor(segment:String):Int? {
  val value=segment.substringAfter(": ","").substringBefore(' ').toDoubleOrNull() ?: return null
  return when {
   segment.startsWith("FPS:")->if(value>=60) GOOD else if(value>=30) WARN else BAD
   segment.startsWith("Ping:")->if(value<=80) GOOD else if(value<=150) WARN else BAD
   segment.startsWith("TPS:")->if(value>=18) GOOD else if(value>=15) WARN else BAD
   else->null
  }
 }
 fun format(s:PerformanceSettings,fps:Int,ping:String,tps:Double?):String = buildList {
  if(s.showFps) add("FPS: $fps")
  if(s.showPing) add("Ping: $ping")
  if(s.showTps) add("TPS: "+(tps?.takeIf {it.isFinite()}?.coerceIn(0.0,20.0)?.let {String.format(java.util.Locale.ROOT,"%.1f",it)} ?: "—"))
 }.joinToString(" | ")
}
