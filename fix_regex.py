import re
import sys
import glob

def fix_file(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    original = content
    # 1. stranded `),` -> `,`
    content = re.sub(r'\n\s*\),\n', ',\n', content)
    # 2. stranded `)` before `) {`
    content = re.sub(r'\n\s*\)\n(\s*\) \{)', r'\n\1', content)
    # 3. stranded `)` before `.something`
    content = re.sub(r'\n\s*\)\n(\s*\.)', r'\n\1', content)
    # 4. fillMaxWidth()) -> fillMaxWidth()
    content = re.sub(r'(fillMaxWidth\([^\)]*\))\)', r'\1', content)
    
    # Let's also catch any `)` that is before another `)` on the next line
    content = re.sub(r'\n\s*\)\n(\s*\))', r'\n\1', content)

    if content != original:
        with open(filepath, 'w') as f:
            f.write(content)
        print(f"Fixed {filepath}")

for path in glob.glob('app/src/main/java/com/example/ui/**/*.kt', recursive=True):
    fix_file(path)
