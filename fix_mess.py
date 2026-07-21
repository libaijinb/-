import re

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

# Fix the specific Row modifier breakage
pattern = re.compile(r'\.background\(([^)]*)\)\s*\)\s*\)\s*\.padding\(([^)]*)\),')
content = pattern.sub(r'.background(\1, RoundedCornerShape(8.dp))\n.padding(\2),', content)

# Also fix Box modifier breakage if any
pattern2 = re.compile(r'\.background\(([^)]*)\)\s*\)\s*\)\s*\.padding\(([^)]*)\)\s*\)\s*\{')
content = pattern2.sub(r'.background(\1, RoundedCornerShape(8.dp))\n.padding(\2)\n) {', content)

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)
