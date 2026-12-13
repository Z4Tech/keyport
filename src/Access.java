package local.keyport.tv;

enum Access {
 OFF("ACCESSIBILITY OFF"), WAIT("CONNECTING"), LOST("SERVICE DISCONNECTED"),
 UNKNOWN("CHECK ACCESSIBILITY"), READY("CONNECTED"), PAUSED("SHORTCUTS PAUSED");
 final String label;
 Access(String label){this.label=label;}
 boolean connected(){return this==READY||this==PAUSED;}
 static Access check(Boolean enabled,boolean connected,boolean active,boolean expired){
   if(Boolean.FALSE.equals(enabled))return OFF;
   if(connected)return active?READY:PAUSED;
   if(enabled==null)return UNKNOWN;
   return expired?LOST:WAIT;
 }
}
