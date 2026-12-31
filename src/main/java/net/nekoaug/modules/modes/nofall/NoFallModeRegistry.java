package net.nekoaug.modules.modes.nofall;

import java.util.ArrayList;
import java.util.List;
import net.nekoaug.modules.player.NoFall;

public final class NoFallModeRegistry {
   public static final String[] MODE_NAMES = new String[]{
      "SpoofGround",
      "AlwaysSpoof",
      "Damage",
      "MotionFlag",
      "Phase",
      "Packet",
      "Packet1",
      "Packet2",
      "CubeCraft",
      "Cancel",
      "Hypixel",
      "HypixelFlag",
      "HypixelTimer",
      "Spartan",
      "VulcanFast288",
      "Polar",
      "Sentinel",
      "Intave",
      "Grim2371",
      "Matrix6.2.X",
      "Matrix6.2.X-Packet",
      "Matrix6.6.3",
      "MatrixCollide",
      "MatrixNew",
      "LatestVulcan",
      "OldVulcan",
      "AAC",
      "AAC3.3.11",
      "AAC4.4.X-Flag",
      "AAC5.0.14",
      "AAC5.0.4",
      "AACv4",
      "LAAC",
      "HypixelBlink",
      "Blink",
      "MLG"
   };

   private NoFallModeRegistry() {
   }

   public static List<NoFallMode> createAll(NoFall noFall) {
      List<NoFallMode> list = new ArrayList<>();
      list.add(new GroundSpoofNoFallMode("SpoofGround", noFall, true, null));
      list.add(new GroundSpoofNoFallMode("AlwaysSpoof", noFall, true, null));
      list.add(new GroundSpoofNoFallMode("Damage", noFall, true, 3.5F));
      list.add(new MotionFlagNoFallMode(noFall));
      list.add(new PhaseNoFallMode(noFall));
      list.add(new PacketNoFallMode(noFall));
      list.add(new IntervalGroundSpoofNoFallMode("Packet1", noFall, 3.0));
      list.add(new IntervalGroundSpoofNoFallMode("Packet2", noFall, 2.0));
      list.add(new CubeCraftNoFallMode(noFall));
      list.add(new CancelNoFallMode(noFall));
      list.add(new HypixelNoFallMode(noFall));
      list.add(new HypixelFlagNoFallMode(noFall));
      list.add(new HypixelTimerNoFallMode(noFall));
      list.add(new SpartanNoFallMode(noFall));
      list.add(new VulcanFast288NoFallMode(noFall));
      list.add(new PolarNoFallMode(noFall));
      list.add(new SentinelNoFallMode(noFall));
      list.add(new IntaveNoFallMode(noFall));
      list.add(new Grim2371NoFallMode(noFall));
      list.add(new Matrix62xNoFallMode(noFall));
      list.add(new Matrix62xPacketNoFallMode(noFall));
      list.add(new Matrix663NoFallMode(noFall));
      list.add(new MatrixCollideNoFallMode(noFall));
      list.add(new MatrixNewNoFallMode(noFall));
      list.add(new LatestVulcanNoFallMode(noFall));
      list.add(new OldVulcanNoFallMode(noFall));
      list.add(new AACNoFallMode(noFall));
      list.add(new AAC3311NoFallMode(noFall));
      list.add(new AAC44XFlagNoFallMode(noFall));
      list.add(new AAC5014NoFallMode(noFall));
      list.add(new AAC504NoFallMode(noFall));
      list.add(new AACv4NoFallMode(noFall));
      list.add(new LAACNoFallMode(noFall));
      list.add(new HypixelBlinkNoFallMode(noFall));
      list.add(new BlinkNoFallMode(noFall));
      list.add(new MLGNoFallMode(noFall));
      return list;
   }
}
