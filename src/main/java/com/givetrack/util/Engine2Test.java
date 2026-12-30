package com.givetrack.util;
import com.givetrack.service.AllocationService;
import com.givetrack.model.AllocationStatus;
import com.givetrack.util.DBConnection;
import java.math.BigDecimal; import java.sql.*; import java.util.concurrent.*;
public class Engine2Test {
 static AllocationService s=new AllocationService();
 static BigDecimal n(String v){return new BigDecimal(v);}
 static void sql(String q)throws Exception{try(Connection c=DBConnection.getConnection();Statement st=c.createStatement()){st.execute(q);}}
 static String one(String q)throws Exception{try(Connection c=DBConnection.getConnection();Statement st=c.createStatement();ResultSet r=st.executeQuery(q)){r.next();return r.getString(1);}}
 static int don()throws Exception{sql("insert into donation(donor_id,admin_id,amount,donation_date) values(1,1,1000,CURRENT_DATE)");return Integer.parseInt(one("select max(donation_id) from donation"));}
 static int add(int d,String a,int user)throws Exception{return s.createAllocation(d,1,1,n(a),"test",user,AllocationStatus.ALLOCATED);}
 static void res(String id,boolean ok,String note){System.out.println(id+" "+(ok?"PASS":"FAIL")+" | "+note);}
 static boolean rejected(Callable<?> c){try{c.call();return false;}catch(Exception e){return true;}}
 public static void main(String[] x)throws Exception{
  int d=don(); add(d,"400",1); res("UT1 valid allocation / derived balance",s.getRemainingBalance(d).compareTo(n("600"))==0,"balance="+s.getRemainingBalance(d));
  res("UT2 over-allocation rejected",rejected(()->add(d,"601",1)),"601 against 600");
  res("UT3 zero and negative rejected",rejected(()->add(d,"0",1))&&rejected(()->add(d,"-5",1)),"");
  res("UT4 unknown donation rejected",rejected(()->add(99999,"1",1)),"");
  int d2=don(); ExecutorService p=Executors.newFixedThreadPool(2); int runs=20,good=0;
  for(int i=0;i<runs;i++){int k=don(); CountDownLatch g=new CountDownLatch(1); Callable<Boolean> c=()->{g.await();return !rejected(()->add(k,"1000",1));};
   Future<Boolean> a=p.submit(c),b=p.submit(c); g.countDown(); boolean A=a.get(),B=b.get(); if((A^B)&&s.getRemainingBalance(k).signum()==0)good++;}
  p.shutdown(); res("CT1 two simultaneous postings",good==runs,good+"/"+runs+" runs accepted exactly one");
  int d3=don(); String before=one("select count(*) from allocation"); boolean rej=rejected(()->add(d3,"100",9999)); String after=one("select count(*) from allocation");
  res("RB1 failed audit write rolls back allocation",rej&&before.equals(after),"allocation rows before="+before+" after="+after);
  int d4=don(); int first=add(d4,"1000",1); s.updateStatus(first,AllocationStatus.CANCELLED,1); add(d4,"1000",1);
  boolean r=rejected(()->s.updateStatus(first,AllocationStatus.ALLOCATED,1));
  res("DF1 cancelled allocation cannot be reactivated",r,"balance="+s.getRemainingBalance(d4));
  long t=System.nanoTime(); int k=don(); for(int i=0;i<100;i++)add(k,"1",1); System.out.printf("KPI mean allocation time %.1f ms (100 runs)%n",(System.nanoTime()-t)/1e8);
 }}
