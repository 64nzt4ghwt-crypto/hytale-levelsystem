package com.howlstudio.levelsystem;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/**
 * LevelSystem — XP and level progression with rewards.
 * Grant XP for kills, playtime, quests. Level up broadcasts. /level, /xp give, /top-level.
 */
public final class LevelPlugin extends JavaPlugin {
    private LevelManager manager;
    public LevelPlugin(JavaPluginInit init) { super(init); }
    @Override protected void setup() {
        System.out.println("[Levels] Loading...");
        manager = new LevelManager(getDataDirectory());
        new LevelListener(manager).register();
        CommandManager cmd = CommandManager.get();
        cmd.register(manager.getLevelCommand());
        cmd.register(manager.getXPCommand());
        cmd.register(manager.getLevelTopCommand());
        manager.startPlaytimeXP();
        System.out.println("[Levels] Ready. " + manager.getPlayerCount() + " players tracked.");
    }
    @Override protected void shutdown() {
        if (manager != null) { manager.stopPlaytimeXP(); manager.save(); }
        System.out.println("[Levels] Stopped.");
    }
}
