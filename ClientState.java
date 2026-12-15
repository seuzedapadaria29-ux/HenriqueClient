
package br.henrique.client;

import java.util.ArrayDeque;
import java.util.Deque;

public final class ClientState {

    public static boolean hudEnabled = true;
    public static boolean fpsEnabled = true;
    public static boolean cpsEnabled = true;
    public static boolean keystrokesEnabled = true;
    public static boolean coordinatesEnabled = true;
    public static boolean pingEnabled = true;
    public static boolean compassEnabled = true;
    public static boolean itemCounterEnabled = true;
    public static boolean clockEnabled = true;
    public static boolean armorEnabled = true;
    public static boolean potionsEnabled = true;

    public static class HudStyle {
        public int x;
        public int y;
        public float scale = 1.0F;
        public int color = 0xFFB56BFF;
        public float opacity = 1.0F;

        public HudStyle(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static final HudStyle coordinatesStyle = new HudStyle(6, 30);
    public static final HudStyle pingStyle = new HudStyle(6, 44);
    public static final HudStyle compassStyle = new HudStyle(6, 58);
    public static final HudStyle itemCounterStyle = new HudStyle(6, 72);
    public static final HudStyle clockStyle = new HudStyle(6, 86);
    public static final HudStyle armorStyle = new HudStyle(6, 100);
    public static final HudStyle potionsStyle = new HudStyle(6, 114);
    public static final HudStyle fpsStyle = new HudStyle(6, 128);
    public static final HudStyle cpsStyle = new HudStyle(6, 142);
    public static final HudStyle keystrokesStyle = new HudStyle(6, 156);

    public static final Deque<Long> clicks =
        new ArrayDeque<Long>();

    private ClientState() {}

    public static void recordClick() {
        long now = System.currentTimeMillis();
        clicks.addLast(now);
        trimClicks(now);
    }

    public static int getCps() {
        long now = System.currentTimeMillis();
        trimClicks(now);
        return clicks.size();
    }

    private static void trimClicks(long now) {
        while (!clicks.isEmpty()
                && now - clicks.peekFirst() > 1000L) {
            clicks.removeFirst();
        }
    }
}
