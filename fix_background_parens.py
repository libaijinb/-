import re
with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

content = content.replace('), RoundedCornerShape(8.dp)\n', '), RoundedCornerShape(8.dp))\n')

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)
