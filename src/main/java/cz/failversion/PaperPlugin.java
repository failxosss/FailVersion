package cz.failversion;

import com.viaversion.viaversion.ViaVersionPlugin;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viabackwards.api.ViaBackwardsPlatform;
import com.viaversion.viarewind.api.ViaRewindPlatform;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerLoginEvent;
import java.io.File;
import java.util.logging.Logger;

public final class PaperPlugin extends ViaVersionPlugin implements Listener {
 private Core core;
 private LegacyCombat combat;
 private ViaBackwardsPlatform backwards;
 private ViaRewindPlatform rewind;
 private boolean addonsReady;
 public PaperPlugin() {
  super();
  backwards = new ViaBackwardsPlatform() {
   public Logger getLogger(){return PaperPlugin.this.getLogger();}
   public File getDataFolder(){return new File(PaperPlugin.this.getDataFolder(),"viabackwards");}
   public void disable(){throw new IllegalStateException("Embedded ViaBackwards incompatible with ViaVersion");}
  };
  rewind = new ViaRewindPlatform() {
   public Logger getLogger(){return PaperPlugin.this.getLogger();}
   public File getDataFolder(){return new File(PaperPlugin.this.getDataFolder(),"viarewind");}
  };
  Via.getManager().addEnableListener(()->{
   backwards.init(new File(backwards.getDataFolder(),"config.yml"));
   rewind.init(new File(rewind.getDataFolder(),"config.yml"));
   addonsReady=true;
  });
 }
 @Override public void onEnable(){
  super.onEnable();
  getLogger().info("FailVersion release 0.8.2; embedded ViaVersion version: " + getDescription().getVersion());
  core=new Core(new File(getDataFolder(),"settings").toPath(),s->getLogger().info(s));
  try {core.config();}catch(Exception e){throw new IllegalStateException(e);}
  getServer().getPluginManager().registerEvents(this,this);
  combat=new LegacyCombat(this);combat.reload();getServer().getPluginManager().registerEvents(combat,this);
  Runnable enableAddons=()->{
   if(!addonsReady){getLogger().severe("Embedded protocol add-ons did not initialize");return;}
   backwards.enable();
   Via.getManager().getProviders().use(com.viaversion.viarewind.protocol.v1_9to1_8.provider.InventoryProvider.class,new com.viaversion.viarewind.provider.BukkitInventoryProvider());
   getLogger().info("Embedded ViaVersion, ViaBackwards and ViaRewind initialized.");
  };
  if(Via.getManager().getInjector().lateProtocolVersionSetting())getServer().getScheduler().runTask(this,enableAddons);else enableAddons.run();
 }
 @Override public void onDisable(){try{if(combat!=null)combat.stop();}finally{super.onDisable();}}
 @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
  if(!command.getName().equalsIgnoreCase("failversion"))return super.onCommand(sender,command,label,args);
  if(args.length==1 && args[0].equalsIgnoreCase("reload")){try{core.config();combat.reload();sender.sendMessage(core.msg("reload.ok"));}catch(Exception e){sender.sendMessage(core.msg("reload.error",e.getMessage()));}return true;}
  sender.sendMessage(core.msg("usage"));return true;
 }
 @EventHandler public void login(PlayerLoginEvent e){try{var v=Via.getAPI().getPlayerProtocolVersion(e.getPlayer().getUniqueId());if(v!=null&&!core.allowed(v.getName()))e.disallow(PlayerLoginEvent.Result.KICK_OTHER,core.msg("blocked"));}catch(Exception ex){getLogger().warning(core.msg("check.error",ex));}}
}
