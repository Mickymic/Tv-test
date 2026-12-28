package com.silo.tv
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
class IptvApiClient(private val server:String, private val username:String, private val password:String) {
 private fun request(path:String):String { val c=URL(server.trimEnd('/')+"/"+path).openConnection() as HttpURLConnection
  c.connectTimeout=15000;c.readTimeout=20000
  return try { if(c.responseCode !in 200..299) throw IllegalStateException("IPTV server returned HTTP "+c.responseCode)
   c.inputStream.bufferedReader().use{it.readText()} } finally { c.disconnect() } }
 private fun auth()="username="+enc(username)+"&password="+enc(password)
 private fun enc(s:String)=URLEncoder.encode(s,"UTF-8")
 fun liveCategories()=JSONArray(request("player_api.php?"+auth()+"&action=get_live_categories"))
 fun liveChannels()=JSONArray(request("player_api.php?"+auth()+"&action=get_live_streams"))
 fun shortEpg(id:String)=JSONObject(request("player_api.php?"+auth()+"&action=get_short_epg&stream_id="+enc(id)+"&limit=4"))
 fun streamUrl(id:String)=server.trimEnd('/')+"/live/"+enc(username)+"/"+enc(password)+"/"+enc(id)+".ts"
}