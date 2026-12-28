package com.silo.tv

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class SiloApiClient(private val baseUrl:String,private val accessToken:String="",private val profileId:String=""){
    private fun connection(path:String,method:String="GET"):HttpURLConnection{
        val c=URL(baseUrl.trimEnd('/')+path).openConnection() as HttpURLConnection
        c.requestMethod=method;c.connectTimeout=15000;c.readTimeout=20000
        c.setRequestProperty("Accept","application/json")
        c.setRequestProperty("X-Silo-Client-Family","tv")
        c.setRequestProperty("X-Silo-Device-Id",UUID.nameUUIDFromBytes((baseUrl+"|oneforall").toByteArray()).toString())
        c.setRequestProperty("X-Silo-Device-Name","OneForAll Fire TV")
        c.setRequestProperty("X-Silo-Device-Platform","Android TV")
        c.setRequestProperty("X-Client-Name","OneForAll")
        c.setRequestProperty("X-Client-Version","0.3.0")
        if(accessToken.isNotBlank())c.setRequestProperty("Authorization","Bearer "+accessToken)
        if(profileId.isNotBlank())c.setRequestProperty("X-Profile-Id",profileId)
        return c
    }
    fun login(username:String,password:String):JSONObject{
        val c=connection("/api/v2/auth/login","POST")
        return try{
            c.doOutput=true;c.setRequestProperty("Content-Type","application/json")
            c.outputStream.use{it.write(JSONObject().put("username",username).put("password",password).toString().toByteArray(Charsets.UTF_8))}
            readJson(c)
        }finally{c.disconnect()}
    }
    fun get(path:String):JSONObject{
        require(path.startsWith("/api/v2/"))
        val c=connection(path)
        return try{readJson(c)}finally{c.disconnect()}
    }
    private fun readJson(c:HttpURLConnection):JSONObject{
        val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream
        val body=stream?.bufferedReader()?.use{it.readText()}.orEmpty()
        if(code !in 200..299)throw IllegalStateException("Silo returned HTTP $code: "+body.take(250))
        return JSONObject(body)
    }
    fun profiles()=get("/api/v2/profiles")
    fun libraries()=get("/api/v2/user/libraries")
    fun homeSections()=get("/api/v2/home/sections?image_size=large&poster_width=360&backdrop_width=1280")
}