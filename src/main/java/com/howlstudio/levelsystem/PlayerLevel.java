package com.howlstudio.levelsystem;
import java.util.UUID;
public class PlayerLevel {
    private UUID uuid; private String name; private long xp; private int level;
    private static final long[] XP_TABLE = {
        0,100,250,500,850,1300,1850,2500,3250,4100,
        5100,6300,7700,9300,11100,13100,15400,18000,21000,25000
    };
    public PlayerLevel(UUID uuid, String name) { this.uuid=uuid; this.name=name; this.xp=0; this.level=1; }
    public UUID getUuid(){return uuid;} public String getName(){return name;} public void setName(String n){this.name=n;}
    public long getXP(){return xp;} public int getLevel(){return level;}
    public void addXP(long amount){
        xp+=amount;
        while(level<20&&xp>=XP_TABLE[level]) level++;
    }
    public long xpForNext(){return level>=20?-1:XP_TABLE[level]-xp;}
    public long xpAtLevel(){return level>0?XP_TABLE[level-1]:0;}
    public String getProgressBar(){
        if(level>=20)return "[MAX]";
        long need=XP_TABLE[level]-XP_TABLE[level-1],done=xp-XP_TABLE[level-1];
        int bars=(int)Math.min(20,done*20/Math.max(1,need));
        return "["+"|".repeat(bars)+" ".repeat(20-bars)+"] "+done+"/"+need;
    }
    public String toConfig(){return uuid+","+name+","+xp+","+level;}
    public static PlayerLevel fromConfig(String line){
        String[]p=line.split(",",4);if(p.length<4)return null;
        PlayerLevel pl=new PlayerLevel(UUID.fromString(p[0]),p[1]);
        pl.xp=Long.parseLong(p[2]);pl.level=Integer.parseInt(p[3]);return pl;
    }
}
