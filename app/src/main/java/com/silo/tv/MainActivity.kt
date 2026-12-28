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
 private val bg=Color.rgb(8,11,18);private val panel=Color.rgb(22,28,40);private val muted=Color.rgb(157,169,188);private val white=Color.WHITE;private val blue=Color.rgb(35,112,230)
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;setContentView(home());AppUpdater(this).checkAutomatically()}
 private fun home():View{
  val page=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg);setPadding(dp(42),dp(25),dp(42),dp(30))}
  val top=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
  top.addView(TextView(this).apply{text="▶";textSize=23f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(white);background=shape(blue,dp(12))},LinearLayout.LayoutParams(dp(50),dp(50)))
  val brand=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),0,0,0)};brand.addView(txt("ONEFORALL",24f,white,true));brand.addView(txt("ALL YOUR ENTERTAINMENT. ONE PLACE.",10f,muted,true));top.addView(brand)
  top.addView(View(this),LinearLayout.LayoutParams(0,1,1f));top.addView(txt("HOME     SILO     APPS",13f,muted,true));page.addView(top)
  val hero=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(30),dp(24),dp(30),dp(24));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(24,78,142),Color.rgb(13,23,43))).apply{cornerRadius=dp(18).toFloat()}}
  hero.addView(txt("WELCOME TO ONEFORALL",12f,Color.rgb(169,213,255),true));hero.addView(txt("Your entertainment.\nAll in one place.",31f,white,true).apply{setPadding(0,dp(9),0,dp(8))});hero.addView(txt("Your Silo library and the apps you already love.",14f,Color.LTGRAY,false));page.addView(hero,LinearLayout.LayoutParams(-1,dp(180)).apply{topMargin=dp(24)})
  section(page,"YOUR SILO LIBRARY","Films, series, collections and Continue Watching")
  val silo=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  silo.addView(tile("S","Connect to Silo","Browse your films and series",blue){startActivity(Intent(this@MainActivity,SiloConnectionActivity::class.java))},weight())
  silo.addView(tile("▶","Continue Watching","Pick up where you left off",panel){startActivity(Intent(this@MainActivity,SiloConnectionActivity::class.java))},weight());page.addView(silo)
  section(page,"YOUR APPS","Open your installed entertainment apps")
  val apps=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  apps.addView(tile("T","TiviMate","Live TV and IPTV",Color.rgb(28,91,158)){launchApp("ar.tvplayer.tv")},weight())
  apps.addView(tile("N","Netflix","Movies and series",Color.rgb(150,25,36)){launchApp("com.netflix.ninja")},weight())
  apps.addView(tile("▶","YouTube","Videos and channels",Color.rgb(155,35,35)){launchApp("com.amazon.firetv.youtube")},weight());page.addView(apps)
  section(page,"ONEFORALL UPDATES","Updates are checked automatically on this device")
  val updates=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  updates.addView(tile("↑","Check for updates","Check now",Color.rgb(32,83,69)){AppUpdater(this@MainActivity).check()},weight());page.addView(updates)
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