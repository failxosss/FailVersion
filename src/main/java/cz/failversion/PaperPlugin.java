package cz.failversion;
import org.bukkit.plugin.java.JavaPlugin;import org.bukkit.event.*;import org.bukkit.event.player.PlayerLoginEvent;
public final class PaperPlugin extends JavaPlugin implements Listener {
 String msg(String key,Object... args){return core.msg(key,args);}
 private Core core; private LegacyCombat combat;
 public void onEnable(){core=new Core(getDataFolder().toPath(),s->getLogger().info(s));try{core.config();core.installBundled();}catch(Exception e){getLogger().warning(e.toString());}getServer().getPluginManager().registerEvents(this,this);combat=new LegacyCombat(this);combat.reload();getServer().getPluginManager().registerEvents(combat,this);getServer().getScheduler().runTaskTimerAsynchronously(this,core::update,20,18000);}
 @Override public void onDisable(){if(combat!=null)combat.stop();}
 @Override public boolean onCommand(org.bukkit.command.CommandSender sender,org.bukkit.command.Command command,String label,String[] args){if(args.length==1 && args[0].equalsIgnoreCase("reload")){try{core.config();combat.reload();sender.sendMessage(msg("reload.ok"));}catch(Exception e){sender.sendMessage(msg("reload.error",e.getMessage()));}return true;}sender.sendMessage(msg("usage"));return true;}
 @EventHandler public void login(PlayerLoginEvent e){try{var via=getServer().getPluginManager().getPlugin("ViaVersion");if(via==null)return;ClassLoader cl=via.getClass().getClassLoader();Class<?> c=cl.loadClass("com.viaversion.viaversion.api.Via");Object api=c.getMethod("getAPI").invoke(null);Class<?> apiType=cl.loadClass("com.viaversion.viaversion.api.ViaAPI");Object v=apiType.getMethod("getPlayerProtocolVersion",java.util.UUID.class).invoke(api,e.getPlayer().getUniqueId());String name=(String)v.getClass().getMethod("getName").invoke(v);if(!core.allowed(name))e.disallow(PlayerLoginEvent.Result.KICK_OTHER,msg("blocked"));}catch(Exception ex){getLogger().warning(msg("check.error",ex));}}
}
