package cz.failversion;
import java.nio.file.*;import java.util.*;import java.util.function.Consumer;
final class Core {
 final Path data; final Consumer<String> log;
 Core(Path data,Consumer<String> log){this.data=data;this.log=log;}
 synchronized String language(){try{Path p=data.resolve("config.yml");if(Files.exists(p))for(String l:Files.readAllLines(p)){if(l.startsWith("language:")){String v=l.substring(9).split("#",2)[0].trim().replace("\"","").replace("'", "").toLowerCase(Locale.ROOT);return Messages.LANGUAGES.contains(v)?v:"en";}}}catch(Exception ignored){}return "en";}
 String msg(String key,Object... args){return Messages.get(language(),key,args);}
 synchronized Map<String,Boolean> config() throws Exception {Files.createDirectories(data); Path p=data.resolve("config.yml");Map<String,Boolean> m=new LinkedHashMap<>();if(!Files.exists(p)){for(int i=8;i<=21;i++)m.put("1."+i,true);for(int i=1;i<=4;i++)m.put("26."+i,true);save(m);} if(Files.readAllLines(p).stream().noneMatch(l->l.startsWith("language:")))Files.writeString(p,"\n# en, cs, sk, de, es, fr, pt, ru, pl, zh\nlanguage: en\n",StandardOpenOption.APPEND); for(String l:Files.readAllLines(p)){l=l.trim();int x=l.indexOf(':');if(x>0){String k=l.substring(0,x).replace("\"","").trim();String v=l.substring(x+1).split("#",2)[0].trim();if(v.equals("true")||v.equals("false"))m.put(k,Boolean.parseBoolean(v));}}return m;}
 void save(Map<String,Boolean> m)throws Exception{StringBuilder b=new StringBuilder("# FailVersion - restart not needed for version switches\nlanguage: "+language()+"\n# en, cs, sk, de, es, fr, pt, ru, pl, zh\nsupported-versions:\n");m.forEach((k,v)->{if(!k.equals("auto-update"))b.append("  \"").append(k).append("\": ").append(v).append('\n');});Files.writeString(data.resolve("config.yml"),b);}
 static String family(String name){if(name==null)return "";var a=java.util.regex.Pattern.compile("(?<![0-9])(?:1\\.[0-9]+|[2-9][0-9]\\.[0-9]+)(?![0-9])").matcher(name);return a.find()?a.group():"";}
 synchronized boolean allowed(String name){try{String k=family(name);if(k.isEmpty()){log.accept("Unrecognized client version: "+name+"; deferring to protocol engine");return true;}if(k.matches("1\\.[0-7]"))return false;var m=config();if(!m.containsKey(k)){m.put(k,true);save(m);}return m.get(k);}catch(Exception e){log.accept(e.toString());return true;}}

}
