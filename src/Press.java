package local.keyport.tv;

// One state machine per device and key. Times are monotonic milliseconds.
final class Press {
 static final int GAP=320, HOLD=600;
 final String single,twice,hold;
 boolean down,second,fired,waiting;
 long deadline;
 Press(String s,String d,String l){single=s;twice=d;hold=l;}
 String push(long t){
   second=waiting;waiting=false;down=true;fired=false;
   deadline=t+HOLD;
   if(hold==null&&(second||twice==null)){fired=true;return second?twice:single;}
   return null;
 }
 String tick(long t){
   if(t<deadline)return null;
   if(waiting){waiting=false;return single;}
   if(down&&!fired&&hold!=null){fired=true;return hold;}
   return null;
 }
 String release(long t,boolean cancel){
   if(!down)return null;
   down=false;
   if(cancel||fired)return null;
   if(hold!=null&&t>=deadline)return hold;
   if(second)return twice;
   if(twice==null)return single;
   waiting=true;deadline=t+GAP;return null;
 }
 boolean timed(){return waiting||(down&&!fired&&hold!=null);}
}
