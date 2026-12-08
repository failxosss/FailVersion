package cz.failversion;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import java.io.File;
import java.util.Set;

final class LegacyCombat implements Listener {
 private final PaperPlugin plugin;
 private final NamespacedKey key;
 private final Attribute speed;
 private boolean enabled;
 private Set<String> worlds = Set.of();
 LegacyCombat(PaperPlugin plugin) {
  this.plugin=plugin;
  key=new NamespacedKey(plugin,"legacy_attack_speed");
  Attribute a=Registry.ATTRIBUTE.get(NamespacedKey.minecraft("attack_speed"));
  if(a==null)a=Registry.ATTRIBUTE.get(NamespacedKey.minecraft("generic.attack_speed"));
  speed=a;
 }
 void reload() {
  File file=new File(plugin.getDataFolder(),"pvp.yml");
  if(!file.exists())plugin.saveResource("pvp.yml",false);
  var config=new YamlConfiguration();
  try {config.load(file);} catch(Exception e){throw new IllegalArgumentException("Invalid pvp.yml",e);}
  enabled=config.getBoolean("pvp.legacy-combat",false);
  worlds=Set.copyOf(config.getStringList("pvp.worlds"));
  for(Player p:plugin.getServer().getOnlinePlayers())apply(p);
 }
 void apply(Player p) {
  if(speed==null)return;
  AttributeInstance a=p.getAttribute(speed);
  if(a==null)return;
  boolean active=enabled && (worlds.contains("*") || worlds.contains(p.getWorld().getName()));
  boolean present=a.getModifiers().stream().anyMatch(m->m.getKey().equals(key));
  if(active && !present)a.addModifier(new AttributeModifier(key,1020,AttributeModifier.Operation.ADD_NUMBER,EquipmentSlotGroup.ANY));
  if(!active && present)clear(p);
 }
 void clear(Player p) {
  if(speed==null)return;
  AttributeInstance a=p.getAttribute(speed);
  if(a!=null)for(var m:a.getModifiers())if(m.getKey().equals(key))a.removeModifier(m);
 }
 void stop(){for(Player p:plugin.getServer().getOnlinePlayers())clear(p);}
 @EventHandler public void join(PlayerJoinEvent e){apply(e.getPlayer());}
 @EventHandler public void world(PlayerChangedWorldEvent e){apply(e.getPlayer());}
 @EventHandler public void quit(PlayerQuitEvent e){clear(e.getPlayer());}
 @EventHandler public void respawn(PlayerRespawnEvent e){plugin.getServer().getScheduler().runTask(plugin,()->{if(e.getPlayer().isOnline())apply(e.getPlayer());});}
}
