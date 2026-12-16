package id.prosolutionbatam.iplayktvremote;

<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>iPLAY KTV</title>
<style>
*{box-sizing:border-box;margin:0;padding:0;font-family:sans-serif;-webkit-tap-highlight-color:transparent}
body{background:#121020;color:#fff;padding:12px 12px 164px;min-height:100vh}
.top{display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;gap:6px}
.brand{font-weight:900;font-size:19px;display:flex;align-items:center;gap:7px}
.logo{width:30px;height:30px;border-radius:9px;background:linear-gradient(135deg,#a855f7,#ec4899);display:grid;place-items:center;font-size:13px}
.pill{background:#1f1c33;border:1px solid #332f52;color:#fff;padding:6px 10px;border-radius:99px;font-size:11px;font-weight:700;display:flex;align-items:center;gap:5px;cursor:pointer}
.dot{width:8px;height:8px;border-radius:50%;background:#ef4444}
.dot.on{background:#22c55e;box-shadow:0 0 8px #22c55e}
.toast{position:fixed;top:48px;left:50%;transform:translateX(-50%);background:#231f3a;border:1px solid #4c4675;color:#fff;padding:8px 15px;border-radius:99px;font-size:12px;font-weight:700;z-index:99;opacity:0;pointer-events:none;transition:.2s}
.toast.show{opacity:1}
.hero{background:linear-gradient(135deg,#dcfce7,#dbeafe);color:#111827;border-radius:20px;padding:15px;margin-bottom:11px;cursor:pointer}
.hero small{font-size:10px;font-weight:800;opacity:.7;display:block}
.hero h1{font-size:21px;font-weight:900;margin:3px 0}
.hero p{font-size:12px;font-weight:700;opacity:.8}
.grid{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:10px}
.tile{border-radius:18px;padding:14px;min-height:96px;display:flex;flex-direction:column;justify-content:space-between;cursor:pointer}
.tile h3{font-size:16px;font-weight:800}
.tile p{font-size:11px;opacity:.9}
.c1{background:linear-gradient(135deg,#a855f7,#6366f1)}
.c2{background:linear-gradient(135deg,#f43f5e,#e11d48)}
.c3{background:linear-gradient(135deg,#f472b6,#fb7185);color:#1f1224}
.c4{background:linear-gradient(135deg,#f59e0b,#ea580c)}
.c5{background:linear-gradient(135deg,#14b8a6,#0284c7)}
.c6{background:linear-gradient(135deg,#ef4444,#b91c1c)}
.bar{background:#1d1a30;border:1px solid #2e2a4a;border-radius:16px;padding:12px 14px;display:flex;justify-content:space-between;align-items:center;cursor:pointer}
.bar h4{font-size:13px;font-weight:800}
.bar span{font-size:11px;color:#9ca3af}
.dock{position:fixed;bottom:0;left:0;right:0;background:#161329;border-top:1px solid #2c2847;padding:9px 12px 11px;z-index:50}
.now{display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:8px}
.now-t{font-size:13px;font-weight:800;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.now-s{font-size:11px;color:#9ca3af;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.sync{background:#0f172a;border:1px solid #38bdf8;color:#7dd3fc;padding:5px 10px;border-radius:99px;font-size:11px;font-weight:800}
.ctrls{display:grid;grid-template-columns:repeat(6,1fr);gap:5px;margin-bottom:7px}
.btn{background:#231f3b;border:1px solid #322d52;color:#fff;border-radius:10px;padding:6px 2px;font-size:10px;font-weight:700;text-align:center}
.btn.on{border-color:#22c55e;background:rgba(34,197,94,.2);color:#86efac}
.vol{display:flex;align-items:center;gap:8px;font-size:11px;color:#9ca3af;font-weight:700}
.vol input{flex:1;accent-color:#f59e0b}
.dsp{background:#282342;border:1px solid #3d3663;color:#fff;padding:4px 8px;border-radius:8px;font-size:10px;font-weight:800}
.modal{position:fixed;inset:0;background:#0d0b18;z-index:80;display:none;flex-direction:column;padding:14px}
.modal.open{display:flex}
.mhead{display:flex;justify-content:space-between;align-items:center;margin-bottom:10px}
.mhead h2{font-size:16px;font-weight:800}
.xbtn{background:#26223d;border:none;color:#fff;width:32px;height:32px;border-radius:50%;font-weight:800}
.sbox{display:flex;gap:7px;margin-bottom:9px}
.sbox input{flex:1;background:#1d1a30;border:1px solid #342f54;color:#fff;padding:9px 11px;border-radius:11px;font-size:13px;outline:none}
.pbtn{background:#7c5cff;border:none;color:#fff;padding:9px 13px;border-radius:11px;font-size:12px;font-weight:800}
.sbtn{background:#25213d;border:1px solid #383259;color:#fff;padding:8px 11px;border-radius:11px;font-size:12px;font-weight:700}
.list{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:7px;padding-bottom:20px}
.item{background:#1b182e;border:1px solid #2b2747;border-radius:12px;padding:10px;display:flex;justify-content:space-between;align-items:center;gap:8px}
.meta{overflow:hidden;flex:1}
.meta h4{font-size:13px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.meta p{font-size:11px;color:#9ca3af;margin-top:2px}
.badge{background:#312e81;color:#c7d2fe;padding:2px 5px;border-radius:5px;font-size:10px;margin-right:4px}
.act{border:none;border-radius:9px;padding:7px 9px;font-size:11px;font-weight:800;background:#3b82f6;color:#fff}
.topb{background:#f59e0b;color:#111}
.delb{background:#ef4444;color:#fff}
.log{background:#090812;border:1px solid #262240;border-radius:10px;padding:9px;font-family:monospace;font-size:11px;color:#86efac;flex:1;overflow-y:auto;white-space:pre-wrap;margin-top:8px}
</style>
</head>
<body>
<div id="toast" class="toast">Siap</div>
<div class="top">
  <div class="brand"><div class="logo">▶</div><span>iPLAY</span></div>
  <div class="pill" onclick="openConn()">
    <span id="dHttp" class="dot"></span>
    <span id="dWs" class="dot"></span>
    <span id="ipTxt">192.168.1.106</span>
  </div>
</div>
<div class="hero" onclick="openCat('songs')">
  <small>Y-OS KTV • DIRECT LAN</small>
  <h1>Database &amp; Remote STB</h1>
  <p id="heroSt">Menghubungkan ke STB...</p>
</div>
<div class="grid">
  <div class="tile c1" onclick="openCat('songs')"><h3>Songs</h3><p>Cari Judul di STB</p></div>
  <div class="tile c2" onclick="openCat('artists')"><h3>Artists</h3><p>Cari Penyanyi STB</p></div>
  <div class="tile c3" onclick="openCat('mysong')"><h3>MySong</h3><p>Lagu Custom 99xxxx</p></div>
  <div class="tile c4" onclick="openCat('charts')"><h3>Top Hits</h3><p>Katalog Populer</p></div>
  <div class="tile c5" onclick="openQueue()"><h3>Queue List</h3><p id="qCnt">0 antrean</p></div>
  <div class="tile c6" onclick="openYt()"><h3>YouTube</h3><p>NewPipe Search</p></div>
</div>
<div class="bar" onclick="openConn()">
  <div><h4>Pengaturan IP STB &amp; Log API</h4><span id="tgtTxt">HTTP :8080 • WS :8081</span></div>
  <span>⚙️</span>
</div>
<div class="dock">
  <div class="now">
    <div style="overflow:hidden">
      <div class="now-t" id="nowT">Menunggu sinkronisasi...</div>
      <div class="now-s" id="nowS">Ketuk SYNC untuk memuat lagu aktif</div>
    </div>
    <button class="sync" onclick="syncStb(true)">↻ SYNC</button>
  </div>
  <div class="ctrls">
    <button class="btn" onclick="openQueue()">📋<br>Queue</button>
    <button class="btn" id="bVoc" onclick="togVoc()">🎤<br>Mus/Voc</button>
    <button class="btn on" id="bPlay" onclick="togPlay()">⏯<br>Play</button>
    <button class="btn" onclick="doNext()">⏭<br>Next</button>
    <button class="btn" onclick="doReplay()">🔁<br>Replay</button>
    <button class="btn" id="bMute" onclick="togMute()">🔇<br>Mute</button>
  </div>
  <div class="vol">
    <span>🔊</span>
    <input type="range" id="vSl" min="0" max="100" value="60" onchange="setVol(this.value)" oninput="document.getElementById('vVal').textContent=this.value+'%'">
    <span id="vVal">60%</span>
    <button class="dsp" onclick="openDsp()">🎛 Mic/Key</button>
  </div>
</div>
<div id="modal" class="modal">
  <div class="mhead"><h2 id="mTitle">Menu</h2><button class="xbtn" onclick="closeM()">✕</button></div>
  <div id="mBody" style="display:flex;flex-direction:column;flex:1;overflow:hidden"></div>
</div>
<script>
if(window.NativeUi&&window.NativeUi.hideBanner)window.NativeUi.hideBanner();
const SID="a83a6a04d7d00429";
let S={ip:localStorage.getItem("stb_ip")||"192.168.1.106",http:false,ws:false,voc:false,play:true,mute:false,vol:60,mic:50,echo:50,tone:0,played:[],queue:[],songs:[],singers:[],q:"",page:1,rNext:localStorage.getItem("r_next")||"",rRep:localStorage.getItem("r_rep")||"",logs:[]};
let mType="";
function log(t){S.logs.unshift("["+new Date().toLocaleTimeString()+"] "+t);if(S.logs.length>70)S.logs.pop();const b=document.getElementById("logBox");if(b)b.textContent=S.logs.join("\n");}
function toast(m){const e=document.getElementById("toast");e.textContent=m;e.classList.add("show");clearTimeout(e._t);e._t=setTimeout(()=>e.classList.remove("show"),2200);}
function updDots(){document.getElementById("dHttp").className="dot "+(S.http?"on":"");document.getElementById("dWs").className="dot "+(S.ws?"on":"");document.getElementById("ipTxt").textContent=S.ip;document.getElementById("tgtTxt").textContent=`HTTP ${S.ip}:8080 (${S.http?"OK":"OFF"}) • WS :8081 (${S.ws?"OK":"OFF"})`;}
async function api(m,path,body,quiet){
  const url=`http://${S.ip}:8080${path}`,bs=body?JSON.stringify(body):"";
  if(!quiet)log(`${m} ${path} ${bs}`);
  if(window.NativeHttp){
    try{
      const r=JSON.parse(window.NativeHttp.request(m,url,bs));
      if(!quiet)log(`RES(${r.status}): ${String(r.body).slice(0,160)}`);
      if(r.ok&&r.body){S.http=true;updDots();return JSON.parse(r.body);}
    }catch(e){if(!quiet)log("ERR:"+e.message);}
    if(!quiet){S.http=false;updDots();}
    return null;
  }
  return null;
}
window.onNativeWsState=function(ok,info){S.ws=!!ok;log(info);updDots();};
window.onNativeWsMessage=function(raw){
  log("WS RX("+raw.length+"B): "+raw.slice(0,180));
  try{
    const j=JSON.parse(raw),fs=[],fa=[];
    walk(j,fs,fa,0);
    if(fa.length){S.singers=fa;if(mType==="artists")renderSingers();}
    if(fs.length){
      if(S.page>1&&S.songs.length){const ids=new Set(S.songs.map(x=>String(x.songId||x.id)));fs.forEach(x=>{if(!ids.has(String(x.songId||x.id)))S.songs.push(x);});}
      else S.songs=fs;
      if(["songs","mysong","charts","sSongs"].includes(mType))renderSongs();
    }
  }catch(e){}
};
function walk(n,fs,fa,d){
  if(!n||typeof n!=="object"||d>6)return;
  if(Array.isArray(n)){
    if(n.length&&typeof n[0]==="object"&&n[0]){
      if("songId" in n[0]||"songName" in n[0]||("annotation" in n[0]&&"singers" in n[0])){n.forEach(x=>fs.push(x));return;}
      if("singerId" in n[0]||"singerName" in n[0]){n.forEach(x=>fa.push(x));return;}
    }
    n.forEach(x=>walk(x,fs,fa,d+1));return;
  }
  Object.keys(n).forEach(k=>walk(n[k],fs,fa,d+1));
}
function connWs(){if(window.NativeWs)window.NativeWs.connect(S.ip,8081);}
async function syncStb(man){
  if(man)toast("Sync STB...");
  const r=await api("GET","/Api/VodList/GetAllData",null,!man);
  if(!r||!r.data){document.getElementById("heroSt").textContent=`Offline (${S.ip}:8080)`;return;}
  S.played=r.data.playedList||[];
  S.queue=(r.data.cloudList&&r.data.cloudList.length)?r.data.cloudList:(r.data.waitList||[]);
  document.getElementById("qCnt").textContent=S.queue.length+" antrean";
  document.getElementById("heroSt").textContent=`Online • ${S.queue.length} antrean • WS ${S.ws?"Aktif":"Menyambung"}`;
  if(S.played.length){
    const c=S.played[0],t=c.songName||c.annotation||"Lagu Aktif",sg=(c.singers&&c.singers[0]&&(c.singers[0].singerName||c.singers[0].annotation))||"KTV";
    document.getElementById("nowT").textContent="▶ "+t;
    document.getElementById("nowS").textContent=sg+" • ID "+(c.songId||"");
    if(c.customEffect){
      S.voc=!!c.customEffect.isOriginal;S.vol=Number(c.customEffect.volume??60);S.mic=Number(c.customEffect.micVolume??50);S.echo=Number(c.customEffect.echo??50);S.tone=Number(c.customEffect.tone??0);
      document.getElementById("bVoc").classList.toggle("on",S.voc);
      document.getElementById("vSl").value=S.vol;document.getElementById("vVal").textContent=S.vol+"%";
    }
  }
  if(mType==="queue")renderQueue();
  if(man)toast("Tersinkron!");
}
async function addSong(id,t,top){
  const sid=String(id);
  if(top){
    for(const c of [{p:"/Api/VodList/TopTask",b:{source:"TopSong"+SID,ids:[sid]}},{p:"/Api/VodList/AddTask",b:{source:"AddSong"+SID,ids:[sid],forceTop:true}}]){
      const r=await api("POST",c.p,c.b,false);if(r&&r.return_code===1){toast("⚡ Prioritas: "+t);setTimeout(()=>syncStb(false),400);return;}
    }
  }
  const r=await api("POST","/Api/VodList/AddTask",{source:"AddSong"+SID,ids:[sid]},false);
  if(r&&r.return_code===1){toast("+ Antrean: "+t);setTimeout(()=>syncStb(false),400);}
}
async function delSong(id){
  const r=await api("POST","/Api/VodList/DeleteTask",{source:"DelSong"+SID,ids:[String(id)]},false);
  if(r&&r.return_code===1){toast("Dihapus");setTimeout(()=>syncStb(false),400);}
}
async function togVoc(){S.voc=!S.voc;document.getElementById("bVoc").classList.toggle("on",S.voc);const r=await api("POST","/Api/Player/SetStatus",{originalState:S.voc},false);if(r&&r.return_code===1)toast(S.voc?"Vokal ON":"Musik Only");}
async function togPlay(){S.play=!S.play;document.getElementById("bPlay").classList.toggle("on",S.play);const r=await api("POST","/Api/Player/SetStatus",{playState:S.play},false);if(r&&r.return_code===1)toast(S.play?"Play":"Pause");}
async function setVol(v){S.vol=Number(v);await api("POST","/Api/Player/SetStatus",{volume:S.vol},false);}
async function togMute(){S.mute=!S.mute;document.getElementById("bMute").classList.toggle("on",S.mute);await api("POST","/Api/Player/SetStatus",{muteState:S.mute,volume:S.mute?0:S.vol},false);}
async function doNext(){
  const list=[{p:"/Api/VodList/Next",b:{source:"Next"+SID}},{p:"/Api/VodList/NextSong",b:{source:"Next"+SID}},{p:"/Api/VodList/CutSong",b:{source:"Cut"+SID}},{p:"/Api/Player/Next",b:{}},{p:"/Api/Player/CutSong",b:{}},{p:"/Api/Player/SetStatus",b:{cutState:true}},{p:"/Api/Player/SetStatus",b:{nextState:true}}];
  if(S.rNext){const s=JSON.parse(S.rNext),r=await api("POST",s.p,s.b,false);if(r&&r.return_code===1){toast("⏭ Next");setTimeout(()=>syncStb(false),500);return;}}
  for(const c of list){const r=await api("POST",c.p,c.b,false);if(r&&r.return_code===1){S.rNext=JSON.stringify(c);localStorage.setItem("r_next",S.rNext);toast("⏭ Next OK");setTimeout(()=>syncStb(false),500);return;}}
  toast("Cek Log API untuk Next");
}
async function doReplay(){
  const list=[{p:"/Api/Player/Replay",b:{}},{p:"/Api/Player/Restart",b:{}},{p:"/Api/VodList/Replay",b:{source:"Replay"+SID}},{p:"/Api/Player/SetStatus",b:{replayState:true}},{p:"/Api/Player/SetStatus",b:{isReplay:true}}];
  if(S.rRep){const s=JSON.parse(S.rRep),r=await api("POST",s.p,s.b,false);if(r&&r.return_code===1){toast("🔁 Replay");return;}}
  for(const c of list){const r=await api("POST",c.p,c.b,false);if(r&&r.return_code===1){S.rRep=JSON.stringify(c);localStorage.setItem("r_rep",S.rRep);toast("🔁 Replay OK");return;}}
  toast("Cek Log API untuk Replay");
}
async function searchSongs(q,pg){
  S.q=q;S.page=pg||1;if(S.page===1)S.songs=[];
  if(!S.ws)connWs();
  const r=await api("POST","/Api/Song/SearchSong",{sort:0,source:"SongsBySearch"+SID,itemCount:0,pageIndex:S.page,pageCapacity:30,getTotal:false,getKeyBoardStatus:true,keyboardType:0,keyBoardContent:q},false);
  if(r&&r.data){const fs=[];walk(r.data,fs,[],0);if(fs.length){S.songs=fs;renderSongs();return;}}
  setTimeout(()=>{if(S.songs.length===0&&q==="")searchSongs("a",1);else renderSongs();},900);
}
async function searchSingers(q){
  S.singers=[];if(!S.ws)connWs();
  const r=await api("POST","/Api/Song/SearchSinger",{sort:0,source:"ArtistBySearch"+SID,itemCount:0,pageIndex:1,pageCapacity:30,getTotal:false,getKeyBoardStatus:true,keyboardType:0,keyBoardContent:q,sortIndex:-1,areaIndex:-1},false);
  if(r&&r.data){const fa=[];walk(r.data,[],fa,0);if(fa.length){S.singers=fa;renderSingers();return;}}
  setTimeout(()=>{if(S.singers.length===0&&q==="")searchSingers("a");else renderSingers();},900);
}
async function bySinger(id,nm){
  mType="sSongs";S.songs=[];S.page=1;document.getElementById("mTitle").textContent=nm;
  document.getElementById("mBody").innerHTML=`<div id="rWrap" class="list"><p style="text-align:center;color:#9ca3af;padding:20px">Memuat lagu ${nm}...</p></div>`;
  await api("POST","/Api/Song/SearchSongBySinger",{sort:0,source:"SongsByArtist"+SID,pageIndex:1,pageCapacity:40,getTotal:false,getKeyBoardStatus:true,keyboardType:0,keyBoardContent:"",singerId:String(id)},false);
}
function renderSongs(){
  const w=document.getElementById("rWrap");if(!w)return;
  let l=S.songs;if(mType==="mysong"){const f=l.filter(x=>String(x.songId||x.id||"").startsWith("99"));if(f.length)l=f;}
  if(!l.length){w.innerHTML=`<p style="text-align:center;color:#9ca3af;padding:20px">Tidak ada hasil. Ketik kata kunci lain lalu tekan Cari.</p>`;return;}
  w.innerHTML=l.map(s=>{
    const id=s.songId||s.id||"",t=s.songName||s.annotation||"Song",sg=(s.singers&&s.singers[0]&&(s.singers[0].singerName||s.singers[0].annotation))||"KTV",st=String(t).replace(/'/g,"");
    return `<div class="item"><div class="meta"><h4><span class="badge">${id}</span>${t}</h4><p>${sg}</p></div><div style="display:flex;gap:5px"><button class="act topb" onclick="addSong('${id}','${st}',true)">Top</button><button class="act" onclick="addSong('${id}','${st}',false)">+Pilih</button></div></div>`;
  }).join("")+`<button class="sbtn" style="width:100%" onclick="searchSongs(S.q,S.page+1)">Halaman Berikutnya (${S.page+1})</button>`;
}
function renderSingers(){
  const w=document.getElementById("rWrap");if(!w)return;
  if(!S.singers.length){w.innerHTML=`<p style="text-align:center;color:#9ca3af;padding:20px">Penyanyi tidak ditemukan.</p>`;return;}
  w.innerHTML=S.singers.map(a=>{
    const id=a.singerId||a.id||"",nm=a.singerName||a.annotation||"Artist",sn=String(nm).replace(/'/g,"");
    return `<div class="item" onclick="bySinger('${id}','${sn}')"><div class="meta"><h4>${nm}</h4><p>ID: ${id}</p></div><button class="act">Lagu</button></div>`;
  }).join("");
}
function openCat(tp){
  mType=tp;document.getElementById("mTitle").textContent=tp==="artists"?"Cari Penyanyi STB":"Database Lagu STB";
  document.getElementById("mBody").innerHTML=`<div class="sbox"><input id="qIn" placeholder="Ketik kata kunci..." onkeydown="if(event.key==='Enter')goSearch()"><button class="pbtn" onclick="goSearch()">Cari</button></div><div id="rWrap" class="list"><p style="text-align:center;color:#9ca3af;padding:20px">Memuat dari STB...</p></div>`;
  document.getElementById("modal").classList.add("open");
  if(tp==="artists")searchSingers("");else searchSongs(tp==="mysong"?"99":"",1);
}
function goSearch(){const v=document.getElementById("qIn").value.trim();if(mType==="artists")searchSingers(v);else searchSongs(v,1);}
function openQueue(){mType="queue";document.getElementById("modal").classList.add("open");renderQueue();}
function renderQueue(){
  document.getElementById("mTitle").textContent="Antrean ("+S.queue.length+")";
  let h=`<div class="list">`;
  if(S.played[0]){const p=S.played[0];h+=`<div class="item" style="border-color:#22c55e"><div class="meta"><h4><span class="badge" style="background:#22c55e;color:#000">NOW</span>${p.songName||p.annotation}</h4><p>ID ${p.songId||""}</p></div><button class="act topb" onclick="doNext()">⏭ Next</button></div>`;}
  h+=S.queue.map((x,i)=>{const id=x.songId||x.id||"",t=x.songName||x.annotation||"",st=String(t).replace(/'/g,"");return `<div class="item"><div class="meta"><h4><span class="badge">#${i+1}</span>${t}</h4><p>ID ${id}</p></div><div style="display:flex;gap:5px"><button class="act topb" onclick="addSong('${id}','${st}',true)">Top</button><button class="act delb" onclick="delSong('${id}')">Hapus</button></div></div>`;}).join("")+`</div>`;
  document.getElementById("mBody").innerHTML=h;
}
function openDsp(){
  mType="dsp";document.getElementById("mTitle").textContent="Mic, Echo & Key";
  document.getElementById("mBody").innerHTML=`<div class="item" style="flex-direction:column;align-items:stretch"><p>Mic: <b id="lMic">${S.mic}%</b></p><input type="range" min="0" max="100" value="${S.mic}" oninput="document.getElementById('lMic').textContent=this.value+'%'" onchange="S.mic=+this.value;api('POST','/Api/Player/SetStatus',{micVolume:S.mic},false)"></div><div class="item" style="flex-direction:column;align-items:stretch"><p>Echo: <b id="lEc">${S.echo}%</b></p><input type="range" min="0" max="100" value="${S.echo}" oninput="document.getElementById('lEc').textContent=this.value+'%'" onchange="S.echo=+this.value;api('POST','/Api/Player/SetStatus',{echo:S.echo},false)"></div><div class="item" style="flex-direction:column;align-items:stretch"><p>Key / Pitch: <b id="lTn">${S.tone}</b></p><div style="display:flex;gap:8px;margin-top:6px"><button class="sbtn" style="flex:1" onclick="S.tone=Math.max(-5,S.tone-1);document.getElementById('lTn').textContent=S.tone;api('POST','/Api/Player/SetStatus',{tone:S.tone},false)">♭ -1</button><button class="sbtn" style="flex:1" onclick="S.tone=0;document.getElementById('lTn').textContent=0;api('POST','/Api/Player/SetStatus',{tone:0},false)">0</button><button class="sbtn" style="flex:1" onclick="S.tone=Math.min(5,S.tone+1);document.getElementById('lTn').textContent=S.tone;api('POST','/Api/Player/SetStatus',{tone:S.tone},false)">♯ +1</button></div></div>`;
  document.getElementById("modal").classList.add("open");
}
function openYt(){
  mType="yt";document.getElementById("mTitle").textContent="YouTube Karaoke";
  document.getElementById("mBody").innerHTML=`<div class="sbox"><input id="ytIn" placeholder="Cari judul YouTube..." onkeydown="if(event.key==='Enter')goYt()"><button class="pbtn" onclick="goYt()">Cari</button></div><div id="rWrap" class="list"></div>`;
  document.getElementById("modal").classList.add("open");
}
async function goYt(){
  const q=document.getElementById("ytIn").value.trim(),w=document.getElementById("rWrap");if(!q)return;
  w.innerHTML=`<p style="text-align:center;color:#9ca3af;padding:20px">Mencari...</p>`;
  for(const u of [`https://pipedapi.kavin.rocks/search?q=${encodeURIComponent(q+" karaoke")}&filter=videos`,`https://pipedapi.adminforge.de/search?q=${encodeURIComponent(q+" karaoke")}&filter=videos`]){
    try{const d=await (await fetch(u)).json();if(d&&d.items&&d.items.length){w.innerHTML=d.items.slice(0,15).map(v=>{const id=(v.url||"").split("v=")[1]||"",st=String(v.title||"").replace(/'/g,"");return `<div class="item"><div class="meta"><h4><span class="badge" style="background:#dc2626;color:#fff">YT</span>${v.title}</h4><p>${v.uploaderName||""}</p></div><button class="act" onclick="addSong('${id}','${st}',false)">+Putar</button></div>`;}).join("");return;}}catch(e){}
  }
  w.innerHTML=`<p style="text-align:center;color:#9ca3af;padding:20px">Gagal memuat YouTube.</p>`;
}
function openConn(){
  mType="conn";document.getElementById("mTitle").textContent="IP STB & Log API";
  document.getElementById("mBody").innerHTML=`<div class="sbox"><input id="ipIn" value="${S.ip}"><button class="pbtn" onclick="S.ip=document.getElementById('ipIn').value.trim();localStorage.setItem('stb_ip',S.ip);connWs();syncStb(true)">Simpan</button></div><div style="display:flex;gap:7px"><button class="sbtn" style="flex:1" onclick="syncStb(true)">↻ Sync HTTP</button><button class="sbtn" style="flex:1" onclick="connWs()">🔌 Reconnect WS</button></div><div id="logBox" class="log">${S.logs.join("\n")}</div>`;
  document.getElementById("modal").classList.add("open");
}
function closeM(){mType="";document.getElementById("modal").classList.remove("open");}
connWs();syncStb(false);setInterval(()=>syncStb(false),4500);
</script>
</body>
</html>
