package com.cb2txt;

/** Разворачивает относительные координаты `~ ~ ~` в абсолютные для позиции командного блока. */
public final class CommandFixer {
   private CommandFixer() {
   }

   public static String absolutize(String command, int atX, int atY, int atZ) {
      if (command == null || command.isEmpty()) {
         return "";
      }
      String[] tokens = command.split(" ", -1);
      int[] axes = {atX, atY, atZ};
      StringBuilder out = new StringBuilder(command.length() + 16);
      boolean firstToken = true;
      int i = 0;
      while (i < tokens.length) {
         if (!firstToken) {
            out.append(' ');
         }
         firstToken = false;
         if (i + 2 < tokens.length && isRelative(tokens[i]) && isRelative(tokens[i + 1]) && isRelative(tokens[i + 2])) {
            for (int axis = 0; axis < 3; axis++) {
               if (axis > 0) {
                  out.append(' ');
               }
               out.append(resolve(tokens[i + axis], axes[axis]));
            }
            i += 3;
            continue;
         }
         out.append(tokens[i]);
         i++;
      }
      return out.toString();
   }

   private static boolean isRelative(String token) {
      if (token.length() < 1 || token.charAt(0) != '~') {
         return false;
      }
      String number = token.substring(1);
      if (number.isEmpty()) {
         return true;
      }
      try {
         Double.parseDouble(number);
         return true;
      } catch (NumberFormatException e) {
         return false;
      }
   }

   private static String resolve(String token, int base) {
      String number = token.substring(1);
      if (number.isEmpty()) {
         return Integer.toString(base);
      }
      double value = Double.parseDouble(number);
      if (value == Math.rint(value)) {
         return Integer.toString(base + (int) value);
      }
      return Double.toString(base + value);
   }
}
