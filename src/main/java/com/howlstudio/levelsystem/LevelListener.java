package com.howlstudio.levelsystem;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
public class LevelListener {
    private final LevelManager manager;
    public LevelListener(LevelManager m){this.manager=m;}
    public void register(){
        HytaleServer.get().getEventBus().registerGlobal(PlayerReadyEvent.class,e->{
            Player p=e.getPlayer();if(p==null)return;
            PlayerRef ref=p.getPlayerRef();if(ref==null)return;
            manager.getOrCreate(ref.getUuid(),ref.getUsername());
            manager.giveXP(ref.getUuid(),ref.getUsername(),10); // XP for logging in
        });
    }
}
