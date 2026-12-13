package local.keyport.tv;
import android.content.*;
import android.provider.Settings;
import android.widget.Toast;
public class Boot extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
   if(!c.getSharedPreferences("options",0).getBoolean("check",false))return;
   String enabled=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
   if(enabled!=null)for(String item:enabled.split(":"))
     if(new ComponentName(c,Keys.class).equals(ComponentName.unflattenFromString(item)))return;
   Toast.makeText(c,"KeyPort is off. Open Settings → System → Accessibility → KeyPort.",Toast.LENGTH_LONG).show();
 }
}
