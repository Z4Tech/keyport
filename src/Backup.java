package local.keyport.tv;
import java.io.*;
import java.util.*;
final class Backup {
 static boolean pkg(String v){return v.matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)*")&&!v.equals("local.keyport.tv");}
 static String encode(Map<String,?> rules)throws IOException{
   Properties p=new Properties();p.setProperty("format","KeyPort3");
   for(String k:rules.keySet())if(!k.equals("active"))p.setProperty(k,(String)rules.get(k));
   StringWriter w=new StringWriter();p.store(w,"KeyPort shortcuts");return w.toString();
 }
 static Map<String,String> decode(String data)throws IOException{
   Properties p=new Properties();p.load(new StringReader(data));
   if(!"KeyPort3".equals(p.remove("format"))||p.isEmpty()||p.size()>512)throw new IOException();
   Map<String,String> map=new TreeMap<>();
   for(String k:p.stringPropertyNames()){
     String v=p.getProperty(k);
     if(v.length()>1024)throw new IOException();
     if(k.startsWith("r:")){
       if(!pkg(k.substring(2))||!pkg(v)||p.containsKey("r:"+v))throw new IOException();
     }else{
       if(!k.matches("[kdlb]-?[1-9][0-9]{0,9}")||Integer.parseInt(k.substring(1))==-1)throw new IOException();
       if(k.startsWith("b")&&!"@block".equals(v))throw new IOException();
       if(!pkg(v)&&!v.matches("@(block|home|back|settings|tv:.+)"))throw new IOException();
     }
     map.put(k,v);
   }
   return map;
 }
}
