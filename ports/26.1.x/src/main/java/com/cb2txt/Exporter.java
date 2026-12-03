package com.cb2txt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

/** Сканирует область и выгружает командные блоки в отдельные txt внутри новой папки. */
public final class Exporter {
   private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
   public static final String ROOT = "cb2txt";

   public record Found(BlockPos pos, String command) {
   }

   /** folder == null означает, что командных блоков не нашлось и ничего не записано. */
   public record Result(Path folder, int count, BlockPos min, BlockPos max) {
   }

   private Exporter() {
   }

   public static Path root(Path gameDir) {
      return gameDir.resolve(ROOT);
   }

   public static Result export(Path gameDir, ServerLevel level, BlockPos min, BlockPos max, String label) throws IOException {
      List<Found> blocks = scan(level, min, max);
      if (blocks.isEmpty()) {
         return new Result(null, 0, min, max);
      }
      Path folder = newFolder(gameDir, label);
      Files.createDirectories(folder);
      int index = 0;
      for (Found block : blocks) {
         index++;
         String file = String.format("%03d_%d_%d_%d.txt", index, block.pos().getX(), block.pos().getY(), block.pos().getZ());
         Files.writeString(folder.resolve(file), block.command() + System.lineSeparator(), StandardCharsets.UTF_8);
      }
      return new Result(folder, blocks.size(), min, max);
   }

   public static List<Found> scan(ServerLevel level, BlockPos min, BlockPos max) {
      List<Found> found = new ArrayList<>();
      for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
         BlockEntity entity = level.getBlockEntity(pos);
         if (!(entity instanceof CommandBlockEntity commandBlock)) {
            continue;
         }
         BaseCommandBlock data = commandBlock.getCommandBlock();
         String raw = data.getCommand() == null ? "" : data.getCommand();
         BlockPos at = pos.immutable();
         found.add(new Found(at, CommandFixer.absolutize(raw, at.getX(), at.getY(), at.getZ())));
      }
      found.sort(Comparator.comparingInt((Found f) -> f.pos().getY())
         .thenComparingInt(f -> f.pos().getZ())
         .thenComparingInt(f -> f.pos().getX()));
      return found;
   }

   public static Path newFolder(Path gameDir, String label) throws IOException {
      Path root = root(gameDir);
      Files.createDirectories(root);
      String base = sanitize(label);
      String stamp = LocalDateTime.now().format(STAMP);
      Path folder = root.resolve(stamp + (base.isEmpty() ? "" : "_" + base));
      int suffix = 2;
      while (Files.exists(folder)) {
         folder = root.resolve(stamp + (base.isEmpty() ? "" : "_" + base) + "_" + suffix);
         suffix++;
      }
      return folder;
   }

   public static List<Path> folders(Path gameDir) {
      Path root = root(gameDir);
      List<Path> folders = new ArrayList<>();
      if (!Files.isDirectory(root)) {
         return folders;
      }
      try (var stream = Files.list(root)) {
         stream.filter(Files::isDirectory).sorted(Comparator.reverseOrder()).forEach(folders::add);
      } catch (IOException ignored) {
      }
      return folders;
   }

   private static String sanitize(String label) {
      if (label == null) {
         return "";
      }
      String cleaned = label.trim().replaceAll("[^\\p{L}\\p{N}_-]+", "_");
      if (cleaned.length() > 48) {
         cleaned = cleaned.substring(0, 48);
      }
      return cleaned;
   }
}
