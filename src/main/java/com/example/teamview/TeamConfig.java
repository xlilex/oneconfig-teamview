package com.example.teamview;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

/** OneConfig settings page. Open with RShift (OneConfig default) -> TeamView, or /tv gui. */
public class TeamConfig extends Config {
    public static TeamConfig INSTANCE;

    // ---------------- Arrow ----------------
    @Switch(name = "Show Arrow", category = "Arrow", description = "Small arrow above teammates, visible through walls.")
    public static boolean arrowEnabled = true;

    @Switch(name = "Use Team Color", category = "Arrow",
            description = "Use the teammate's armor/team color instead of the color below.")
    public static boolean arrowUseTeamColor = false;

    @Color(name = "Arrow Color", category = "Arrow", allowAlpha = false)
    public static OneColor arrowColor = new OneColor(255, 255, 255);

    @Slider(name = "Arrow Size", category = "Arrow", min = 0.5f, max = 2.5f)
    public static float arrowSize = 1.0f;

    @Switch(name = "Arrow Outline", category = "Arrow", description = "Thin dark outline around the arrow.")
    public static boolean arrowOutline = false;

    // ---------------- Nametag ----------------
    @Switch(name = "Show Nametag", category = "Nametag", description = "Master switch for the text above teammates.")
    public static boolean showTags = true;

    @Switch(name = "Show Name", category = "Nametag")
    public static boolean showName = true;

    @Switch(name = "Show Health", category = "Nametag", description = "Health number next to the name.")
    public static boolean showHealth = true;

    @Switch(name = "Show Health Bar", category = "Nametag")
    public static boolean showHealthBar = true;

    @Switch(name = "Show Distance", category = "Nametag")
    public static boolean showDistance = true;

    // ---------------- Team list (HUD) ----------------
    @Switch(name = "Show Team List", category = "Team List", description = "List of teammates on screen.")
    public static boolean showHud = true;

    @Switch(name = "List: Health", category = "Team List")
    public static boolean hudHealth = true;

    @Switch(name = "List: Distance", category = "Team List")
    public static boolean hudDistance = true;

    @Slider(name = "List X", category = "Team List", min = 0, max = 800, step = 1)
    public static int hudX = 4;

    @Slider(name = "List Y", category = "Team List", min = 0, max = 500, step = 1)
    public static int hudY = 40;

    // ---------------- Detection ----------------
    @Switch(name = "Auto Detect Teammates", category = "Detection", description = "Master switch for automatic detection.")
    public static boolean autoDetect = true;

    @Switch(name = "Detect By Armor Color", category = "Detection",
            description = "Teammates wear the same dyed leather armor color as you.")
    public static boolean detectArmor = true;

    @Slider(name = "Armor Color Tolerance", category = "Detection", min = 0, max = 60, step = 1)
    public static int armorTolerance = 0;

    @Switch(name = "Detect By Scoreboard Team", category = "Detection")
    public static boolean detectScoreboard = true;

    @Switch(name = "Detect By Name Color", category = "Detection",
            description = "Can flag enemies on servers where lobbies share a color. Off by default.")
    public static boolean detectNameColor = false;

    public TeamConfig() {
        super(new Mod("TeamView", ModType.UTIL_QOL), "teamview.json");
        initialize();
    }

    /** Arrow color as 0xRRGGBB. */
    public static int arrowRgb(int teamRgb) {
        if (arrowUseTeamColor) return teamRgb;
        return arrowColor.getRGB() & 0xFFFFFF;
    }
}
