package com.silo.tv
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
class MainActivity:Activity(){
 private val bg=Color.rgb(8,11,18);private val panel=Color.rgb(22,28,40);private val muted=Color.rgb(157,169,188);private val white=Color.WHITE;private val blue=Color.rgb(58,117,224)
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;setContentView(home())}
 private fun home():View{
  val page=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg);setPadding(dp(42),dp(25),dp(42),dp(30))}
  val top=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
  top.addView(TextView(this).apply{text="S";textSize=28f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(white);background=shape(blue,dp(12))},LinearLayout.LayoutParams(dp(48),dp(48)))
  val brand=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),0,0,0)};brand.addView(txt("SILO TV",23f,white,true));brand.addView(txt("YOUR ENTERTAINMENT HUB",10f,muted,true));top.addView(brand)
  top.addView(View(this),LinearLayout.LayoutParams(0,1,1f));top.addView(txt("HOME     LIVE TV     APPS",13f,muted,true));page.addView(top)
  val hero=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(30),dp(24),dp(30),dp(24));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(33,56,91),Color.rgb(17,25,40))).apply{cornerRadius=dp(18).toFloat()}}
  hero.addView(txt("YOUR WORLD OF ENTERTAINMENT",12f,Color.rgb(164,194,255),true));hero.addView(txt("Everything you watch.\nAll in one place.",30f,white,true).apply{setPadding(0,dp(9),0,dp(8))});hero.addView(txt("Your Silo library, live channels and favourite apps.",14f,Color.LTGRAY,false));page.addView(hero,LinearLayout.LayoutParams(-1,dp(175)).apply{topMargin=dp(24)})
  section(page,"LIVE TV","Watch your IPTV channels");val live=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  live.addView(tile("▶","Live TV","Import channels and guide",blue){startActivity(Intent(this@MainActivity,LiveTvActivity::class.java))},weight())
  live.addView(tile("↔","IPTV settings","Mutiny connection",panel){startActivity(Intent(this@MainActivity,IptvConnectionActivity::class.java))},weight());page.addView(live)
  section(page,"YOUR SILO LIBRARY","Films, series and collections");val media=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  media.addView(tile("S","Silo","Connect your account",blue){startActivity(Intent(this@MainActivity,SiloConnectionActivity::class.java))},weight())
  media.addView(tile("▶","Continue watching","Your viewing progress",panel){startActivity(Intent(this@MainActivity,SiloConnectionActivity::class.java))},weight());page.addView(media)
  section(page,"APP UPDATES","Keep Silo TV current");val updates=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  updates.addView(tile("↑","Check for updates","Install the latest GitHub release",Color.rgb(38,91,70)){AppUpdater(this@MainActivity).check()},weight())
  page.addView(updates)
  section(page,"YOUR APPS","Quick access");val apps=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  apps.addView(tile("T","TiviMate","IPTV player",Color.rgb(34,104,177)){launchApp("ar.tvplayer.tv")},weight())
  apps.addView(tile("N","Netflix","Streaming app",Color.rgb(190,20,35)){launchApp("com.netflix.ninja")},weight())
  apps.addView(tile("▶","YouTube","Video app",Color.rgb(190,35,35)){launchApp("com.amazon.firetv.youtube")},weight());page.addView(apps)
  return ScrollView(this).apply{isFillViewport=true;addView(page)}
 }
 private fun section(p:LinearLayout,t:String,s:String){p.addView(txt(t,17f,white,true).apply{setPadding(0,dp(25),0,dp(3))});p.addView(txt(s,12f,muted,false).apply{setPadding(0,0,0,dp(11))})}
 private fun tile(mark:String,title:String,desc:String,color:Int,action:()->Unit):View{val card=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(18),dp(15),dp(14),dp(14));background=shape(color,dp(12));isFocusable=true;isFocusableInTouchMode=true;setOnFocusChangeListener{v,f->v.background=shape(if(f)blue else color,dp(12))};setOnClickListener{action()}}
  val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL};row.addView(TextView(this).apply{text=mark;textSize=22f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(white);background=shape(Color.argb(55,255,255,255),dp(9))},LinearLayout.LayoutParams(dp(44),dp(44)));row.addView(txt(title,16f,white,true).apply{setPadding(dp(12),0,0,0)});card.addView(row);card.addView(txt(desc,12f,Color.LTGRAY,false).apply{setPadding(0,dp(11),0,0)});return card}
 private fun launchApp(pkg:String){val i=packageManager.getLaunchIntentForPackage(pkg);if(i!=null)startActivity(i)else Toast.makeText(this,"App not installed.",Toast.LENGTH_SHORT).show()}
 private fun txt(s:String,size:Float,c:Int,b:Boolean)=TextView(this).apply{text=s;textSize=size;setTextColor(c);if(b)setTypeface(typeface,Typeface.BOLD)}
 private fun shape(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=r.toFloat()}
 private fun weight()=LinearLayout.LayoutParams(0,dp(105),1f).apply{marginEnd=dp(12)}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}