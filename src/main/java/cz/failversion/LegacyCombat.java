package cz.failversion;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.world.WorldLoadEvent;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Manages the bundled OCM engine; never layers a second damage listener over it. */
final class LegacyCombat implements Listener {
 private final PaperPlugin plugin;
 LegacyCombat(PaperPlugin plugin){this.plugin=plugin;}
 void reload(){
  try {
   File file=new File(plugin.getDataFolder(),"pvp.yml");
   if(!file.exists())plugin.saveResource("pvp.yml",false);
   var settings=new YamlConfiguration();settings.load(file);
   Path plugins=plugin.getDataFolder().toPath().toAbsolutePath().getParent();
   var engine=plugin.getServer().getPluginManager().getPlugin("OldCombatMechanics");
   Path target=plugins.resolve("OldCombatMechanics.jar");
   Path directory=engine==null?plugins.resolve("OldCombatMechanics"):engine.getDataFolder().toPath();
   Path config=directory.resolve("config.yml");
   Files.createDirectories(directory);
   try(var embedded=plugin.getResource("bundled/OldCombatMechanics.jar")){
    if(embedded==null)throw new IOException("Missing bundled OCM engine");
    if(engine==null&&!Files.exists(target))Files.copy(embedded,target);
   }
   var defaults=new YamlConfiguration();
   if(engine!=null){try(var in=engine.getResource("config.yml")){if(in==null)throw new IOException("Missing OCM config");defaults.load(new InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8));}}
   else {try(var jar=new java.util.jar.JarFile(target.toFile());var in=jar.getInputStream(jar.getJarEntry("config.yml"))){defaults.load(new InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8));}}
   var cfg=new YamlConfiguration();if(Files.exists(config))cfg.load(config.toFile());else cfg=defaults;
   var modes=defaults.getConfigurationSection("modesets");if(modes==null)throw new IOException("OCM release lacks modesets");
   Set<String> all=new LinkedHashSet<>(defaults.getStringList("always_enabled_modules"));all.addAll(defaults.getStringList("disabled_modules"));for(String mode:modes.getKeys(false))all.addAll(modes.getStringList(mode));
   Set<String> old=new LinkedHashSet<>(all);
   // Crafting and brewing are not PvP and may have global recipe effects.
   old.removeAll(List.of("disable-crafting","old-brewing-stand","update-checker","chorus-fruit"));
   Set<String> disabled=new LinkedHashSet<>(all);disabled.removeAll(old);
   cfg.set("always_enabled_modules",List.of());cfg.set("disabled_modules",new ArrayList<>(disabled));cfg.set("modesets",null);cfg.set("modesets.old",new ArrayList<>(old));cfg.set("modesets.new",List.of());
   cfg.set("worlds",null);boolean enabled=settings.getBoolean("pvp.legacy-combat",false);var worlds=settings.getStringList("pvp.worlds");boolean allWorlds=enabled&&worlds.contains("*");
   var worldSection=cfg.createSection("worlds");worldSection.set("__default__",List.of(allWorlds?"old":"new"));
   if(enabled&&!allWorlds)for(String w:worlds){if(w.equals("__default__"))throw new IOException("Reserved world name");worldSection.set(w,List.of("old"));}
   cfg.set("mode-permissions.enabled",false);cfg.set("attack-frequency.playerDelay",20);cfg.set("attack-frequency.mobDelay",20);cfg.set("disable-attack-cooldown.held-item-attack-speeds",null);cfg.set("old-player-regen.interval",4000);cfg.set("old-player-regen.exhaustion",3);
   if(Files.exists(config)&&!Files.exists(directory.resolve("config.before-failversion.yml")))Files.copy(config,directory.resolve("config.before-failversion.yml"));
   cfg.save(config.toFile());
   if(engine!=null&&engine.isEnabled()){if(!plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(),"ocm reload"))throw new IOException("OCM reload command failed");}
   else plugin.getLogger().warning(plugin.msg("restart"));
  }catch(Exception e){throw new IllegalStateException(plugin.msg("combat.error"),e);}
 }
 void stop(){}
}
