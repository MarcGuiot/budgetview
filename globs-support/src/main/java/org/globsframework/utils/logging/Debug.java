package org.globsframework.utils.logging;

/**
 * Traces de mise au point. Dans l'ancienne copie interne de Globs, elles allaient dans un journal HTML
 * (HtmlLogger, impression des repositories et des changesets) ; seuls enter/exit/print servent encore.
 */
public class Debug {
  private static boolean enabled = false;
  private static int depth = 0;

  public static void setEnabled(boolean enabled) {
    Debug.enabled = enabled;
  }

  public static void print(String message) {
    if (enabled) {
      System.out.println("  ".repeat(depth) + message);
    }
  }

  public static void enter(String title) {
    print("> " + title);
    depth++;
  }

  public static void exit() {
    depth = Math.max(0, depth - 1);
  }
}
