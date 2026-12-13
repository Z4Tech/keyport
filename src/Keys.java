package local.keyport.tv;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.KeyEvent;
import android.content.*;
import android.widget.Toast;
import java.util.HashSet;
import static android.view.KeyEvent.*;

public class Keys extends AccessibilityService {
 static Keys live;
 static Main screen;
 final HashSet<Long> held=new HashSet<Long>();
 long suppressUntil;
 void configure(){
   reset();
   android.accessibilityservice.AccessibilityServiceInfo info=getServiceInfo();
   if(info==null)return;
   SharedPreferences prefs=getSharedPreferences("keys",0);
   HashSet<String> sources=new HashSet<>();
   if(prefs.getBoolean("active",true))
     for(String key:prefs.getAll().keySet())if(key.startsWith("r:"))sources.add(key.substring(2));
   info.eventTypes=sources.isEmpty()?0:AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
   info.packageNames=sources.toArray(new String[0]);
   setServiceInfo(info);
   suppressUntil=0;
 }
 public void onAccessibilityEvent(AccessibilityEvent e){
   if(e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||e.getPackageName()==null)return;
   long now=android.os.SystemClock.uptimeMillis();
   if(now<suppressUntil||screen!=null)return;
   SharedPreferences p=getSharedPreferences("keys",0);
   String source=e.getPackageName().toString();
   String dest=p.getString("r:"+source,null);
   if(!p.getBoolean("active",true)||dest==null||dest.equals(source)||p.contains("r:"+dest))return;
   suppressUntil=now+3500;
   try{
     Intent i=target(this,dest);
     if(i==null)throw new ActivityNotFoundException();
     startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
   }catch(RuntimeException ex){Toast.makeText(this,"KeyPort: destination unavailable",Toast.LENGTH_SHORT).show();}
 }
 public void onInterrupt(){reset();}
 protected void onServiceConnected(){live=this; configure(); if(screen!=null)screen.serviceChanged(false);}
 public boolean onUnbind(Intent i){
   if(live==this){live=null; if(screen!=null)screen.serviceChanged(false);}
   reset(); return super.onUnbind(i);
 }
 static boolean reserved(int k){
   switch(k){
    case KEYCODE_UNKNOWN: case KEYCODE_HOME: case KEYCODE_BACK: case KEYCODE_POWER:
    case KEYCODE_TV_POWER: case KEYCODE_VOLUME_UP: case KEYCODE_VOLUME_DOWN:
    case KEYCODE_VOLUME_MUTE: case KEYCODE_MUTE: case KEYCODE_DPAD_CENTER:
    case KEYCODE_DPAD_LEFT: case KEYCODE_DPAD_RIGHT: case KEYCODE_DPAD_UP:
    case KEYCODE_DPAD_DOWN: case KEYCODE_ENTER: case KEYCODE_ESCAPE:
    case KEYCODE_SLEEP: case KEYCODE_WAKEUP: return true;
   }
   return KeyEvent.isModifierKey(k);
 }
 static String label(int k){return k<0?"SCAN  "+(-k-1):KeyEvent.keyCodeToString(k).replace("KEYCODE_","").replace('_',' ')+"  ·  "+k;}
 static Intent target(Context c,String pkg){
   Intent i=c.getPackageManager().getLeanbackLaunchIntentForPackage(pkg);
   return i!=null?i:c.getPackageManager().getLaunchIntentForPackage(pkg);
 }
 final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 final java.util.Map<Long,Press> presses=new java.util.HashMap<>();
 void reset(){held.clear();presses.clear();timer.removeCallbacksAndMessages(null);}
 void schedule(long id,Press p){
   timer.removeCallbacksAndMessages(p);
   if(p.timed())timer.postAtTime(()->{
     if(presses.get(id)!=p)return;
     runAction(p.tick(android.os.SystemClock.uptimeMillis()));schedule(id,p);
   },p,p.deadline);
   else if(!p.down)presses.remove(id);
 }
 void runAction(String a){
   if(a==null||"@block".equals(a))return;
   try{
     if(a.equals("@home")||a.equals("@back")){
       if(!performGlobalAction(a.equals("@home")?GLOBAL_ACTION_HOME:GLOBAL_ACTION_BACK))throw new ActivityNotFoundException();
       return;
     }
     Intent i;
     if(a.equals("@settings"))i=new Intent(android.provider.Settings.ACTION_SETTINGS);
     else if(a.startsWith("@tv:"))i=new Intent(Intent.ACTION_VIEW,android.media.tv.TvContract.buildChannelUriForPassthroughInput(a.substring(4)));
     else i=target(this,a);
     if(i==null)throw new ActivityNotFoundException();
     startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
   }catch(RuntimeException ex){Toast.makeText(this,"KeyPort: this action is unavailable on this TV",Toast.LENGTH_SHORT).show();}
 }
 protected boolean onKeyEvent(KeyEvent e){
   int k=e.getKeyCode();
   if(k==KEYCODE_BACK)suppressUntil=android.os.SystemClock.uptimeMillis()+1500;
   if(k==KEYCODE_UNKNOWN && e.getScanCode()>0)k=-e.getScanCode()-1;
   if(reserved(k))return false;
   long id=((long)e.getDeviceId()<<32)|(k&0xffffffffL);
   if(e.getAction()==ACTION_UP){
     Press state=presses.get(id);
     if(state!=null){runAction(state.release(e.getEventTime(),e.isCanceled()));schedule(id,state);}
     return held.remove(id);
   }
   if(e.getAction()!=ACTION_DOWN)return false;
   if(e.getRepeatCount()>0)return held.contains(id);
   held.remove(id);
   if(screen!=null && screen.listening){
     held.add(id); screen.choose(k); return true;
   }
   SharedPreferences p=getSharedPreferences("keys",0);
   if(!p.getBoolean("active",true))return false;
   if(p.contains("b"+k)){held.add(id);return true;}
   String single=p.getString("k"+k,null),twice=p.getString("d"+k,null),hold=p.getString("l"+k,null);
   if(single==null&&twice==null&&hold==null)return false;
   Press state=presses.get(id);
   if(state==null||state.down){
     if(state!=null)timer.removeCallbacksAndMessages(state);
     state=new Press(single,twice,hold);presses.put(id,state);
   }
   held.add(id);
   runAction(state.tick(e.getEventTime()));
   runAction(state.push(e.getEventTime()));
   schedule(id,state);return true;
 }
}
