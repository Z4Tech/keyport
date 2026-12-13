package local.keyport.tv;
import java.util.*;
class Check {
 static int count;
 static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);count++;}
 public static void main(String[] args)throws Exception{
  Press p=new Press("A",null,null);eq(p.push(0),"A");eq(p.release(100,false),null);
  p=new Press("A","B","C");eq(p.push(0),null);eq(p.release(90,false),null);
  eq(p.tick(409),null);eq(p.tick(410),"A");eq(p.tick(900),null);
  eq(p.push(1000),null);eq(p.release(1060,false),null);eq(p.push(1200),null);
  eq(p.release(1250,false),"B");eq(p.tick(2000),null);
  eq(p.push(2300),null);eq(p.tick(2899),null);eq(p.tick(2900),"C");eq(p.release(3200,false),null);
  p.push(3500);eq(p.release(3600,true),null);eq(p.timed(),false);
  p.push(5000);eq(p.release(5600,false),"C");
  p=new Press("A","B",null);p.push(0);p.release(10,false);eq(p.push(120),"B");eq(p.release(150,false),null);
  p=new Press("A",null,"C");p.push(0);eq(p.release(520,false),"A");
  p=new Press(null,"B",null);p.push(0);p.release(20,false);eq(p.tick(400),null);
  Map<String,String> m=new HashMap<>();m.put("k-22","tv.example");m.put("d12","@home");m.put("l12","@tv:com.android.tv/.Input/HW1");m.put("r:one.app","two.app");
  eq(Backup.decode(Backup.encode(m)),m);
  m.put("b-22","@block");m.put("b12","@block");m.put("d42","@block");
  Map<String,String> restored=Backup.decode(Backup.encode(m));eq(restored,m);
  restored.remove("b-22");eq(restored.get("k-22"),"tv.example");
  p=new Press("@block","A","B");p.push(0);p.release(40,false);eq(p.tick(360),"@block");
  p.push(500);p.release(550,false);p.push(600);eq(p.release(650,false),"A");
  p.push(900);eq(p.tick(1500),"B");eq(p.release(1600,false),null);
  for(String bad:new String[]{"format=KeyPort3\nb12=@home","format=KeyPort3\nb-1=@block","","format=KeyPort3\nk1=@other","format=KeyPort3\nr:x=y\nr:y=x","format=KeyPort3\nk1=bad/value"}){
   try{Backup.decode(bad);throw new AssertionError();}catch(java.io.IOException expected){count++;}
  }
  eq(Access.check(false,false,true,false),Access.OFF);
  eq(Access.check(false,true,true,false),Access.OFF);
  eq(Access.check(true,false,true,false),Access.WAIT);
  eq(Access.check(true,false,true,true),Access.LOST);
  eq(Access.check(true,true,true,true),Access.READY);
  eq(Access.check(true,true,false,false),Access.PAUSED);
  eq(Access.check(null,false,true,true),Access.UNKNOWN);
  eq(Access.check(null,true,true,false),Access.READY);
  System.out.println(count+" checks passed");
 }
}
