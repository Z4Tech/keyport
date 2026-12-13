package local.keyport.tv;
import android.content.*;
import android.provider.Settings;
import android.widget.Toast;
public class Boot extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
   if(!c.getSharedPreferences("options",0).getBoolean("check",false))return;
   if(!Boolean.FALSE.equals(enabled(c)))return;
   Toast.makeText(c,"KeyPort is off. Open Settings → System → Accessibility → KeyPort.",Toast.LENGTH_LONG).show();
 }
 static Boolean enabled(Context c){
   try{
     String list=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
     if(list==null)return Keys.live==null?Boolean.FALSE:null;
     ComponentName service=new ComponentName(c,Keys.class);
     for(String item:list.split(":"))
       if(service.equals(ComponentName.unflattenFromString(item)))return true;
     return false;
   }catch(SecurityException denied){return null;}
 }
}
