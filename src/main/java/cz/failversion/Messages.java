package cz.failversion;
import java.util.*;import java.io.*;import java.nio.charset.StandardCharsets;
final class Messages {
 static final Set<String> LANGUAGES=Set.of("en","cs","sk","de","es","fr","pt","ru","pl","zh");
 static String get(String language,String key,Object... args){
  String lang=LANGUAGES.contains(language)?language:"en";
  Properties defaults=load("en"), selected=load(lang);
  String value=selected.getProperty(key,defaults.getProperty(key,key));
  for(int i=0;i<args.length;i++)value=value.replace("{"+i+"}",String.valueOf(args[i]));
  return value;
 }
 private static Properties load(String lang){Properties p=new Properties();try(var in=Messages.class.getResourceAsStream("/lang/"+lang+".properties")){if(in!=null)p.load(new InputStreamReader(in,StandardCharsets.UTF_8));}catch(IOException ignored){}return p;}
}
