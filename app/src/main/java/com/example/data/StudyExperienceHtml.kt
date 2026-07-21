package com.example.data

import java.util.Base64

/**
 * Offline study experience rendered from one Markdown source.
 *
 * The map intentionally uses the bundled Markmap runtime. Keeping the renderer identical to the
 * desktop reference prevents dense documents from collapsing into a hand-laid-out column.
 */
object StudyExperienceHtml {
    fun render(markdown: String, title: String): String {
        val markdownBase64 = Base64.getEncoder().encodeToString(markdown.toByteArray(Charsets.UTF_8))
        val titleBase64 = Base64.getEncoder().encodeToString(title.toByteArray(Charsets.UTF_8))
        return """<!doctype html>
<html lang="zh-Hans">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=5,user-scalable=yes,viewport-fit=cover">
  <title>${title.htmlEscape()}</title>
  <script src="d3.min.js"></script>
  <script src="markmap-view.js"></script>
  <script src="markmap-lib.js"></script>
  <style>
    :root{
      --map-bg:#f7f1e6;--map-panel:#fffaf0;--ink:#1c1915;--bone:#c9c0a8;
      --muted:#8a7d68;--red:#c8322a;--review-red:#d62828;--line:rgba(28,25,21,.14);
      --serif:'Noto Serif SC','Songti SC','STSong','SimSun',serif;
      --mono:'JetBrains Mono',ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;
      --ease:cubic-bezier(.18,.62,.18,1)
    }
    *{box-sizing:border-box}
    html,body{margin:0;width:100%;height:100%;overflow:hidden;background:var(--map-bg);color:var(--ink);font:400 16px/1.75 var(--serif)}
    button{font-family:var(--mono)}
    .grain{position:fixed;inset:0;pointer-events:none;z-index:100;opacity:.035;mix-blend-mode:multiply;background-image:url("data:image/svg+xml;utf8,<svg viewBox='0 0 180 180' xmlns='http://www.w3.org/2000/svg'><filter id='n'><feTurbulence type='fractalNoise' baseFrequency='.85' numOctaves='3' seed='7'/></filter><rect width='100%25' height='100%25' filter='url(%23n)'/></svg>")}
    .map-chrome,.review-chrome{position:fixed;left:0;right:0;top:0;z-index:70;height:58px;display:flex;align-items:center;justify-content:space-between;gap:12px;padding:0 16px;background:rgba(247,241,230,.92);border-bottom:1px solid var(--line);backdrop-filter:blur(12px)}
    .brand{min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;font:500 10px/1 var(--mono);letter-spacing:.16em;text-transform:uppercase}
    .brand em{font-family:Georgia,serif;font-weight:300;text-transform:none;opacity:.55;letter-spacing:.04em}
    .tools{display:flex;gap:6px;align-items:center;flex:0 0 auto}
    .tool{height:34px;border:1px solid var(--line);background:transparent;color:var(--ink);padding:0 10px;font:500 10px/32px var(--mono);letter-spacing:.08em;white-space:nowrap}
    .tool:active,.tool.active{background:var(--ink);color:var(--map-bg)}
    .view{position:fixed;inset:58px 0 0;display:none}.view.open{display:block}
    .map-shell{overflow:hidden;background:radial-gradient(circle at 50% 48%,rgba(200,50,42,.08),transparent 34%),radial-gradient(circle at 15% 15%,rgba(184,138,58,.12),transparent 26%),var(--map-bg)}
    #mindmap{display:block;width:100%;height:100%;touch-action:none;-webkit-user-select:none;user-select:none}
    #mindmap .markmap-node text{font-family:var(--serif);font-size:15px;fill:#1c1915}
    #mindmap .markmap-node circle{stroke:var(--red);fill:#fffaf0}
    #mindmap .markmap-link{stroke-opacity:.56}
    .zoom-dock{position:absolute;right:12px;bottom:14px;z-index:8;display:flex;align-items:center;background:rgba(255,250,240,.94);border:1px solid var(--line);box-shadow:0 8px 28px rgba(28,25,21,.12)}
    .zoom-dock button{width:42px;height:42px;border:0;background:transparent;color:var(--ink);font-size:20px}.zoom-dock output{width:54px;text-align:center;font:600 10px/1 var(--mono);color:var(--muted)}
    .fallback{display:none;position:absolute;inset:0;align-items:center;justify-content:center;padding:24px;color:#5f574b;text-align:center;background:var(--map-bg);z-index:10}.fallback.show{display:flex}
    .review-view{inset:0;overflow:auto;background:#0a0a0a;color:#fafaf7;scroll-behavior:smooth}
    .review-progress{position:fixed;top:0;left:0;right:0;height:2px;z-index:82}.review-progress i{display:block;height:100%;width:var(--p,0%);background:linear-gradient(90deg,var(--review-red),#a91d1d);box-shadow:0 0 18px rgba(214,40,40,.38)}
    .review-chrome{height:auto;padding:22px 24px;background:transparent;border:0;color:#fafaf7;pointer-events:none}.review-chrome>*{pointer-events:auto}.review-chrome .brand{color:#fafaf7}.review-chrome .tool{border-color:currentColor;color:#fafaf7}.review-chrome .tool:active{background:#fafaf7;color:#0a0a0a}
    .toc-overlay{position:fixed;inset:0;z-index:90;display:none;padding:90px 8vw 70px;overflow:auto;background:#0a0a0a}.toc-overlay.open{display:block}.toc-close{position:absolute;right:24px;top:24px;border:0;background:transparent;color:#fafaf7;font:500 11px/1 var(--mono);letter-spacing:.16em}.toc-grid{max-width:1000px;margin:auto;display:grid;grid-template-columns:1fr 1fr;gap:0 50px}.toc-grid a{display:flex;gap:16px;align-items:baseline;padding:16px 0;border-bottom:1px solid rgba(250,250,247,.12);color:#fafaf7;text-decoration:none;font:600 22px/1.35 var(--serif)}.toc-grid a span{min-width:38px;color:#8a8473;font:400 10px/1 var(--mono);letter-spacing:.12em}
    .review-hero{min-height:58vh;padding:110px max(24px,5vw) 72px;position:relative;display:flex;align-items:flex-end;overflow:hidden;border-bottom:1px solid var(--review-red)}.ghost{position:absolute;right:-6vw;bottom:-16vh;color:transparent;-webkit-text-stroke:1px rgba(250,250,247,.055);font:900 clamp(280px,44vw,680px)/.85 var(--serif);user-select:none}.hero-body{position:relative;z-index:2;max-width:1180px;width:100%;margin:0 auto}.kicker{display:flex;align-items:center;gap:14px;margin:0 0 24px;color:var(--review-red);font:500 10px/1 var(--mono);letter-spacing:.28em;text-transform:uppercase}.kicker:before{content:'';width:34px;height:1px;background:currentColor}.review-hero h1{max-width:980px;margin:0;font:800 clamp(42px,11vw,92px)/1.04 var(--serif);letter-spacing:0}.hero-actions{display:flex;gap:10px;flex-wrap:wrap;margin-top:28px}.hero-actions button{border:1px solid var(--review-red);color:var(--review-red);background:transparent;padding:11px 14px;font:500 10px/1 var(--mono);letter-spacing:.12em}
    .ticker{position:absolute;left:0;right:0;bottom:0;height:48px;display:flex;align-items:center;border-top:1px solid var(--review-red);background:rgba(10,10,10,.82);overflow:hidden;z-index:4}.ticker-tag{position:relative;z-index:2;flex:0 0 auto;height:100%;display:flex;align-items:center;background:var(--review-red);padding:0 18px;font:600 9px/1 var(--mono);letter-spacing:.2em;white-space:nowrap}.ticker-track{position:relative;z-index:1;display:flex;gap:42px;white-space:nowrap;animation:marquee 42s linear infinite;padding-left:44px;color:rgba(250,250,247,.82);font-size:13px}@keyframes marquee{to{transform:translateX(-50%)}}
    .review-main{max-width:1120px;margin:auto;padding:64px 24px 110px}.memo-flow{display:grid;grid-template-columns:minmax(0,1fr);gap:14px}.memo-flow>p,.memo-flow>ul{margin:0;padding:22px 24px;border:1px solid rgba(250,250,247,.12);background:rgba(255,255,255,.025);color:var(--bone);font-size:17px;line-height:1.92}.memo-flow .chapter-title{margin:34px 0 0;padding:13px 4px;border:0;border-bottom:1px solid rgba(214,40,40,.5);background:transparent;color:var(--review-red);font:600 12px/1.4 var(--mono);letter-spacing:.08em}.memo-flow .chapter-title:first-child{margin-top:0}.chapter-title strong{font:inherit}.memo-flow .section-title{margin-top:34px;padding:42px 12px 24px;background:transparent;border-color:transparent;border-top:1px solid var(--review-red);color:#fafaf7}.section-title strong{font:800 clamp(30px,5vw,54px)/1.18 var(--serif)}.memo-flow .knowledge-title{padding:25px 24px 8px;border:0;background:transparent;color:#fafaf7;font:700 22px/1.35 var(--serif)}.memo-flow .detail-title{padding:18px 24px 5px;border:0;background:transparent;color:#fafaf7;font:700 18px/1.4 var(--serif)}.memo-flow .bullet{position:relative;padding-left:42px}.memo-flow .bullet:before{content:'—';position:absolute;left:20px;color:var(--review-red)}.memo-flow .depth-1{margin-left:22px}.memo-flow .depth-2{margin-left:44px}.memo-flow code{font-family:var(--mono);color:#fafaf7}.memo-flow strong{color:#fafaf7}.memo-flow img{display:block;width:auto;max-width:100%;height:auto;margin:4px auto;border:1px solid rgba(250,250,247,.18);background:#f1ede4}.media-note{color:#b88a3a!important;border-color:rgba(184,138,58,.42)!important}.review-coda{padding:60px 24px;text-align:center;border-top:1px solid rgba(250,250,247,.12);color:#8a8473;font:400 11px/1.7 var(--mono);letter-spacing:.12em;text-transform:uppercase}
    .source-panel{display:none;position:fixed;z-index:95;inset:58px 0 0 auto;width:min(560px,94vw);background:var(--map-panel);border-left:1px solid var(--line);box-shadow:-20px 0 70px rgba(28,25,21,.2);flex-direction:column}.source-panel.open{display:flex}.source-panel h2{margin:0;padding:18px 18px 12px;font:800 20px/1.2 var(--serif)}.source-panel pre{flex:1;margin:0;padding:12px 18px 24px;overflow:auto;white-space:pre-wrap;color:#5f574b;font:400 12px/1.65 var(--mono)}
    @media(max-width:680px){.map-chrome{padding:0 8px}.map-chrome .brand{max-width:31vw}.tools{gap:4px}.tool{padding:0 7px;font-size:9px;letter-spacing:.02em}.review-chrome{padding:18px}.toc-grid{grid-template-columns:1fr}.review-hero{min-height:50vh;padding:92px 18px 68px}.review-hero h1{font-size:clamp(38px,12vw,64px)}.ticker-track{animation:none;padding-left:24px;overflow:hidden}.review-main{padding:44px 14px 82px}.memo-flow>p,.memo-flow>ul{padding:17px 16px;font-size:16px}.memo-flow .chapter-title{margin-top:24px;padding:11px 4px}.memo-flow .section-title{margin-top:28px;padding:34px 6px 20px}.memo-flow .knowledge-title{padding:22px 8px 6px;font-size:21px}.memo-flow .detail-title{padding:18px 8px 4px}.memo-flow .depth-1{margin-left:10px}.memo-flow .depth-2{margin-left:20px}}
  </style>
</head>
<body>
  <div class="grain"></div>
  <header class="map-chrome" id="mapChrome"><div class="brand"><span id="mapBrand">mindmap</span> / <em>markdown · markmap</em></div><div class="tools"><button class="tool" id="reviewBtn">复习页</button><button class="tool" id="fitBtn">适配</button><button class="tool" id="sourceBtn">源码</button></div></header>
  <main class="view map-shell open" id="mapView"><svg id="mindmap" aria-label="Markdown 思维导图"></svg><div class="zoom-dock"><button id="zoomOut" aria-label="缩小">−</button><output id="zoomValue">100%</output><button id="zoomIn" aria-label="放大">+</button></div><div class="fallback" id="fallback">本地 Markmap 资源加载失败，请打开源码查看完整内容。</div></main>
  <section class="view review-view" id="reviewView"><div class="review-progress"><i id="progressBar"></i></div><header class="review-chrome"><div class="brand"><span id="reviewBrand">study review</span> / <em>review notes</em></div><button class="tool" id="openToc">索引 ↗</button></header><nav class="toc-overlay" id="tocOverlay"><button class="toc-close" id="closeToc">关闭 ✕</button><div class="toc-grid" id="tocGrid"></div></nav><section class="review-hero" id="reviewTop"><div class="ghost">记</div><div class="hero-body"><div class="kicker">docx export · ai study review</div><h1 id="reviewTitle"></h1><div class="hero-actions"><button id="mapBtn">Markdown 思维导图</button></div></div><div class="ticker"><div class="ticker-tag">BEING ORGANIZED</div><div class="ticker-track" id="tickerTrack"></div></div></section><main class="review-main"><article class="memo-flow" id="reviewContent"></article></main><footer class="review-coda">SOURCE DOCUMENT TO MARKDOWN TO REVIEW</footer></section>
  <aside class="source-panel" id="sourcePanel"><h2>Markdown 思维导图源</h2><pre id="mdSource"></pre></aside>
  <script>
    const decode=function(value){const bytes=Uint8Array.from(atob(value),function(c){return c.charCodeAt(0)});return new TextDecoder('utf-8').decode(bytes)};
    const md=decode('$markdownBase64'),fallbackTitle=decode('$titleBase64');
    const mapMd=md.replace(/^---[\s\S]*?---\s*/,'').replace(/<!--[^]*?-->/g,'').trim();
    const pageTitle=((mapMd.match(/^#\s+(.+)$/m)||[])[1]||fallbackTitle||'学习资料').trim(),reviewTitle=pageTitle.replace(/\s*思维导图\s*$/,'')||pageTitle;
    document.getElementById('mdSource').textContent=md;document.getElementById('mapBrand').textContent=pageTitle;document.getElementById('reviewBrand').textContent=reviewTitle;document.getElementById('reviewTitle').textContent=reviewTitle;
    const svg=document.getElementById('mindmap');let mm=null,viewMode='map',fitTimers=[];const VIEW={minScale:.12,maxScale:4,margin:32};
    function esc(value){const el=document.createElement('div');el.textContent=value;return el.innerHTML}
    function clean(value){return value.replace(/<!--.*?-->/g,'').trim()}
    function setZoomLabel(value){document.getElementById('zoomValue').textContent=Math.round(value*100)+'%'}
    function fitMap(){if(!mm)return;const box=svg.getBoundingClientRect(),rect=mm.state&&mm.state.rect;if(!rect||!box.width||!box.height)return;const width=Math.max(1,rect.x2-rect.x1),height=Math.max(1,rect.y2-rect.y1),k=Math.max(VIEW.minScale,Math.min(1,Math.min((box.width-VIEW.margin*2)/width,(box.height-VIEW.margin*2)/height))),x=(box.width-width*k)/2-rect.x1*k,y=(box.height-height*k)/2-rect.y1*k;d3.select(svg).transition().duration(260).call(mm.zoom.transform,d3.zoomIdentity.translate(x,y).scale(k))}
    function cancelPendingFits(){fitTimers.forEach(clearTimeout);fitTimers=[]}
    function stableFit(){cancelPendingFits();fitMap();[120,420,900].forEach(function(delay){fitTimers.push(setTimeout(fitMap,delay))})}
    function zoomBy(factor){if(!mm)return;d3.select(svg).transition().duration(180).call(mm.zoom.scaleBy,factor)}
    async function renderMindmap(){try{if(!window.markmap||!window.markmap.Transformer||!window.markmap.Markmap)throw new Error('markmap unavailable');const transformer=new window.markmap.Transformer(),result=transformer.transform(mapMd),assets=transformer.getUsedAssets(result.features);if(assets.styles)window.markmap.loadCSS(assets.styles);if(assets.scripts)await window.markmap.loadJS(assets.scripts);mm=window.markmap.Markmap.create('#mindmap',{autoFit:false,duration:320,colorFreezeLevel:2,maxWidth:300,maxInitialScale:1,fitRatio:.9,initialExpandLevel:2,zoom:true,pan:true,scrollForPan:true,nodeMinHeight:20,spacingHorizontal:80,spacingVertical:8},result.root);mm.zoom.scaleExtent([VIEW.minScale,VIEW.maxScale]).filter(function(event){if(event.type==='dblclick')return false;if(event.type==='wheel')return event.ctrlKey&&!event.button;return !event.button});d3.select(svg).on('dblclick.zoom',null);const originalZoom=mm.handleZoom.bind(mm);mm.zoom.on('zoom',function(event){originalZoom(event);setZoomLabel(event.transform.k)});stableFit()}catch(error){document.getElementById('fallback').classList.add('show')}}
    function inline(value){return esc(value).replace(/\*\*([^*]+)\*\*/g,'<strong>'+'$'+'1</strong>').replace(/`([^`]+)`/g,'<code>'+'$'+'1</code>')}
    function renderReview(){const lines=mapMd.split(/\r?\n/),toc=[],body=[];let index=0;lines.forEach(function(raw){if(!raw.trim())return;const heading=raw.match(/^(#{1,6})\s+(.+)/);if(heading){const level=heading[1].length,text=clean(heading[2]);if(level===1)return;const id='section-'+index++;if(level<=3)toc.push({id:id,title:text,level:level});const cls=level===2?'chapter-title':level===3?'section-title':level===4?'knowledge-title':'detail-title';body.push('<p class="'+cls+'" id="'+id+'"><strong>'+inline(text)+'</strong></p>');return}const bullet=raw.match(/^(\s*)[-*+]\s+(.+)/),value=clean(bullet?bullet[2]:raw);if(!value)return;const depth=bullet?Math.min(2,Math.floor(bullet[1].replace(/\t/g,'  ').length/2)):0,image=value.match(/^!\[([^\]]*)\]\(([^)]+)\)/);if(image){body.push('<p class="media-note">原始图片：'+esc(image[1]||image[2])+'<br><code>'+esc(image[2])+'</code></p>')}else{body.push('<p class="'+(bullet?'bullet depth-'+depth:'')+'">'+inline(value)+'</p>')}});document.getElementById('reviewContent').innerHTML=body.join('');document.getElementById('tocGrid').innerHTML=toc.map(function(item,i){return '<a href="#'+item.id+'"><span>'+String(i+1).padStart(2,'0')+'</span>'+esc(item.title)+'</a>'}).join('');const topics=toc.filter(function(item){return item.level===3});const ticker=(topics.length?topics:toc).map(function(item){return '<span>'+esc(item.title)+'</span>'}).join('');document.getElementById('tickerTrack').innerHTML=ticker+ticker}
    function setMode(mode){viewMode=mode==='review'?'review':'map';document.getElementById('mapView').classList.toggle('open',viewMode==='map');document.getElementById('mapChrome').style.display=viewMode==='map'?'flex':'none';document.getElementById('reviewView').classList.toggle('open',viewMode==='review');document.getElementById('sourcePanel').classList.remove('open');if(viewMode==='map')setTimeout(stableFit,80)}
    svg.addEventListener('pointerdown',cancelPendingFits,{passive:true});svg.addEventListener('touchstart',cancelPendingFits,{passive:true});document.getElementById('fitBtn').onclick=stableFit;document.getElementById('zoomOut').onclick=function(){zoomBy(.8)};document.getElementById('zoomIn').onclick=function(){zoomBy(1.25)};document.getElementById('reviewBtn').onclick=function(){setMode('review')};document.getElementById('mapBtn').onclick=function(){setMode('map')};document.getElementById('sourceBtn').onclick=function(){document.getElementById('sourcePanel').classList.toggle('open')};document.getElementById('openToc').onclick=function(){document.getElementById('tocOverlay').classList.add('open')};document.getElementById('closeToc').onclick=function(){document.getElementById('tocOverlay').classList.remove('open')};document.getElementById('tocGrid').onclick=function(event){if(event.target.closest('a'))document.getElementById('tocOverlay').classList.remove('open')};
    const reviewView=document.getElementById('reviewView');reviewView.addEventListener('scroll',function(){const max=reviewView.scrollHeight-reviewView.clientHeight,p=max>0?reviewView.scrollTop/max*100:0;document.getElementById('progressBar').style.setProperty('--p',p+'%')},{passive:true});window.addEventListener('resize',function(){clearTimeout(window.__fitTimer);window.__fitTimer=setTimeout(fitMap,180)});
    renderReview();renderMindmap();window.setMode=setMode;
  </script>
</body>
</html>"""
    }

    private fun String.htmlEscape(): String = replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
