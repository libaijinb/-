import re
import sys

def fix_file(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # 1. Fix `))\.padding` -> `)\.padding`
    content = re.sub(r'\)\)\.padding\(', r').padding(', content)
    content = re.sub(r'\)\)\n\s*\.padding\(', r')\n.padding(', content)
    
    # 2. Fix `))\.clickable` -> `)\.clickable`
    content = re.sub(r'\)\)\.clickable\s*\{', r').clickable {', content)
    content = re.sub(r'\)\)\n\s*\.clickable\s*\{', r')\n.clickable {', content)

    # 3. Fix stranded `) {` on a new line after a closing paren
    # Example:
    # .clickable { ... }
    # ) {
    content = re.sub(r'(\}\n\s*)\)\s*\{', r'\1{', content)
    
    # Example: 
    # .fillMaxWidth()
    # ) {
    content = re.sub(r'(\)\n\s*)\)\s*\{', r'\1{', content)

    # 4. Fix `modifier = Modifier.fillMaxWidth())`
    content = re.sub(r'Modifier\.fillMaxWidth\(\)\)', r'Modifier.fillMaxWidth()', content)

    # 5. Fix empty `Card(...) {` that was broken into `Card(...) ) {`
    content = re.sub(r'(\)\n\s*)\)\s*\{', r'\1{', content)
    
    # 6. Fix `),` after `\n` that is stranded
    content = re.sub(r'\n\s*\),\n', r',\n', content)

    # 7. Fix `)` after `\n` that is stranded
    content = re.sub(r'\n\s*\)\n', r'\n', content)
    
    # 8. Fix `modifier = Modifier... )` -> `modifier = Modifier...`
    # We can just remove isolated `)` at the end of a line if it's the only thing following a `}` or `)`
    # This is handled by 3 and 7.

    with open(filepath, 'w') as f:
        f.write(content)
        
for file in ['app/src/main/java/com/example/ui/LifeOSApp.kt', 'app/src/main/java/com/example/ui/ConceptMapScreen.kt']:
    fix_file(file)

