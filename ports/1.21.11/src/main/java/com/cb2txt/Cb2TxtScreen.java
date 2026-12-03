package com.cb2txt;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Меню CB2Txt: координаты области, экспорт и список выгрузок. */
public class Cb2TxtScreen extends Screen {
   private static final int PANEL_W = 340;
   private static final int GAP = 6;
   private static final int BTN_W = 80;
   private static final int FIELD_W = 80;
   private static final int FIELD_H = 18;
   private static final int WHITE = 0xFFFFFFFF;
   private static final int MAX_FOLDERS = 3;

   private static final int COLOR_BACK = 0xC0101010;

   private static final String[] LAST = {"", "", "", "", "", ""};
   private static final String[] HINTS = {"x", "y", "z"};

   private final EditBox[] fields = new EditBox[6];
   private EditBox nameField;
   private int left;
   private int top;
   private int listY;
   private String status = "";

   private final List<Path> folders = new ArrayList<>();
   private int shownFolders;

   public Cb2TxtScreen() {
      super(Component.literal("CB2Txt"));
   }

   @Override
   protected void init() {
      this.left = (this.width - PANEL_W) / 2;
      this.top = 6;

      int rowY = this.top + 48;
      this.addCoordRow(rowY, 0);
      this.addCoordRow(rowY + 42, 3);

      int y = rowY + 42 + FIELD_H + 10;
      this.nameField = new EditBox(this.font, this.left, y, PANEL_W, FIELD_H, Component.literal("имя"));
      this.nameField.setMaxLength(32);
      this.nameField.setHint(Component.literal("имя (необязательно)").withStyle(ChatFormatting.DARK_GRAY));
      this.addRenderableWidget(this.nameField);

      y += FIELD_H + 6;
      this.addRenderableWidget(Button.builder(Component.literal("Экспорт"), b -> this.doExport())
         .bounds(this.left, y, PANEL_W, 20).build());

      y += 20 + 10;
      this.listY = y;

      this.folders.clear();
      this.folders.addAll(Exporter.folders(FabricLoader.getInstance().getGameDir()));
      this.shownFolders = Math.min(this.folders.size(), MAX_FOLDERS);
      for (int i = 0; i < this.shownFolders; i++) {
         Path folder = this.folders.get(i);
         this.addRenderableWidget(Button.builder(Component.literal(folder.getFileName().toString()), b -> FolderOpener.open(folder))
            .bounds(this.left, y + 12 + i * 20, PANEL_W, 18).build());
      }

      int bottom = this.height - 24;
      this.addRenderableWidget(Button.builder(Component.literal("Открыть папку"), b ->
         FolderOpener.open(Exporter.root(FabricLoader.getInstance().getGameDir())))
         .bounds(this.left, bottom, (PANEL_W - GAP) / 2, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Обновить"), b -> this.rebuildWidgets())
         .bounds(this.left + (PANEL_W + GAP) / 2, bottom, (PANEL_W - GAP) / 2, 20).build());
   }

   private void addCoordRow(int y, int start) {
      this.addRenderableWidget(Button.builder(Component.literal("Позиция"), b -> this.fillFromPlayer(start))
         .bounds(this.left, y, BTN_W, FIELD_H).build());

      int fieldsX = this.left + BTN_W + GAP;
      for (int i = 0; i < 3; i++) {
         int index = start + i;
         EditBox box = new EditBox(this.font, fieldsX + i * (FIELD_W + GAP), y, FIELD_W, FIELD_H, Component.literal(HINTS[i]));
         box.setMaxLength(12);
         box.setHint(Component.literal(HINTS[i]).withStyle(ChatFormatting.DARK_GRAY));
         box.setValue(LAST[index]);
         box.setResponder(text -> LAST[index] = text);
         this.fields[index] = box;
         this.addRenderableWidget(box);
      }
   }

   private void fillFromPlayer(int start) {
      if (this.minecraft == null || this.minecraft.player == null) {
         this.status = "Нет игрока";
         return;
      }
      BlockPos pos = this.minecraft.player.blockPosition();
      String[] values = {Integer.toString(pos.getX()), Integer.toString(pos.getY()), Integer.toString(pos.getZ())};
      for (int i = 0; i < 3; i++) {
         LAST[start + i] = values[i];
         this.fields[start + i].setValue(values[i]);
      }
      this.status = "Координаты взяты из позиции";
   }

   private Integer read(int index) {
      String raw = this.fields[index].getValue().trim();
      try {
         return Integer.parseInt(raw);
      } catch (NumberFormatException e) {
         return null;
      }
   }

   private void doExport() {
      int[] v = new int[6];
      for (int i = 0; i < 6; i++) {
         Integer value = this.read(i);
         if (value == null) {
            this.status = "Координаты должны быть целыми числами";
            return;
         }
         v[i] = value;
      }
      String name = this.nameField.getValue().trim();
      String command = "cb2txt area " + v[0] + " " + v[1] + " " + v[2] + " " + v[3] + " " + v[4] + " " + v[5]
         + (name.isEmpty() ? "" : " " + name);
      this.send(command);
   }

   private void send(String command) {
      if (this.minecraft == null || this.minecraft.getConnection() == null) {
         this.status = "Нет соединения с сервером";
         return;
      }
      this.minecraft.getConnection().sendCommand(command);
      this.status = "/" + command;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean keyPressed(KeyEvent event) {
      if (!this.isTyping() && Cb2TxtClient.matchesMenuKey(event)) {
         Cb2TxtClient.clearMenuClick();
         this.onClose();
         return true;
      }
      return super.keyPressed(event);
   }

   /** Пока курсор в поле, K — это буква, а не закрытие меню. */
   private boolean isTyping() {
      if (this.nameField != null && this.nameField.isFocused()) {
         return true;
      }
      for (EditBox box : this.fields) {
         if (box != null && box.isFocused()) {
            return true;
         }
      }
      return false;
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
      int bottom = this.height - 24;
      context.fill(this.left - 8, this.top, this.left + PANEL_W + 8, bottom - 6, COLOR_BACK);
      super.render(context, mouseX, mouseY, delta);

      context.drawCenteredString(this.font, Component.literal("CB2Txt"), this.left + PANEL_W / 2, this.top + 6, WHITE);
      context.drawCenteredString(this.font, Component.literal("командные блоки → отдельные txt"), this.left + PANEL_W / 2, this.top + 20, WHITE);
      context.drawString(this.font, Component.literal("Угол 1"), this.left, this.top + 36, WHITE);
      context.drawString(this.font, Component.literal("Угол 2"), this.left, this.top + 78, WHITE);

      context.drawString(this.font, Component.literal("Выгрузки"), this.left, this.listY, WHITE);
      if (this.folders.isEmpty()) {
         context.drawString(this.font, Component.literal("пока пусто"), this.left, this.listY + 14, WHITE);
      } else if (this.folders.size() > MAX_FOLDERS) {
         context.drawString(this.font, Component.literal("ещё " + (this.folders.size() - MAX_FOLDERS)),
            this.left + PANEL_W, this.listY + MAX_FOLDERS * 20 + 2, WHITE);
      }

      if (!this.status.isEmpty()) {
         context.drawCenteredString(this.font, Component.literal(this.status), this.left + PANEL_W / 2, bottom - 14, WHITE);
      }
   }
}
