package com.example.data

import java.security.MessageDigest

data class SourceBlock(
    val id: String,
    val kind: String,
    val text: String,
    val level: Int = 0,
    val page: Int? = null,
    val assetPath: String? = null
)

data class StructuredSource(
    val title: String,
    val mimeType: String,
    val blocks: List<SourceBlock>,
    val assets: List<String> = emptyList()
) {
    val anchors: List<String> get() = blocks.map { it.id }
}

data class CoverageResult(
    val coveragePercent: Int,
    val missingAnchors: List<String>,
    val structureErrors: List<String> = emptyList()
) {
    val isComplete: Boolean get() = missingAnchors.isEmpty() && structureErrors.isEmpty() && coveragePercent == 100
}

object StudyMindMapGenerator {
    fun generateMarkdown(source: StructuredSource, digest: String, documentId: Int): String {
        val markdownRoot = source.blocks.firstOrNull()?.takeIf {
            source.mimeType.contains("markdown", ignoreCase = true) && it.kind == "heading" && it.level == 1
        }
        val title = markdownRoot?.text?.takeIf { it.isNotBlank() } ?: source.title.ifBlank { "Study material" }
        val hasExplicitMajorHeadings = source.blocks.any {
            it.id != markdownRoot?.id && it.kind == "heading" && it.level == 1
        }
        return buildString {
            appendLine("---")
            appendLine("type: study_mindmap")
            appendLine("source_document_id: $documentId")
            appendLine("source_attachment: \"${source.title.replace("\"", "\\\"")}\"")
            appendLine("source_digest: $digest")
            appendLine("coverage_percent: 100")
            appendLine("generator_version: 2")
            appendLine("status: ready")
            appendLine("---")
            appendLine()
            appendLine("# ${escapeHeading(title)}")
            markdownRoot?.let { appendLine("<!-- [${it.id}] -->") }
            appendLine()
            appendLine("> 原始资料完整结构化投影。每个叶节点保留原文内容与来源锚点。")
            appendLine()
            var hasUnstructuredSection = false
            var hasStructuredHeading = false
            var activeMajorNumber: String? = null
            source.blocks.forEach { block ->
                if (block.id == markdownRoot?.id) return@forEach
                if (block.kind == "heading") {
                    hasStructuredHeading = true
                    val numberParts = headingNumberParts(block.text)
                    val majorNumber = numberParts?.firstOrNull()
                    if (!hasExplicitMajorHeadings && numberParts != null && numberParts.size > 1 && majorNumber != activeMajorNumber) {
                        appendLine("## 第${majorNumber}章")
                        appendLine()
                        activeMajorNumber = majorNumber
                    } else if (numberParts?.size == 1) {
                        activeMajorNumber = majorNumber
                    }
                    val headingLevel = when {
                        numberParts != null -> (numberParts.size + 1).coerceIn(2, 5)
                        block.level <= 1 -> 2
                        block.level == 2 -> 3
                        block.level == 3 -> 4
                        else -> 5
                    }
                    appendLine("${"#".repeat(headingLevel)} ${escapeHeading(block.text)}")
                    appendLine("<!-- [${block.id}] -->")
                    appendLine()
                } else {
                    if (!hasStructuredHeading && !hasUnstructuredSection) {
                        appendLine("## 原始内容")
                        appendLine()
                        hasUnstructuredSection = true
                    }
                    val content = block.assetPath?.let { "![${escapeHeading(block.text)}]($it)" }
                        ?: block.text.trim()
                    appendLine("- $content <!-- [${block.id}] -->")
                    block.page?.let { appendLine("  - 来源页码：$it") }
                    appendLine()
                }
            }
        }
    }

    fun validate(markdown: String, source: StructuredSource): CoverageResult {
        val missing = source.anchors.filterNot { markdown.contains("[$it]") }
        val covered = source.anchors.size - missing.size
        val percent = if (source.anchors.isEmpty()) 100 else (covered * 100 / source.anchors.size)
        return CoverageResult(percent, missing, validateStructure(markdown, source, missing))
    }

    fun digest(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it) }

    private fun escapeHeading(value: String): String = value.replace("\n", " ").trim().ifBlank { "未命名内容" }

    private fun headingNumberParts(value: String): List<String>? =
        Regex("^(\\d+(?:\\.\\d+){0,3})[.、]?\\s+")
            .find(value.trim())
            ?.groupValues
            ?.getOrNull(1)
            ?.split('.')

    private fun validateStructure(
        markdown: String,
        source: StructuredSource,
        missingAnchors: List<String>
    ): List<String> {
        if (source.blocks.isEmpty()) return emptyList()
        val errors = mutableListOf<String>()
        val positions = source.blocks.map { block -> markdown.indexOf("[${block.id}]") }
        if (positions.filter { it >= 0 }.zipWithNext().any { (first, second) -> second <= first }) {
            errors += "Source anchors are not in their original order"
        }
        source.blocks.filterNot { it.id in missingAnchors }.forEach { block ->
            if (markdown.countOccurrences("[${block.id}]") != 1) {
                errors += "Source anchor ${block.id} must appear exactly once"
            }
        }

        val lines = markdown.lines()
        val sourceHeadings = source.blocks.filter { it.kind == "heading" }
        source.blocks.filterNot { it.kind == "heading" || it.id in missingAnchors }.forEach { block ->
            if (findHeadingPlacement(lines, block.id) != null) {
                errors += "Content ${block.id} was promoted to a heading"
            }
        }
        val placements = sourceHeadings.mapNotNull { block ->
            findHeadingPlacement(lines, block.id)?.let { block.id to it }
                ?: run {
                    if (block.id !in missingAnchors) errors += "Heading ${block.id} is not a Markdown heading"
                    null
                }
        }.toMap()
        placements.entries.groupBy { it.value.lineIndex }.values.filter { it.size > 1 }.forEach {
            errors += "Multiple source headings were merged into one node"
        }

        sourceHeadings.forEachIndexed { index, block ->
            if (block.level <= 1) return@forEachIndexed
            val current = placements[block.id] ?: return@forEachIndexed
            val expectedParent = sourceHeadings.take(index).asReversed().firstOrNull { it.level < block.level }?.id
            val actualParent = sourceHeadings.take(index).asReversed().firstOrNull { previous ->
                val placement = placements[previous.id]
                placement != null && placement.level < current.level
            }?.id
            if (expectedParent != actualParent) {
                errors += "Heading ${block.id} changed parent"
            }
        }
        return errors.distinct()
    }

    private fun findHeadingPlacement(lines: List<String>, anchorId: String): HeadingPlacement? {
        val anchorLine = lines.indexOfFirst { it.contains("[$anchorId]") }
        if (anchorLine < 0) return null
        for (lineIndex in anchorLine downTo maxOf(0, anchorLine - 2)) {
            val line = lines[lineIndex]
            val match = Regex("^\\s{0,3}(#{1,6})\\s+.+").find(line)
            if (match != null) return HeadingPlacement(lineIndex, match.groupValues[1].length)
            if (lineIndex != anchorLine && line.isNotBlank() && !line.trim().startsWith("<!--")) return null
        }
        return null
    }

    private fun String.countOccurrences(value: String): Int {
        var count = 0
        var start = 0
        while (true) {
            val index = indexOf(value, start)
            if (index < 0) return count
            count += 1
            start = index + value.length
        }
    }

    private data class HeadingPlacement(val lineIndex: Int, val level: Int)
}

