package com.example.data

object StudyReviewHtml {
    fun render(markdown: String, title: String): String {
        val encoded = markdown
            .replace("\\", "\\\\")
            .replace("`", "\\`")
            .replace("${'$'}", "\\${'$'}")
        return """<!doctype html>
<html lang="zh-Hans">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
  <title>${title.htmlEscape()}</title>
  <script src="d3.min.js"></script>
  <script src="markmap-view.js"></script>
  <script src="markmap-lib.js"></script>
  <style>
    :root{--bg:#f7f1e6;--panel:#fffaf0;--paper:#1c1915;--bone:#5f574b;--muted:#8a7d68;--red:#c8322a;--line:rgba(28,25,21,.14);--serif:'Noto Serif SC','Songti SC',serif;--mono:ui-monospace,monospace}
    *{box-sizing:border-box}html,body{margin:0;height:100%;background:var(--bg);color:var(--paper);font:400 15px/1.7 var(--serif)}body{overflow:hidden}
    header{position:fixed;inset:0 0 auto 0;z-index:20;min-height:64px;display:flex;align-items:center;justify-content:space-between;gap:12px;padding:10px 16px;background:rgba(247,241,230,.94);backdrop-filter:blur(12px);border-bottom:1px solid var(--line)}
    header h1{margin:0;max-width:42vw;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;font:800 20px/1.2 var(--serif)}.tools{display:flex;gap:6px;align-items:center;justify-content:flex-end;flex-wrap:wrap}
    button{border:1px solid var(--line);background:transparent;color:var(--paper);padding:8px 9px;font:500 10px/1 var(--mono);cursor:pointer}button:active,button.active{background:var(--paper);color:var(--bg)}
    .stage{height:100%;min-height:100vh;padding-top:64px}.map-shell{position:relative;height:calc(100vh - 64px);min-height:520px;background:radial-gradient(circle at 50% 48%,rgba(200,50,42,.08),transparent 34%),radial-gradient(circle at 15% 15%,rgba(184,138,58,.12),transparent 26%),var(--bg)}
    #mindmap{display:block;width:100%;height:calc(100vh - 64px);min-height:520px;touch-action:none}#mindmap .markmap-node text{font-size:15px;fill:var(--paper)}#mindmap .markmap-link{stroke:rgba(200,50,42,.42)}#mindmap .markmap-node circle{stroke:var(--red);fill:var(--panel)}
    .review{position:absolute;inset:0;display:none;overflow:auto;padding:14px 12px 40px}.review.open{display:block}.toc{position:sticky;top:0;z-index:3;display:flex;gap:7px;overflow-x:auto;margin:0 0 14px;padding:2px 0 10px;background:var(--bg);scrollbar-width:none}.toc a{display:block;flex:0 0 auto;max-width:220px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;padding:8px 10px;border:1px solid var(--line);background:rgba(255,250,240,.9);color:var(--paper);text-decoration:none;font-size:12px;font-weight:700}
    .chapters{display:block}.chapter{display:block;min-height:220px;margin:0 0 14px;background:var(--panel);border:1px solid var(--line);padding:17px;box-shadow:0 14px 38px rgba(28,25,21,.09)}.chapter h2{display:block;margin:0 0 12px;color:var(--red);font:800 22px/1.25 var(--serif)}.chapter h3,.chapter h4,.chapter h5{display:block!important;visibility:visible;margin:16px 0 6px;font:750 17px/1.3 var(--serif);color:var(--paper)}.chapter h4,.chapter h5{margin:12px 0 4px;font-size:15px}.chapter p{display:block!important;visibility:visible;margin:5px 0;color:var(--bone);white-space:pre-wrap}.chapter .leaf{padding:7px 0 7px 12px;border-left:2px solid rgba(200,50,42,.32)}
    aside{display:none;position:fixed;right:0;top:64px;bottom:0;z-index:30;width:min(520px,94vw);background:var(--panel);border-left:1px solid var(--line);box-shadow:-24px 0 80px rgba(28,25,21,.16);flex-direction:column}aside.open{display:flex}aside h2{margin:0;padding:16px 18px 10px;font:800 21px/1.2 var(--serif)}pre{flex:1;margin:0;padding:14px 18px;overflow:auto;white-space:pre-wrap;color:var(--bone);font:400 12px/1.65 var(--mono)}
    .fallback{display:none;position:absolute;inset:0;align-items:center;justify-content:center;padding:24px;text-align:center;color:var(--bone)}.fallback.show{display:flex}
    @media(max-width:600px){header{align-items:flex-start}header h1{max-width:34vw;font-size:17px}.tools{gap:4px}.tools button{padding:8px 6px}.chapters{grid-template-columns:1fr}.review{padding:12px 10px 32px}}
  </style>
</head>
<body>
  <header><h1>${title.htmlEscape()}</h1><div class="tools"><button id="viewBtn">卡片阅览</button><button id="fitBtn">适配</button><button id="toggleBtn">展开/收起</button><button id="sourceBtn">Markdown 来源</button></div></header>
  <main class="stage"><section class="map-shell"><svg id="mindmap"></svg><div class="review" id="review"><nav class="toc" id="toc"></nav><div class="chapters" id="chapters"></div></div><div class="fallback" id="fallback">本地 Markmap 资源加载失败，可切换到复习页面或 Markdown 来源查看完整内容。</div></section></main>
  <aside id="sourcePanel"><h2>Markdown 思维导图源</h2><pre id="mdSource"></pre></aside>
  <script>
    const md=`$encoded`;
    document.getElementById('mdSource').textContent=md;
    let mm=null,root=null,viewMode='map',expanded=false;
    const VIEW={minScale:.22,maxScale:2.4,margin:56};
    function fitMap(){if(!mm)return;const svg=document.getElementById('mindmap'),box=svg.getBoundingClientRect(),rect=mm.state&&mm.state.rect;if(!rect||!box.width||!box.height)return;const nw=Math.max(1,rect.x2-rect.x1),nh=Math.max(1,rect.y2-rect.y1),k=Math.max(VIEW.minScale,Math.min(.9,Math.min((box.width-VIEW.margin*2)/nw,(box.height-VIEW.margin*2)/nh))),x=VIEW.margin-rect.x1*k,y=VIEW.margin-rect.y1*k;d3.select(svg).transition().duration(260).call(mm.zoom.transform,d3.zoomIdentity.translate(x,y).scale(k))}
    function stableFit(){fitMap();setTimeout(fitMap,120);setTimeout(fitMap,360);setTimeout(fitMap,850)}
    async function renderMindmap(){try{if(!window.markmap||!window.markmap.Transformer||!window.markmap.Markmap)throw Error('markmap unavailable');const mapMd=md.replace(/^---[\\s\\S]*?---\\s*/,'').replace(/<!--[\\s\\S]*?-->/g,'');const transformer=new window.markmap.Transformer(),result=transformer.transform(mapMd);root=result.root;mm=window.markmap.Markmap.create('#mindmap',{autoFit:false,duration:360,colorFreezeLevel:2,maxWidth:340,initialExpandLevel:2,zoom:true,pan:true,scrollForPan:true,nodeMinHeight:20},root);mm.zoom.scaleExtent([VIEW.minScale,VIEW.maxScale]);stableFit()}catch(error){document.getElementById('fallback').classList.add('show')}}
    let customSvg=null,customCanvas=null,customNatural={w:1000,h:700},customScale=1,customX=0,customY=0,customMaxDepth=0,customLastX=0,customLastY=0,customPinchDistance=0,customPinchScale=1;const customPointers=new Map();
    function customVisible(node){return node.collapsed?[]:node.children}
    function customMeasure(node){const children=customVisible(node);if(!children.length){node.height=42;return 42}node.height=Math.max(42,children.reduce((sum,child)=>sum+customMeasure(child),0));return node.height}
    function customPlace(node,depth,top){node.depth=depth;node.x=depth*270;customMaxDepth=Math.max(customMaxDepth,depth);const children=customVisible(node);if(!children.length){node.y=top+node.height/2;return}let cursor=top+(node.height-children.reduce((sum,child)=>sum+child.height,0))/2;children.forEach(child=>{customPlace(child,depth+1,cursor);cursor+=child.height});node.y=top+node.height/2}
    function customWrap(value){const chars=[...value],lines=[];for(let i=0;i<chars.length;i+=26)lines.push(chars.slice(i,i+26).join(''));return lines.slice(0,4)}
    function customSvgElement(tag,attrs,parent){const e=document.createElementNS('http://www.w3.org/2000/svg',tag);Object.keys(attrs).forEach(key=>e.setAttribute(key,attrs[key]));parent.appendChild(e);return e}
    function customApply(){if(customCanvas)customCanvas.setAttribute('transform','translate('+customX+','+customY+') scale('+customScale+')')}
    function customFit(){if(!customSvg||!customCanvas)return;const box=customSvg.getBoundingClientRect();if(!box.width||!box.height)return;customScale=Math.max(.25,Math.min(1.1,Math.min((box.width-48)/customNatural.w,(box.height-48)/customNatural.h)));customX=(box.width-customNatural.w*customScale)/2;customY=(box.height-customNatural.h*customScale)/2;customApply()}
    function customRender(){if(!customSvg||!root)return;customSvg.innerHTML='';customCanvas=customSvgElement('g',{},customSvg);customMaxDepth=0;customMeasure(root);customPlace(root,0,0);customNatural={w:Math.max(800,customMaxDepth*270+250),h:Math.max(520,root.height+48)};const colors=['#c8322a','#3a7d67','#b27b28','#6b55a5','#3f6f99'];function draw(node){customVisible(node).forEach(child=>{customSvgElement('path',{d:'M'+(node.x+238)+','+node.y+' C'+(node.x+318)+','+node.y+' '+(child.x-80)+','+child.y+' '+child.x+','+child.y,stroke:colors[Math.min(child.depth,4)],'stroke-width':'2.2',fill:'none','stroke-linecap':'round'},customCanvas);draw(child)});const g=customSvgElement('g',{transform:'translate('+node.x+','+node.y+')'},customCanvas);const lines=customWrap(node.title),text=customSvgElement('text',{x:'8',y:String(-(lines.length-1)*8),'font-size':node.depth<2?'17':'14','font-weight':node.depth<2?'700':'500',fill:colors[Math.min(node.depth,4)]},g);lines.forEach((line,index)=>{const span=customSvgElement('tspan',{x:'8',dy:index===0?'0':'17'},text);span.textContent=line});if(node.children.length)customSvgElement('circle',{cx:'238',cy:'0',r:'6',fill:node.collapsed?'#fffaf0':colors[Math.min(node.depth+1,4)],stroke:colors[Math.min(node.depth+1,4)],'stroke-width':'2'},g);g.style.cursor=node.children.length?'pointer':'default';g.onclick=()=>{if(node.children.length){node.collapsed=!node.collapsed;customRender();customFit()}}}draw(root);customFit()}
    function customParse(){const mapMd=md.replace(/^---[\s\S]*?---\s*/,'').replace(/<!--[\s\S]*?-->/g,'');const base={title:'学习资料',level:0,children:[],collapsed:false,maxDepth:0},stack=[base];mapMd.split(/\n/).forEach(line=>{const heading=line.match(/^(#{1,6})\s+(.+)$/);if(heading){const level=heading[1].length-1;if(level===0){base.title=clean(heading[2]);return}while(stack.length&&stack[stack.length-1].level>=level)stack.pop();const parent=stack[stack.length-1]||base,node={title:clean(heading[2]),level,children:[],collapsed:false,maxDepth:level};parent.children.push(node);stack.push(node);return}const bullet=line.match(/^\s*-\s+(.+)$/);if(bullet){const parent=stack[stack.length-1]||base;parent.children.push({title:clean(bullet[1]),level:parent.level+1,children:[],collapsed:false,maxDepth:parent.level+1})}});base.children.forEach((child,index)=>child.collapsed=index>0);root=base}
    function fitMap(){customFit()}
    function stableFit(){customFit();setTimeout(customFit,120);setTimeout(customFit,360)}
    function renderMindmap(){try{customParse();customSvg=document.getElementById('mindmap');customSvg.onwheel=event=>{event.preventDefault();const rect=customSvg.getBoundingClientRect(),next=Math.max(.25,Math.min(2.6,customScale*(event.deltaY>0?.88:1.12))),ratio=next/customScale;customX=event.clientX-rect.left-(event.clientX-rect.left-customX)*ratio;customY=event.clientY-rect.top-(event.clientY-rect.top-customY)*ratio;customScale=next;customApply()};customSvg.onpointerdown=event=>{customPointers.set(event.pointerId,{x:event.clientX,y:event.clientY});customSvg.setPointerCapture(event.pointerId);customLastX=event.clientX;customLastY=event.clientY;if(customPointers.size===2){const points=[...customPointers.values()];customPinchDistance=Math.hypot(points[0].x-points[1].x,points[0].y-points[1].y);customPinchScale=customScale}};customSvg.onpointermove=event=>{if(!customPointers.has(event.pointerId))return;customPointers.set(event.pointerId,{x:event.clientX,y:event.clientY});if(customPointers.size===1){customX+=event.clientX-customLastX;customY+=event.clientY-customLastY;customLastX=event.clientX;customLastY=event.clientY;customApply()}else{const points=[...customPointers.values()],distance=Math.hypot(points[0].x-points[1].x,points[0].y-points[1].y);if(customPinchDistance>0){customScale=Math.max(.25,Math.min(2.6,customPinchScale*distance/customPinchDistance));customApply()}}};customSvg.onpointerup=event=>customPointers.delete(event.pointerId);customSvg.onpointercancel=event=>customPointers.delete(event.pointerId);customRender()}catch(error){document.getElementById('fallback').classList.add('show')}}
    function esc(value){const div=document.createElement('div');div.textContent=value;return div.innerHTML}
    function clean(value){return value.replace(/^\[[^\]]+\]\s*/,'').replace(/<!--.*?-->/g,'').trim()}
    function renderReview(){const lines=md.replace(/^---[\s\S]*?---\s*/,'').split(/\n/),levels=lines.map(line=>(line.match(/^(#{2,6})\s+/)||['',''])[1].length).filter(Boolean),chapterLevel=levels.length?Math.min(...levels):2,cards=[];let current=null;lines.forEach(line=>{if(!line.trim()||line.startsWith('> ')||line.startsWith('<!--'))return;const heading=line.match(/^(#{2,6})\s+(.+)$/);if(heading){const level=heading[1].length;if(level===chapterLevel){current={title:clean(heading[2]),html:''};cards.push(current);return}if(!current)return;const tag=level<=chapterLevel+1?'h3':level===chapterLevel+2?'h4':'h5';current.html+='<'+tag+'>'+esc(clean(heading[2]))+'</'+tag+'>';return}if(!current)return;const value=clean(line.replace(/^\s*-\s+/,''));if(value)current.html+='<p class="leaf">'+esc(value)+'</p>'});document.getElementById('toc').innerHTML=cards.map((card,index)=>'<a href="#chapter-'+index+'">'+esc(card.title)+'</a>').join('');document.getElementById('chapters').innerHTML=cards.map((card,index)=>'<article class="chapter" id="chapter-'+index+'"><h2>'+esc(card.title)+'</h2>'+card.html+'</article>').join('')}
    function setMode(mode){viewMode=mode==='review'?'review':'map';document.getElementById('mindmap').style.display=viewMode==='map'?'block':'none';document.getElementById('review').classList.toggle('open',viewMode==='review');document.getElementById('viewBtn').textContent=viewMode==='map'?'卡片阅览':'导图视图';if(viewMode==='map')setTimeout(stableFit,80)}
    document.getElementById('fitBtn').onclick=stableFit;
    document.getElementById('viewBtn').onclick=()=>setMode(viewMode==='map'?'review':'map');
    document.getElementById('toggleBtn').onclick=()=>{if(!root)return;expanded=!expanded;const visit=node=>{if(node.children.length)node.collapsed=!expanded;node.children.forEach(visit)};visit(root);customRender();setTimeout(stableFit,120)};
    document.getElementById('sourceBtn').onclick=()=>document.getElementById('sourcePanel').classList.toggle('open');
    window.addEventListener('resize',()=>{clearTimeout(window.__studyFit);window.__studyFit=setTimeout(stableFit,180)});
    renderReview();customParse();customSvg=document.getElementById('mindmap');customRender();setMode('map');window.setMode=setMode;
  </script>
</body></html>"""
    }

    private fun String.htmlEscape(): String = replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
