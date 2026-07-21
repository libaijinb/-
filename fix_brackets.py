import re

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    lines = f.readlines()

for i in range(len(lines)):
    if re.match(r'^\s*\{\s*$', lines[i]):
        lines[i] = lines[i].replace('{', ') {')
    elif re.match(r'^\s*\{\s*\w+\s*->\s*$', lines[i]):
        lines[i] = lines[i].replace('{', ') {')

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.writelines(lines)
