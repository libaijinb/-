import re

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

content = re.sub(r'\)\n(\s*)modifier = Modifier', r'),\n\1modifier = Modifier', content)
content = re.sub(r'\)\n(\s*)shape = ', r'),\n\1shape = ', content)
content = re.sub(r'\)\n(\s*)enabled = ', r'),\n\1enabled = ', content)
content = re.sub(r'\)\n(\s*)onValueChange = ', r'),\n\1onValueChange = ', content)
content = re.sub(r'\)\n(\s*)placeholder = ', r'),\n\1placeholder = ', content)
content = re.sub(r'\)\n(\s*)leadingIcon = ', r'),\n\1leadingIcon = ', content)
content = re.sub(r'\)\n(\s*)colors = ', r'),\n\1colors = ', content)
content = re.sub(r'\)\n(\s*)verticalAlignment = ', r'),\n\1verticalAlignment = ', content)
content = re.sub(r'\)\n(\s*)verticalArrangement = ', r'),\n\1verticalArrangement = ', content)

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)

