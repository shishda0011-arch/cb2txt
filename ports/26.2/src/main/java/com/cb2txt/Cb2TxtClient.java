package com.cb2txt;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;

/** Клиентская часть: клавиша K открывает и закрывает меню. */
public final class Cb2TxtClient implements ClientModInitializer {
   private static KeyMapping openMenu;
   private static boolean openNextTick;
   private static int reopenGuard;

   @Override
   public void onInitializeClient() {
      openMenu = KeyMappingHelper.registerKeyMapping(
         new KeyMapping("key.cb2txt.open_menu", InputConstants.Type.KEYSYM, InputConstants.KEY_K,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Cb2TxtMod.ID, "main")))
      );
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         while (openMenu.consumeClick()) {
            openNextTick = true;
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(Cb2TxtClient::handleOpen);
   }

   static boolean matchesMenuKey(KeyEvent event) {
      return openMenu != null && openMenu.matches(event);
   }

   /** Меню закрыли этой же клавишей — гасим нажатие, чтобы оно не открыло меню снова. */
   static void clearMenuClick() {
      while (openMenu != null && openMenu.consumeClick()) {
         // мусор из очереди нажатий
      }
      openNextTick = false;
      reopenGuard = 5;
   }

   private static void handleOpen(Minecraft client) {
      if (reopenGuard > 0) {
         reopenGuard--;
         return;
      }
      if (!openNextTick) {
         return;
      }
      openNextTick = false;
      if (client.player != null && client.gui.screen() == null) {
         client.gui.setScreen(new Cb2TxtScreen());
      }
   }
}
