import re
with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

content = re.sub(r'copy\(alpha = ([^,]+), RoundedCornerShape\(8\.dp\)\)', r'copy(alpha = \1), RoundedCornerShape(8.dp)', content)

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)
