package com.cb2txt;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;

/** Выделенная область каждого игрока: две точки. */
public final class Selection {
   private static final Map<UUID, BlockPos> FIRST = new HashMap<>();
   private static final Map<UUID, BlockPos> SECOND = new HashMap<>();

   private Selection() {
   }

   public static void setFirst(UUID player, BlockPos pos) {
      FIRST.put(player, pos.immutable());
   }

   public static void setSecond(UUID player, BlockPos pos) {
      SECOND.put(player, pos.immutable());
   }

   public static boolean isReady(UUID player) {
      return FIRST.containsKey(player) && SECOND.containsKey(player);
   }

   public static BlockPos min(UUID player) {
      return low(FIRST.get(player), SECOND.get(player));
   }

   public static BlockPos max(UUID player) {
      return high(FIRST.get(player), SECOND.get(player));
   }

   private static BlockPos low(BlockPos a, BlockPos b) {
      return new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
   }

   private static BlockPos high(BlockPos a, BlockPos b) {
      return new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
   }

   public static long volume(UUID player) {
      if (!isReady(player)) {
         return 0;
      }
      BlockPos min = min(player);
      BlockPos max = max(player);
      return (long) (max.getX() - min.getX() + 1) * (max.getY() - min.getY() + 1) * (max.getZ() - min.getZ() + 1);
   }
}
