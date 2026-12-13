package local.keyport.tv;
import android.app.Activity;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.provider.Settings;
import java.util.*;

public class Main extends Activity {
 boolean listening;
 int selected=-1;
 SharedPreferences prefs;
 TextView heading,detail,status;
 ListView list;
 ArrayList<String> names=new ArrayList<>();
 ArrayList<Runnable> actions=new ArrayList<>();
 Handler timer=new Handler(Looper.getMainLooper());
 Runnable timeout=()->{if(listening)home("No supported key received. Try another button or check for another active remapper.");};
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 TextView line(int size,int color){
   TextView v=new TextView(this);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);return v;
 }
 public void onCreate(Bundle b){
   super.onCreate(b);prefs=getSharedPreferences("keys",0);
   LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
   root.setBackgroundColor(0xff101b2d);root.setPadding(dp(48),dp(26),dp(48),dp(24));
   status=line(14,0xff67efd0);heading=line(32,-1);detail=line(17,0xffc3d1e3);
   detail.setPadding(0,dp(4),0,dp(14));
   root.addView(status);root.addView(heading);root.addView(detail);
   list=new ListView(this);list.setDivider(null);list.setDividerHeight(dp(5));
   list.setSelector(new ColorDrawable(0));list.setOnItemClickListener((p,v,i,id)->actions.get(i).run());
   root.addView(list,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
 }
 protected void onResume(){super.onResume();Keys.screen=this;checkService(false);if(incoming!=null){String data=incoming;incoming=null;preview(data);}else refresh();}
 protected void onPause(){Keys.screen=null;timer.removeCallbacks(recheck);stopListening();super.onPause();}
 Access access=Access.UNKNOWN;
 final Runnable recheck=()->serviceChanged(true);
 void checkService(boolean expired){
   timer.removeCallbacks(recheck);
   Boolean enabled=Boot.enabled(this);
   boolean connected=false;
   try{connected=Keys.live!=null&&Keys.live.getServiceInfo()!=null;}
   catch(RuntimeException disconnected){connected=false;}
   access=Access.check(enabled,connected,prefs.getBoolean("active",true),expired);
   if(access==Access.WAIT)timer.postDelayed(recheck,3000);
 }
 void serviceChanged(boolean expired){
   if(Keys.screen!=this)return;
   Access before=access;
   checkService(expired);
   if(before!=access){
     if(listening||selected==-1)refresh();else showStatus();
   }
 }
 public void onWindowFocusChanged(boolean focused){
   super.onWindowFocusChanged(focused);
   if(focused&&Keys.screen==this)serviceChanged(false);
 }
 void showStatus(){
   status.setTextColor(access.connected()?0xff67efd0:0xffffc36a);
   status.setText("KEYPORT  3.2     /     "+access.label);
 }
 void stopListening(){listening=false;timer.removeCallbacks(timeout);}
 void refresh(){home(null);}
 void row(String name,Runnable r){names.add(name);actions.add(r);}
 Runnable back;
 void page(String title,String note){
   back=null;stopListening();names.clear();actions.clear();
   showStatus();
   heading.setText(title);detail.setText(note);
 }
 void showRows(){
   list.setAdapter(new BaseAdapter(){
     public int getCount(){return names.size();}
     public String getItem(int i){return names.get(i);}
     public long getItemId(int i){return i;}
     public View getView(int i,View old,ViewGroup parent){
       TextView t=line(19,-1);t.setText(names.get(i));t.setPadding(dp(18),dp(11),dp(18),dp(11));
       t.setMinHeight(dp(50));
       StateListDrawable bg=new StateListDrawable();
       int[] sel={android.R.attr.state_selected};
       for(int c:new int[]{0xff67efd0,0xff213451}){
         GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(10));g.setColor(c);
         bg.addState(c==0xff67efd0?sel:new int[0],g);
       }
       t.setBackground(bg);t.setTextColor(new ColorStateList(new int[][]{sel,{}},new int[]{0xff101b2d,-1}));
       return t;
     }
   }); list.requestFocus();list.setSelection(0);
 }
 String name(String pkg){
   try{return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}
   catch(Exception e){return pkg+" (unavailable)";}
 }
 void settings(){
   Intent a=new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
   try{startActivity(a.resolveActivity(getPackageManager())==null?new Intent(Settings.ACTION_SETTINGS):a);}
   catch(RuntimeException e){
     try{startActivity(new Intent(Settings.ACTION_SETTINGS));}
     catch(RuntimeException unavailable){Toast.makeText(this,"Use the Settings button → System → Accessibility",Toast.LENGTH_LONG).show();}
   }
 }
 void home(String note){
   selected=-1;
   boolean active=prefs.getBoolean("active",true);
   String hint="Select a saved button or add a shortcut to change its gestures.";
   switch(access){
     case OFF: hint="Turn on KeyPort in TV Settings → System → Accessibility. Return here to check again.";break;
     case WAIT: hint="Accessibility is enabled. Waiting up to 3 seconds for KeyPort to connect…";break;
     case LOST: hint="KeyPort is enabled but disconnected. In TV Settings → System → Accessibility, switch KeyPort off and back on.";break;
     case UNKNOWN: hint="Could not verify KeyPort. Check TV Settings → System → Accessibility.";break;
     case PAUSED: hint="Accessibility is connected. Resume shortcuts to enable your mappings and blocks.";break;
     default: break;
   }
   page("Remote shortcuts",note==null?hint:note);
   if(!access.connected()){
     row("Open accessibility settings",this::settings);
     row("Check again",()->{checkService(false);refresh();});
   }else{
     if(!active)row("Resume all shortcuts",()->toggle(true));
     row("+    Add a shortcut",this::listen);
     row("+    Add an app redirect",()->redirect(null));
   }
   for(String s:new TreeSet<>(prefs.getAll().keySet()))if(s.startsWith("r:")){
     String src=s.substring(2);
     row("App   /   "+name(src)+"    →    "+name(prefs.getString(s,"")),()->redirect(src));
   }
   Set<Integer> codes=new TreeSet<>();
   for(String s:prefs.getAll().keySet())if(s.matches("[kdlb]-?[0-9]+"))codes.add(Integer.parseInt(s.substring(1)));
   for(int key:codes){
     StringBuilder label=new StringBuilder(Keys.label(key));
     if(prefs.contains("b"+key))label.append("    /    BLOCKED");
     else for(String type:new String[]{"k","d","l"})if(prefs.contains(type+key))
       label.append(type.equals("k")?"    /    ":"d".equals(type)?"    /    2×  ":"    /    Hold  ").append(display(prefs.getString(type+key,"")));
     row(label.toString(),()->choose(key));
   }
   row("Backup and restore",this::backups);
   boolean check=options().getBoolean("check",false);
   row("Service recovery   /   Startup alert "+(check?"on":"off"),()->{
     selected=-2;
     page("Service recovery","KeyPort reloads rules when Android reconnects it. If Accessibility is disabled, only you can turn it on. The optional alert checks after reboot or update.");
     row(check?"Turn off startup alert":"Turn on startup alert",()->{options().edit().putBoolean("check",!check).apply();refresh();});
     row("Open TV settings",this::settings);showRows();
   });
   if(access.connected()){
     row("Accessibility settings",this::settings);
     if(active)row("Pause all shortcuts",()->toggle(false));
   }
   showRows();
 }
 void toggle(boolean active){
   prefs.edit().putBoolean("active",active).apply();sync();checkService(false);refresh();
 }
 void listen(){
   page("Press a remote button","Try a shortcut such as TCL Channel or 123 within 15 seconds. Navigation, power and volume are reserved. Back cancels.");
   listening=true;timer.postDelayed(timeout,15000);row("Cancel",this::refresh);showRows();
 }
 void choose(int key){
   selected=-2;
   String block="b"+key;
   if(prefs.contains(block)){
     page(Keys.label(key),"Blocked on all devices sending this key code. Unblock to restore your saved gestures or the original button action.");
     row("Unblock button",()->{prefs.edit().remove(block).apply();sync();home("Unblocked   /   "+Keys.label(key));});
     row("Done",this::refresh);showRows();return;
   }
   page(Keys.label(key),"Block this button on all remotes or choose a gesture. Blocking preserves your saved gestures.");
   for(String type:new String[]{"k","d","l"}){
     String code=type+key;
     String gesture=type.equals("k")?"Single press":type.equals("d")?"Double press   ·   320 ms":"Hold   ·   600 ms";
     String value=prefs.getString(code,null);
     row(gesture+"     /     "+(value==null?"Set action":display(value)),()->edit(key,code,gesture));
   }
   row("Block button",()->{
     prefs.edit().putString(block,"@block").apply();sync();home("Blocked   /   "+Keys.label(key)+"     •     Select the saved row to unblock.");
   });
   row("Done",this::refresh);showRows();
 }
 String display(String a){
   if(a.equals("@block"))return "Blocked";
   if(a.equals("@home"))return "Home";
   if(a.equals("@back"))return "Back";
   if(a.equals("@settings"))return "TV settings";
   if(a.startsWith("@tv:")){String title=inputs().get(a);return title==null?"TV input   "+a.substring(4):title;}
   return name(a);
 }
 Map<String,String> inputs(){
   Map<String,String> found=new TreeMap<>();
   try{
     android.media.tv.TvInputManager tm=(android.media.tv.TvInputManager)getSystemService(TV_INPUT_SERVICE);
     for(android.media.tv.TvInputInfo info:tm.getTvInputList()){
       if(!info.isPassthroughInput())continue;
       String id=info.getId();
       CharSequence title=info.loadCustomLabel(this);
       if(title==null)title=info.loadLabel(this);
       found.put("@tv:"+id,(info.getType()==android.media.tv.TvInputInfo.TYPE_HDMI?"HDMI   /   ":"")+
          (title==null?"TV input":title)+"   ·   "+id.substring(id.lastIndexOf('/')+1));
     }
   }catch(RuntimeException ignored){}
   return found;
 }
 void edit(int key,String code,String gesture){
   selected=-2;back=()->choose(key);
   page(gesture,"Choose an action for "+Keys.label(key)+".");
   Pick save=a->{prefs.edit().putString(code,a).apply();sync();choose(key);};
   row("Open an app",()->{
     page("Choose an app",gesture+"   /   "+Keys.label(key));back=()->edit(key,code,gesture);picker(save,false,null);
   });
   row("Block this gesture",()->save.accept("@block"));
   row("HDMI and TV inputs",()->{
     Map<String,String> choices=inputs();
     page("TV inputs",choices.isEmpty()?"This TV did not expose any external inputs to KeyPort.":"Choose a port. TCL may restrict direct switching on some inputs.");
     back=()->edit(key,code,gesture);
     for(String id:choices.keySet())row(choices.get(id),()->save.accept(id));
     row("Go back",back);showRows();
   });
   row("TV settings",()->save.accept("@settings"));
   row("Home",()->save.accept("@home"));
   row("Back",()->save.accept("@back"));
   if(prefs.contains(code))row("Clear this gesture",()->{prefs.edit().remove(code).apply();sync();choose(key);});
   showRows();
 }
 SharedPreferences options(){return getSharedPreferences("options",0);}
 void backups(){
   selected=-2;
   page("Backup and restore","Local backup survives updates. Uninstalling removes it. Use a file for a separate copy if your TV has a file picker.");
   String snap=options().getString("snapshot",null);
   row(snap==null?"Save a local backup":"Replace local backup",()->{
     if(snap==null)saveLocal();
     else{page("Replace local backup?","Your previous local copy will be overwritten.");row("Cancel",this::backups);row("Replace backup",this::saveLocal);showRows();}
   });
   if(snap!=null)row("Restore local backup   ·   "+options().getString("when",""),()->preview(snap));
   row("Export to file",()->file(true));row("Restore from file",()->file(false));showRows();
 }
 String snapshot()throws Exception{
   String data=Backup.encode(prefs.getAll());Backup.decode(data);return data;
 }
 void saveLocal(){
   try{
     options().edit().putString("snapshot",snapshot()).putString("when",java.text.DateFormat.getDateTimeInstance(3,3).format(new Date())).apply();
     home("Local backup saved.");
   }catch(Exception e){home("Add a shortcut or redirect before saving a backup.");}
 }
 void file(boolean write){
   if(write)try{snapshot();}catch(Exception e){home("Add a shortcut or redirect before exporting.");return;}
   Intent i=new Intent(write?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(write?"text/plain":"*/*");
   if(write)i.putExtra(Intent.EXTRA_TITLE,"KeyPort-backup.txt");
   try{startActivityForResult(i,write?41:42);}catch(RuntimeException e){home("No compatible file picker. Use a local backup instead.");}
 }
 String incoming;
 protected void onActivityResult(int req,int result,Intent data){
   super.onActivityResult(req,result,data);
   if(result!=RESULT_OK||data==null||data.getData()==null)return;
   try{
     if(req==41){
       try(java.io.OutputStream stream=getContentResolver().openOutputStream(data.getData(),"wt")){
         stream.write(snapshot().getBytes("UTF-8"));
       }
       Toast.makeText(this,"Backup exported",Toast.LENGTH_LONG).show();
     }else if(req==42){
       try(java.io.InputStream stream=getContentResolver().openInputStream(data.getData())){
         java.io.ByteArrayOutputStream buf=new java.io.ByteArrayOutputStream();
         byte[] b=new byte[4096];int n;
         while((n=stream.read(b))!=-1){if(buf.size()+n>131072)throw new java.io.IOException();buf.write(b,0,n);}
         incoming=buf.toString("UTF-8");
       }
     }
   }catch(Exception e){Toast.makeText(this,"File operation failed. Your mappings are unchanged.",Toast.LENGTH_LONG).show();}
 }
 void preview(String data){
   try{
     Map<String,String> map=Backup.decode(data);
     int redirects=0,blocks=0;
     Set<String> blocked=new HashSet<>(Arrays.asList("android","com.android.settings","com.android.tv.settings","com.android.systemui"));
     for(Intent i:new Intent[]{new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),new Intent(Settings.ACTION_SETTINGS)})
       for(ResolveInfo r:getPackageManager().queryIntentActivities(i,0))blocked.add(r.activityInfo.packageName);
     for(String k:map.keySet()){
       if(k.startsWith("b"))blocks++;
       if(k.startsWith("r:")){redirects++;if(blocked.contains(k.substring(2)))throw new Exception();}
       else if(Keys.reserved(Integer.parseInt(k.substring(1))))throw new Exception();
     }
     selected=-2;
     page("Restore mappings?",(map.size()-redirects-blocks)+" gestures, "+blocks+" blocked buttons and "+redirects+" app redirects will replace your current rules. Only restore your own backups.");
     row("Cancel",this::backups);
     row("Replace current rules",()->{
       boolean active=prefs.getBoolean("active",true);
       SharedPreferences.Editor edit=prefs.edit().clear().putBoolean("active",active);
       for(String key:map.keySet())edit.putString(key,map.get(key));
       edit.apply();sync();home("Restored "+map.size()+" rules.");
     });showRows();
   }catch(Exception e){home("Invalid or unsupported backup. Your mappings are unchanged.");}
 }
 void sync(){if(Keys.live!=null)Keys.live.configure();}
 interface Pick{void accept(String pkg);}
 void redirect(String src){
   selected=-2;
   if(src==null){
     page("Which app opens now?","Choose the app printed on the button. This will also affect launches from the home screen. Back cancels.");
     picker(this::redirect,true,null);return;
   }
   String code="r:"+src;
   page("Redirect "+name(src)+" to…","The original app may flash first. This applies even when you open it manually. Pause shortcuts to use it normally.");
   if(prefs.contains(code))row("Remove redirect",()->{prefs.edit().remove(code).apply();sync();home("Redirect removed.");});
   picker(pkg->{
     selected=-3;
     page("Save redirect?",name(src)+"  →  "+name(pkg)+". KeyPort checks window changes for this app, including manual launches. It does not read screen content.");
     row("Save redirect",()->{prefs.edit().putString(code,pkg).apply();sync();home("Saved   •   "+name(src)+"    →    "+name(pkg));});
     row("Cancel",this::refresh);showRows();
   },false,src);
 }
 void picker(Pick action,boolean source,String from){
   PackageManager pm=getPackageManager();
   Map<String,String> apps=new HashMap<>();
   for(String cat:new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}){
     for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat),0)){
       String pkg=r.activityInfo.packageName;
       if(!pkg.equals(getPackageName()))apps.put(pkg,name(pkg));
     }
   }
   ArrayList<String> sorted=new ArrayList<>(apps.keySet());
   Collections.sort(sorted,(a,b)->apps.get(a).compareToIgnoreCase(apps.get(b)));
   HashSet<String> excluded=new HashSet<>();
   if(source){
     for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0))
       excluded.add(r.activityInfo.packageName);
     for(ResolveInfo r:pm.queryIntentActivities(new Intent(Settings.ACTION_SETTINGS),0))
       excluded.add(r.activityInfo.packageName);
     for(String code:prefs.getAll().keySet())if(code.startsWith("r:"))excluded.add(prefs.getString(code,""));
   }
   for(String pkg:sorted){
     if(excluded.contains(pkg)||pkg.equals(from)||(from!=null&&prefs.contains("r:"+pkg)))continue;
     row(apps.get(pkg),()->{
       if(!source&&Keys.target(this,pkg)==null){Toast.makeText(this,"No launchable activity",0).show();return;}
       action.accept(pkg);
     });
   }
   if(names.isEmpty())row("No eligible apps found   /   Go back",this::refresh);
   showRows();
 }
 public void onBackPressed(){if(back!=null)back.run();else if(selected!=-1||listening)refresh();else super.onBackPressed();}
}