private object LegacyStudyReviewHtml {
    fun render(markdown: String, title: String): String {
        val encoded = markdown.replace("\\", "\\\\").replace("`", "\\`").replace("${'$'}", "\\${'$'}")
        return """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1"><meta charset="utf-8"><style>
body{margin:0;background:#101318;color:#eef1f4;font:14px system-ui,sans-serif}header{padding:16px 18px;background:#171c23;position:sticky;top:0;z-index:2}h1{font-size:20px;margin:0 0 6px}button{background:#27313d;color:#fff;border:0;border-radius:8px;padding:8px 10px;margin-right:6px}#map{height:52vh;min-height:280px;overflow:hidden;border-bottom:1px solid #2c3540;background:#121821;touch-action:none}#svg{display:block;width:100%;height:100%}#tree{padding:14px 18px}.node{margin:6px 0;padding:8px 10px;border-left:2px solid #77a7ff}.node[data-level="1"]{border-color:#8dd4b0}.node[data-level="2"]{border-color:#f0b56d}.node[data-level="3"]{border-color:#c39cff}.detail{color:#b9c3cf;margin-top:5px;white-space:pre-wrap;line-height:1.55}.hidden{display:none}.toc{max-height:120px;overflow:auto;margin-top:8px}.toc a{color:#9cc4ff;display:block;margin:4px 0;text-decoration:none}</style></head><body>
<header><h1>${title.htmlEscape()}</h1><div><button onclick="fit()">适配</button><button onclick="toggleAll()">展开/收起</button><button onclick="showSource()">Markdown 来源</button></div><div class="toc" id="toc"></div></header><section id="map"><svg id="svg" width="100%" height="100%"></svg></section><main id="tree"></main><script>
const md=`$encoded`; const lines=md.split(/\n/); let nodes=[]; let current=null; lines.forEach((line,i)=>{let m=line.match(/^(#{1,6})\s+(.*)$/);if(m){current={level:m[1].length-1,title:m[2],body:'',line:i,collapsed:false};nodes.push(current)}else if(current&&line.trim()&&!line.startsWith('---')&&!line.includes(': '))current.body+=line.trim()+'\n'});
nodes.forEach((n,i)=>{n.parent=-1;for(let j=i-1;j>=0;j--){if(nodes[j].level<n.level){n.parent=j;break}}n.hasChildren=nodes[i+1]&&nodes[i+1].level>n.level});
const tree=document.getElementById('tree'),toc=document.getElementById('toc'),svg=document.getElementById('svg'); nodes.forEach((n,i)=>{if(n.level<=2){let a=document.createElement('a');a.textContent=n.title;a.href='#n'+i;a.onclick=()=>document.getElementById('n'+i).scrollIntoView();toc.appendChild(a)}let d=document.createElement('article');d.className='node';d.dataset.level=n.level;d.id='n'+i;d.style.marginLeft=(n.level*12)+'px';d.innerHTML='<b>'+esc(n.title)+'</b>'+(n.body?'<div class="detail">'+esc(n.body)+'</div>':'');tree.appendChild(d)});
let scale=1,tx=0,ty=0,drag=false,sx=0,sy=0; function hidden(i){let p=nodes[i].parent;while(p>=0){if(nodes[p].collapsed)return true;p=nodes[p].parent}return false} function renderMap(){svg.innerHTML='';let visible=nodes.map((n,i)=>({n,i})).filter(x=>!hidden(x.i));visible.forEach((x,row)=>{x.x=24+x.n.level*165;x.y=28+row*38});visible.forEach(x=>{if(x.n.parent>=0){let p=visible.find(v=>v.i===x.n.parent);if(p){let path=document.createElementNS('http://www.w3.org/2000/svg','path');path.setAttribute('d','M'+(p.x+116)+','+p.y+' C'+(p.x+142)+','+p.y+' '+(x.x-24)+','+x.y+' '+x.x+','+x.y);path.setAttribute('stroke','#53657a');path.setAttribute('fill','none');svg.appendChild(path)}}let g=document.createElementNS('http://www.w3.org/2000/svg','g');g.setAttribute('transform','translate('+x.x+','+(x.y-14)+')');g.style.cursor='pointer';let rect=document.createElementNS('http://www.w3.org/2000/svg','rect');rect.setAttribute('width','120');rect.setAttribute('height','28');rect.setAttribute('rx','6');rect.setAttribute('fill',['#315fa8','#246a58','#8a5a28','#624887','#394b60'][Math.min(x.n.level,4)]);let text=document.createElementNS('http://www.w3.org/2000/svg','text');text.setAttribute('x','8');text.setAttribute('y','18');text.setAttribute('fill','#fff');text.setAttribute('font-size','11');text.textContent=(x.n.hasChildren?(x.n.collapsed?'▸ ':'▾ '):'')+x.n.title.slice(0,18);g.append(rect,text);g.onclick=()=>{if(x.n.hasChildren){x.n.collapsed=!x.n.collapsed;renderMap()}document.getElementById('n'+x.i).scrollIntoView()};svg.appendChild(g)});svg.setAttribute('viewBox',(-tx/scale)+' '+(-ty/scale)+' 1000 1200')}
svg.addEventListener('wheel',e=>{e.preventDefault();scale=Math.max(.45,Math.min(2.5,scale*(e.deltaY>0?.9:1.1)));renderMap()},{passive:false});svg.addEventListener('pointerdown',e=>{drag=true;sx=e.clientX;sy=e.clientY;svg.setPointerCapture(e.pointerId)});svg.addEventListener('pointermove',e=>{if(drag){tx+=e.clientX-sx;ty+=e.clientY-sy;sx=e.clientX;sy=e.clientY;renderMap()}});svg.addEventListener('pointerup',()=>drag=false);
function esc(s){return s.replace(/[&<>]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;'}[c]))} function fit(){scale=1;tx=0;ty=0;renderMap()} function toggleAll(){let collapse=nodes.some(n=>n.hasChildren&&!n.collapsed);nodes.forEach(n=>{if(n.hasChildren)n.collapsed=collapse});document.querySelectorAll('.detail').forEach(x=>x.classList.toggle('hidden',collapse));renderMap()} function showSource(){alert(md)} function setMode(mode){let map=mode==='map';document.getElementById('map').style.display=map?'block':'none';tree.style.display=map?'none':'block';toc.style.display=map?'none':'block'} setMode('map'); renderMap();
</script></body></html>"""
    }

    private fun String.htmlEscape(): String = replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
}
