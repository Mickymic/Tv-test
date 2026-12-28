package com.silo.tv

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val bg=Color.rgb(8,11,18); private val panel=Color.rgb(22,29,42); private val blue=Color.rgb(32,116,235)
    private val worker=Executors.newFixedThreadPool(3)
    private lateinit var content:LinearLayout
    private lateinit var status:TextView

    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;AppUpdater(this).checkAutomatically();render()}
    override fun onResume(){super.onResume();if(::content.isInitialized)loadSiloHome()}
    private fun render(){
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg)}
        val header=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(34),dp(18),dp(34),dp(14))}
        header.addView(TextView(this).apply{text="▶";textSize=25f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);background=shape(blue,dp(12))},LinearLayout.LayoutParams(dp(48),dp(48)))
        val brand=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(13),0,0,0)}
        brand.addView(label("ONEFORALL",23f,true,Color.WHITE));brand.addView(label("YOUR ENTERTAINMENT HUB",10f,true,Color.LTGRAY));header.addView(brand)
        header.addView(View(this),LinearLayout.LayoutParams(0,1,1f))
        header.addView(nav("HOME"){render()});header.addView(nav("LIVE TV"){startActivity(Intent(this,LiveTvActivity::class.java))});header.addView(nav("CONNECTIONS"){connections()})
        root.addView(header)
        val scroll=ScrollView(this);content=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(34),dp(8),dp(34),dp(35))}
        scroll.addView(content);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
        val hero=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(28),dp(20),dp(28),dp(20));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(20,75,145),Color.rgb(11,22,43))).apply{cornerRadius=dp(18).toFloat()}}
        hero.addView(label("ONEFORALL",12f,true,Color.rgb(165,215,255)));hero.addView(label("Everything you watch.\nAll in one place.",30f,true,Color.WHITE));hero.addView(label("Silo movies and series · IPTV live channels · your apps",14f,false,Color.LTGRAY))
        content.addView(hero,LinearLayout.LayoutParams(-1,dp(150)).apply{bottomMargin=dp(16)})
        status=label("Connecting your services…",13f,false,Color.LTGRAY);content.addView(status)
        section("CONTINUE WATCHING","Resume from your Silo profile");val continueRow=horizontal();continueRow.tag="continue";content.addView(continueRow)
        section("LIVE TV","Your IPTV channels and programme guide")
        val live=horizontal();live.addView(tile("▶","Open Live TV","Channels, favourites and guide",blue){startActivity(Intent(this,LiveTvActivity::class.java))});live.addView(tile("☆","Favourite channels","Your saved IPTV channels",panel){startActivity(Intent(this,LiveTvActivity::class.java).putExtra("favorites",true))});content.addView(live)
        section("MOVIES & SERIES","Browse your Silo catalogue")
        val media=horizontal();media.addView(tile("S","Silo library","Browse films and series",panel){startActivity(Intent(this,SiloConnectionActivity::class.java))});media.addView(tile("↻","Refresh library","Reload your Silo home rows",panel){loadSiloHome()});content.addView(media)
        section("YOUR APPS","Launch apps already installed on this Fire TV")
        val apps=horizontal()
        apps.addView(tile("T","TiviMate","Open IPTV player",Color.rgb(28,91,158)){launchApp("ar.tvplayer.tv")})
        apps.addView(tile("N","Netflix","Open Netflix",Color.rgb(145,25,35)){launchApp("com.netflix.ninja")})
        apps.addView(tile("Y","YouTube","Open YouTube",Color.rgb(145,35,35)){launchApp("com.amazon.firetv.youtube")})
        content.addView(apps)
        section("CONNECTIONS & UPDATES","Manage Silo, IPTV and OneForAll")
        val settings=horizontal()
        settings.addView(tile("S","Silo login","Server URL and account",panel){startActivity(Intent(this,SiloConnectionActivity::class.java))})
        settings.addView(tile("TV","IPTV login","Provider URL and account",panel){startActivity(Intent(this,IptvConnectionActivity::class.java))})
        settings.addView(tile("↑","Check updates","OneForAll app updates",Color.rgb(31,83,67)){AppUpdater(this).check()})
        content.addView(settings)
        loadSiloHome()
    }
    private fun connections(){startActivity(Intent(this,SiloConnectionActivity::class.java))}
    private fun loadSiloHome(){
        if(!::status.isInitialized)return
        val store=SiloConfigStore(this);val token=store.accessToken();val profile=store.profileId()
        if(token.isBlank()||profile.isBlank()){status.text="Connect Silo and select your profile to load Continue Watching.";return}
        status.text="Loading your Silo home…"
        worker.execute{
            try{
                val data=SiloApiClient(store.baseUrl(),token,profile).homeSections()
                val sections=data.optJSONArray("sections")?:data.optJSONArray("items")?:JSONArray()
                val cards=JSONArray()
                for(i in 0 until sections.length()){
                    val section=sections.optJSONObject(i)?:continue
                    val id=section.optString("id",section.optString("section_id"))
                    val title=section.optString("title",section.optString("name",id))
                    val items=section.optJSONArray("items")?:section.optJSONArray("cards")?:JSONArray()
                    if(id.contains("continue",true)||title.contains("continue",true)){
                        for(j in 0 until items.length())cards.put(items.optJSONObject(j)?:JSONObject())
                    }
                }
                runOnUiThread{
                    status.text="Silo connected · "+sections.length()+" home sections"
                    val row=content.findViewWithTag<LinearLayout>("continue")
                    row?.removeAllViews()
                    if(cards.length()==0){row?.addView(label("Nothing to resume yet. Your Silo Continue Watching row will appear here.",13f,false,Color.LTGRAY))}
                    else for(i in 0 until cards.length())row?.addView(mediaCard(cards.optJSONObject(i)?:JSONObject()))
                }
            }catch(e:Exception){runOnUiThread{status.text="Silo home unavailable: "+(e.message?: "Check connection settings.")}}
        }
    }
    private fun mediaCard(item:JSONObject):View{
        val card=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(8),dp(8),dp(8),dp(8));background=shape(panel,dp(10));layoutParams=LinearLayout.LayoutParams(dp(142),dp(220)).apply{marginEnd=dp(12)}}
        val poster=ImageView(this).apply{scaleType=ImageView.ScaleType.CENTER_CROP;background=shape(Color.rgb(34,43,59),dp(7))}
        card.addView(poster,LinearLayout.LayoutParams(-1,dp(158)))
        val title=item.optString("title",item.optString("name","Silo title"))
        card.addView(label(title,13f,true,Color.WHITE))
        val pos=item.optDouble("position_seconds",0.0);card.addView(label(if(pos>0)"Resume · "+(pos/60).toInt()+" min" else "Silo",11f,false,Color.LTGRAY))
        val image=item.optString("poster_url")
        if(image.startsWith("http"))worker.execute{try{val bmp=URL(image).openStream().use{BitmapFactory.decodeStream(it)};runOnUiThread{poster.setImageBitmap(bmp)}}catch(_:Exception){}}
        card.isFocusable=true;card.setOnClickListener{Toast.makeText(this,"Playback integration is being added next.",Toast.LENGTH_SHORT).show()}
        return card
    }
    private fun section(title:String,sub:String){content.addView(label(title,17f,true,Color.WHITE).apply{setPadding(0,dp(17),0,dp(2))});content.addView(label(sub,12f,false,Color.LTGRAY))}
    private fun horizontal()=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setPadding(0,dp(9),0,dp(3))}
    private fun tile(mark:String,title:String,desc:String,color:Int,action:()->Unit):View{
        val v=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(13),dp(12),dp(12));background=shape(color,dp(12));isFocusable=true;isFocusableInTouchMode=true;setOnFocusChangeListener{x,f->x.background=shape(if(f)blue else color,dp(12))};setOnClickListener{action()}}
        val top=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
        top.addView(TextView(this).apply{text=mark;textSize=20f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);background=shape(Color.argb(45,255,255,255),dp(8))},LinearLayout.LayoutParams(dp(40),dp(40)))
        top.addView(label(title,14f,true,Color.WHITE).apply{setPadding(dp(10),0,0,0)});v.addView(top);v.addView(label(desc,11f,false,Color.LTGRAY).apply{setPadding(0,dp(9),0,0)});v.layoutParams=LinearLayout.LayoutParams(dp(205),dp(94)).apply{marginEnd=dp(11)};return v
    }
    private fun nav(text:String,action:()->Unit)=TextView(this).apply{this.text=text;textSize=12f;setTextColor(Color.WHITE);setPadding(dp(12),dp(12),dp(12),dp(12));isFocusable=true;setOnClickListener{action()}}
    private fun launchApp(pkg:String){val i=packageManager.getLaunchIntentForPackage(pkg);if(i!=null)startActivity(i)else Toast.makeText(this,"That app is not installed.",Toast.LENGTH_SHORT).show()}
    private fun label(value:String,size:Float,bold:Boolean,color:Int)=TextView(this).apply{text=value;textSize=size;setTextColor(color);if(bold)setTypeface(typeface,Typeface.BOLD);setPadding(0,dp(3),0,dp(3))}
    private fun shape(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=r.toFloat()}
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}