package com.silo.tv
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.BitmapFactory
import android.widget.ImageView
import java.net.URL
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors
class LiveTvActivity:Activity(){
 private val worker=Executors.newSingleThreadExecutor();private val bg=Color.rgb(8,11,18);private val panel=Color.rgb(23,30,43);private val blue=Color.rgb(55,112,218)
 private lateinit var body:LinearLayout;private lateinit var status:TextView;private lateinit var playerView:PlayerView
 private var player:ExoPlayer?=null;private var api:IptvApiClient?=null;private var channels=JSONArray();private var categories=JSONArray();private val favoriteIds=mutableSetOf<String>();private var favoritesOnly=false;private lateinit var guidePanel:LinearLayout
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;favoritesOnly=intent.getBooleanExtra("favorites",false);favoriteIds.addAll(getSharedPreferences("oneforall_tv",MODE_PRIVATE).getStringSet("favorites",emptySet())?:emptySet())
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg);setPadding(dp(28),dp(20),dp(28),dp(20))}
  root.addView(text("LIVE TV",25f,true));status=text("Loading your channels…",13f,false);root.addView(status)
  playerView=PlayerView(this).apply{useController=true;setBackgroundColor(Color.BLACK)}
  root.addView(playerView,LinearLayout.LayoutParams(-1,dp(250)).apply{topMargin=dp(12)});guidePanel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(8),dp(12),dp(8));background=rounded(panel);addView(text("TV GUIDE · Select a channel to load its programme schedule",13f,true))};root.addView(guidePanel,LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(8)})
  val scroll=ScrollView(this);body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root);load()
 }
 private fun load(){val store=IptvConfigStore(this);val u=store.username();val p=store.password();val s=store.server()
  if(u.isBlank()||p.isBlank()){status.text="Connect your IPTV account first.";addAction("Open IPTV connection"){startActivity(Intent(this,IptvConnectionActivity::class.java))};return}
  worker.execute{try{val client=IptvApiClient(s,u,p);categories=client.liveCategories();channels=client.liveChannels();api=client
   runOnUiThread{status.text=channels.length().toString()+" channels imported · "+categories.length().toString()+" groups";render()}
  }catch(e:Exception){runOnUiThread{status.text="Could not import channels: "+(e.message?:"Unknown error");addAction("IPTV settings"){startActivity(Intent(this,IptvConnectionActivity::class.java))}}}}
 }
 private fun render(){body.removeAllViews();if(favoritesOnly){body.addView(text("FAVOURITE CHANNELS",17f,true));for(j in 0 until channels.length()){val ch=channels.optJSONObject(j)?:continue;if(favoriteIds.contains(ch.optString("stream_id")))addChannel(ch)};return};body.addView(text("ALL CHANNELS · Hold OK to add or remove a favourite",12f,false));if(favoriteIds.isNotEmpty()){body.addView(text("YOUR FAVOURITES",17f,true).apply{setPadding(0,dp(12),0,dp(6))});for(j in 0 until channels.length()){val ch=channels.optJSONObject(j)?:continue;if(favoriteIds.contains(ch.optString("stream_id")))addChannel(ch)}}
  for(i in 0 until categories.length()){val cat=categories.optJSONObject(i)?:continue;val id=cat.optString("category_id")
   body.addView(text(cat.optString("category_name","Channels"),17f,true).apply{setPadding(0,dp(14),0,dp(7))})
   for(j in 0 until channels.length()){val ch=channels.optJSONObject(j)?:continue;if(id.isNotBlank()&&ch.optString("category_id")!=id)continue;addChannel(ch)}
  }
  if(categories.length()==0)for(j in 0 until channels.length())channels.optJSONObject(j)?.let{addChannel(it)}
 }
 private fun addChannel(ch:JSONObject){val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(13),dp(11),dp(13),dp(11));background=rounded(panel);isFocusable=true;setOnFocusChangeListener{v,f->v.background=rounded(if(f)blue else panel)};setOnClickListener{play(ch)}}
  val name=ch.optString("name","Channel")
  val logo=ImageView(this).apply{scaleType=ImageView.ScaleType.FIT_CENTER;setPadding(dp(4),dp(4),dp(4),dp(4));background=rounded(Color.rgb(43,57,78))}
  row.addView(logo,LinearLayout.LayoutParams(dp(48),dp(48)))
  val logoUrl=ch.optString("stream_icon")
  if(logoUrl.startsWith("https://")||logoUrl.startsWith("http://"))worker.execute{try{val bitmap=URL(logoUrl).openStream().use{BitmapFactory.decodeStream(it)};runOnUiThread{logo.setImageBitmap(bitmap)}}catch(_:Exception){runOnUiThread{logo.setImageDrawable(null)}}}
  else logo.setImageDrawable(null)
  val labels=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),0,0,0)};labels.addView(text(name,15f,true));labels.addView(text("Select to watch",11f,false));labels.addView(text(if(favoriteIds.contains(ch.optString("stream_id"))) "★ Favourite · Select to watch" else "Select to watch · Hold OK to favourite",11f,false));row.addView(labels,LinearLayout.LayoutParams(0,-2,1f));row.addView(text(if(favoriteIds.contains(ch.optString("stream_id"))) "★" else "☆",18f,true));row.setOnLongClickListener{toggleFavorite(ch);true};body.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(6)})
 }
 private fun toggleFavorite(ch:JSONObject){val id=ch.optString("stream_id");if(id.isBlank())return;if(favoriteIds.contains(id))favoriteIds.remove(id)else favoriteIds.add(id);getSharedPreferences("oneforall_tv",MODE_PRIVATE).edit().putStringSet("favorites",favoriteIds.toSet()).apply();status.text=ch.optString("name")+if(favoriteIds.contains(id))" added to favourites" else " removed from favourites";render()}\n private fun play(ch:JSONObject){val id=ch.optString("stream_id");val source=api?.streamUrl(id)?:return;status.text="Loading "+ch.optString("name")+"…"
  worker.execute{try{val epg=api?.shortEpg(id);val encoded=epg?.optJSONArray("epg_listings")?.optJSONObject(0)?.optString("title").orEmpty()
   val programme=try{android.util.Base64.decode(encoded,android.util.Base64.DEFAULT).toString(Charsets.UTF_8)}catch(_:Exception){"Programme guide unavailable"}
   runOnUiThread{try{if(player==null){player=ExoPlayer.Builder(this).build();playerView.player=player};player?.setMediaItem(MediaItem.fromUri(source));player?.prepare();player?.playWhenReady=true;status.text=ch.optString("name")+" · "+programme;guidePanel.removeAllViews();guidePanel.addView(text("TV GUIDE · "+ch.optString("name"),14f,true));guidePanel.addView(text(programme,12f,false))}catch(e:Exception){status.text="Playback could not start: "+(e.message?:"Unknown error")}}
  }catch(e:Exception){runOnUiThread{status.text=ch.optString("name")+" · EPG unavailable"}}}
 }
 private fun addAction(label:String,action:()->Unit){body.addView(TextView(this).apply{text=label;setTextColor(Color.WHITE);textSize=16f;setPadding(dp(15),dp(15),dp(15),dp(15));background=rounded(blue);isFocusable=true;setOnClickListener{action()}})}
 private fun text(s:String,size:Float,bold:Boolean)=TextView(this).apply{text=s;textSize=size;setTextColor(Color.WHITE);if(bold)setTypeface(typeface,Typeface.BOLD);setPadding(0,dp(4),0,dp(4))}
 private fun rounded(color:Int)=GradientDrawable().apply{setColor(color);cornerRadius=dp(10).toFloat()}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 override fun onDestroy(){player?.release();worker.shutdownNow();super.onDestroy()}
}