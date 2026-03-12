package com.howlstudio.levelsystem;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
import java.util.concurrent.*; import java.util.stream.*;
public class LevelManager {
    private final Path dataDir;
    private final Map<UUID,PlayerLevel> players=new LinkedHashMap<>();
    private ScheduledExecutorService scheduler;
    public LevelManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getPlayerCount(){return players.size();}
    public PlayerLevel getOrCreate(UUID uid,String name){
        return players.computeIfAbsent(uid,id->new PlayerLevel(id,name));
    }
    public void giveXP(UUID uid,String name,long amount){
        PlayerLevel pl=getOrCreate(uid,name);int oldLevel=pl.getLevel();
        pl.addXP(amount);
        if(pl.getLevel()>oldLevel)onLevelUp(pl);
    }
    private void onLevelUp(PlayerLevel pl){
        String msg="§6[!] §e"+pl.getName()+"§6 reached §aLevel "+pl.getLevel()+"§6!";
        try{for(PlayerRef p:Universe.get().getPlayers())p.sendMessage(Message.raw(msg));}catch(Exception e){}
        System.out.println("[Levels] "+msg.replaceAll("§[a-z0-9]",""));
    }
    public void startPlaytimeXP(){
        scheduler=Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(()->{
            try{for(PlayerRef p:Universe.get().getPlayers()){
                PlayerLevel pl=getOrCreate(p.getUuid(),p.getUsername());
                int oldLevel=pl.getLevel();pl.addXP(5);
                if(pl.getLevel()>oldLevel)onLevelUp(pl);
            }}catch(Exception e){}
        },5,5,TimeUnit.MINUTES);
    }
    public void stopPlaytimeXP(){if(scheduler!=null)scheduler.shutdownNow();}
    public void save(){try{StringBuilder sb=new StringBuilder();for(PlayerLevel pl:players.values())sb.append(pl.toConfig()).append("\n");Files.writeString(dataDir.resolve("levels.csv"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("levels.csv");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){PlayerLevel pl=PlayerLevel.fromConfig(l);if(pl!=null)players.put(pl.getUuid(),pl);}}catch(Exception e){}}
    public AbstractPlayerCommand getLevelCommand(){
        return new AbstractPlayerCommand("level","View your level and XP. /level [player]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                PlayerLevel pl=getOrCreate(playerRef.getUuid(),playerRef.getUsername());
                playerRef.sendMessage(Message.raw("=== Level: §a"+pl.getLevel()+"§r / 20 ==="));
                playerRef.sendMessage(Message.raw("  XP: "+pl.getXP()+(pl.getLevel()<20?" | Next: "+pl.xpForNext()+" xp away":"")));
                playerRef.sendMessage(Message.raw("  "+pl.getProgressBar()));
            }
        };
    }
    public AbstractPlayerCommand getXPCommand(){
        return new AbstractPlayerCommand("xp","[Admin] Give XP. /xp give <player> <amount>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+");
                if(args.length<3||!args[0].equalsIgnoreCase("give")){playerRef.sendMessage(Message.raw("Usage: /xp give <player> <amount>"));return;}
                long amt;try{amt=Long.parseLong(args[2]);}catch(Exception e){playerRef.sendMessage(Message.raw("[XP] Invalid amount."));return;}
                String targetName=args[1];
                PlayerRef target=null;
                try{for(PlayerRef p:Universe.get().getPlayers())if(p.getUsername().equalsIgnoreCase(targetName)){target=p;break;}}catch(Exception e){}
                if(target==null){playerRef.sendMessage(Message.raw("[XP] Player not found: "+targetName));return;}
                giveXP(target.getUuid(),target.getUsername(),amt);
                playerRef.sendMessage(Message.raw("[XP] Gave "+amt+" xp to "+targetName+"."));
                target.sendMessage(Message.raw("[XP] You received "+amt+" XP from "+playerRef.getUsername()+"."));
            }
        };
    }
    public AbstractPlayerCommand getLevelTopCommand(){
        return new AbstractPlayerCommand("leveltop","View top players by level. /leveltop"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                List<PlayerLevel> top=players.values().stream().sorted(Comparator.comparingInt(PlayerLevel::getLevel).reversed().thenComparingLong(PlayerLevel::getXP).reversed()).limit(10).collect(Collectors.toList());
                if(top.isEmpty()){playerRef.sendMessage(Message.raw("[Levels] No data yet."));return;}
                playerRef.sendMessage(Message.raw("=== Top Players (Level) ==="));
                for(int i=0;i<top.size();i++){PlayerLevel pl=top.get(i);playerRef.sendMessage(Message.raw(String.format("  %d. §e%s§r — Level §a%d§r (%d xp)",i+1,pl.getName(),pl.getLevel(),pl.getXP())));}
            }
        };
    }
}
