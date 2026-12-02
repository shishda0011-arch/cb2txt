package com.cb2txt;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Клиентская часть: клавиша K открывает меню. */
public final class Cb2TxtClient implements ClientModInitializer {
   private static KeyMapping openMenu;
   private static boolean openNextTick;

   @Override
   public void onInitializeClient() {
      openMenu = KeyMappingHelper.registerKeyMapping(
         new KeyMapping("key.cb2txt.open_menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_K,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Cb2TxtMod.ID, "main")))
      );
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         while (openMenu.consumeClick()) {
            openNextTick = true;
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(Cb2TxtClient::handleOpen);
   }

   private static void handleOpen(Minecraft client) {
      if (!openNextTick) {
         return;
      }
      openNextTick = false;
      if (client.player != null && client.gui.screen() == null) {
         client.gui.setScreen(new Cb2TxtScreen());
      }
   }
}
