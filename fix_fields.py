import re

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

# Fix OutlinedTextField
content = re.sub(r'OutlinedTextField\(\s*\)\s*value =', r'OutlinedTextField(\nvalue =', content)

# Fix double commas
content = content.replace(',,', ',')

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)
