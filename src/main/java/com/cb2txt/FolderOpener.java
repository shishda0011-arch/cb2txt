package com.cb2txt;

import java.nio.file.Path;

/** Открывает папку в системном файловом менеджере. */
public final class FolderOpener {
   private FolderOpener() {
   }

   public static void open(Path folder) {
      String os = System.getProperty("os.name", "").toLowerCase();
      String[] command;
      if (os.contains("win")) {
         command = new String[]{"explorer.exe", folder.toAbsolutePath().toString()};
      } else if (os.contains("mac")) {
         command = new String[]{"open", folder.toAbsolutePath().toString()};
      } else {
         command = new String[]{"xdg-open", folder.toAbsolutePath().toString()};
      }
      try {
         new ProcessBuilder(command).start();
      } catch (Exception ignored) {
      }
   }
}
