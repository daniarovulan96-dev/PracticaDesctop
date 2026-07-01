package ui;

import java.awt.Color;
import java.awt.Font;

public final class UiTheme {

    public static final Color BG         = new Color(240, 244, 248);
    public static final Color CARD       = Color.WHITE;
    public static final Color SIDEBAR    = new Color(30, 58, 95);
    public static final Color SIDEBAR_HOVER  = new Color(45, 80, 130);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color PRIMARY    = new Color(37, 99, 235);
    public static final Color PRIMARY_DK = new Color(29, 78, 216);
    public static final Color ACCENT     = new Color(14, 165, 233);
    public static final Color TEXT       = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER     = new Color(226, 232, 240);
    public static final Color ROW_EVEN   = Color.WHITE;
    public static final Color ROW_ODD    = new Color(248, 250, 252);
    public static final Color ROW_SELECT = new Color(219, 234, 254);
    public static final Color SUCCESS    = new Color(22, 163, 74);
    public static final Color DANGER     = new Color(220, 38, 38);

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEAD   = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD, 13);

    private UiTheme() {
    }
}
