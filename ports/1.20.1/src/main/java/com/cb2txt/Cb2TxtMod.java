package com.cb2txt;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Серверная часть: выделение области и выгрузка командных блоков в txt. */
public final class Cb2TxtMod implements ModInitializer {
   public static final String ID = "cb2txt";
   /** Защита от случайного выделения целого мира: больше этого — отказ. */
   private static final long MAX_VOLUME = 262_144L;

   @Override
   public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
         Commands.literal("cb2txt")
            .then(Commands.literal("pos1").executes(ctx -> setPoint(ctx.getSource(), true)))
            .then(Commands.literal("pos2").executes(ctx -> setPoint(ctx.getSource(), false)))
            .then(Commands.literal("info").executes(ctx -> info(ctx.getSource())))
            .then(Commands.literal("export")
               .executes(ctx -> export(ctx.getSource(), ""))
               .then(Commands.argument("name", StringArgumentType.greedyString())
                  .executes(ctx -> export(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
            .then(Commands.literal("area")
               .then(Commands.argument("x1", IntegerArgumentType.integer())
                  .then(Commands.argument("y1", IntegerArgumentType.integer())
                     .then(Commands.argument("z1", IntegerArgumentType.integer())
                        .then(Commands.argument("x2", IntegerArgumentType.integer())
                           .then(Commands.argument("y2", IntegerArgumentType.integer())
                              .then(Commands.argument("z2", IntegerArgumentType.integer())
                                 .executes(ctx -> exportArea(ctx, ""))
                                 .then(Commands.argument("name", StringArgumentType.greedyString())
                                    .executes(ctx -> exportArea(ctx, StringArgumentType.getString(ctx, "name")))))))))))
      ));
   }

   private static int setPoint(CommandSourceStack source, boolean first) throws CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException();
      BlockPos pos = player.blockPosition();
      if (first) {
         Selection.setFirst(player.getUUID(), pos);
      } else {
         Selection.setSecond(player.getUUID(), pos);
      }
      source.sendSuccess(() -> Component.literal((first ? "Точка 1: " : "Точка 2: ") + fmt(pos)), false);
      if (Selection.isReady(player.getUUID())) {
         source.sendSuccess(() -> Component.literal("Область готова, блоков: " + Selection.volume(player.getUUID())).withStyle(ChatFormatting.GRAY), false);
      }
      return 1;
   }

   private static int info(CommandSourceStack source) throws CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException();
      if (!Selection.isReady(player.getUUID())) {
         source.sendSuccess(() -> Component.literal("Выделение не задано: /cb2txt pos1 и /cb2txt pos2").withStyle(ChatFormatting.RED), false);
         return 0;
      }
      BlockPos min = Selection.min(player.getUUID());
      BlockPos max = Selection.max(player.getUUID());
      int found = Exporter.scan((ServerLevel) player.level(), min, max).size();
      source.sendSuccess(() -> Component.literal("Область: " + fmt(min) + " .. " + fmt(max)
         + ", блоков " + Selection.volume(player.getUUID()) + ", командных блоков " + found)
         .withStyle(ChatFormatting.AQUA), false);
      return found;
   }

   private static int export(CommandSourceStack source, String label) throws CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException();
      if (!Selection.isReady(player.getUUID())) {
         source.sendSuccess(() -> Component.literal("Выделение не задано: /cb2txt pos1 и /cb2txt pos2").withStyle(ChatFormatting.RED), false);
         return 0;
      }
      long volume = Selection.volume(player.getUUID());
      if (volume > MAX_VOLUME) {
         source.sendSuccess(() -> Component.literal("Область слишком большая: " + volume + " блоков, максимум " + MAX_VOLUME)
            .withStyle(ChatFormatting.RED), false);
         return 0;
      }
      return write(source, (ServerLevel) player.level(), Selection.min(player.getUUID()), Selection.max(player.getUUID()), label);
   }

   /** Экспорт по явным координатам: работает и из консоли сервера, без игрока. */
   private static int exportArea(CommandContext<CommandSourceStack> ctx, String label) {
      BlockPos first = new BlockPos(IntegerArgumentType.getInteger(ctx, "x1"),
         IntegerArgumentType.getInteger(ctx, "y1"), IntegerArgumentType.getInteger(ctx, "z1"));
      BlockPos second = new BlockPos(IntegerArgumentType.getInteger(ctx, "x2"),
         IntegerArgumentType.getInteger(ctx, "y2"), IntegerArgumentType.getInteger(ctx, "z2"));
      return exportRange(ctx.getSource(), low(first, second), high(first, second), label);
   }

   private static BlockPos low(BlockPos a, BlockPos b) {
      return new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
   }

   private static BlockPos high(BlockPos a, BlockPos b) {
      return new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
   }

   private static int exportRange(CommandSourceStack source, BlockPos min, BlockPos max, String label) {
      long volume = (long) (max.getX() - min.getX() + 1) * (max.getY() - min.getY() + 1) * (max.getZ() - min.getZ() + 1);
      if (volume > MAX_VOLUME) {
         source.sendSuccess(() -> Component.literal("Область слишком большая: " + volume + " блоков, максимум " + MAX_VOLUME)
            .withStyle(ChatFormatting.RED), false);
         return 0;
      }
      ServerLevel level = source.getServer().overworld();
      return write(source, level, min, max, label);
   }

   private static int write(CommandSourceStack source, ServerLevel level, BlockPos min, BlockPos max, String label) {
      Path gameDir = FabricLoader.getInstance().getGameDir();
      Exporter.Result result;
      try {
         result = Exporter.export(gameDir, level, min, max, label);
      } catch (IOException e) {
         source.sendSuccess(() -> Component.literal("Не удалось записать: " + e.getMessage()).withStyle(ChatFormatting.RED), false);
         return 0;
      }
      Path folder = result.folder();
      if (folder == null) {
         source.sendSuccess(() -> Component.literal("Командных блоков в области нет — ничего не сохранено").withStyle(ChatFormatting.YELLOW), false);
         return 0;
      }
      Component link = Component.literal(folder.getFileName().toString())
         .withStyle(style -> style
            .withColor(ChatFormatting.AQUA)
            .withUnderlined(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, folder.toString()))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(folder.toString()))));
      source.sendSuccess(() -> Component.literal("Готово: " + result.count() + " файлов в папке ").append(link), false);
      return result.count();
   }

   private static String fmt(BlockPos pos) {
      return pos.getX() + " " + pos.getY() + " " + pos.getZ();
   }
}
