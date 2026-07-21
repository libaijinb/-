import re
import sys
import glob

def fix_file(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # The broken pattern usually looks like:
    # .fillMaxWidth()
    # , RoundedCornerShape(16.dp))
    # Or just `, RoundedCornerShape(16.dp))` right after something else.
    # Let's replace `, RoundedCornerShape([0-9]+\.dp))` with `)`
    # Or if it's on a new line, like `\s*, RoundedCornerShape([0-9]+\.dp))` -> `)`
    
    new_content = re.sub(r',\s*RoundedCornerShape\([0-9]+\.dp\)\)', ')', content)
    
    if new_content != content:
        with open(filepath, 'w') as f:
            f.write(new_content)
        print(f"Fixed {filepath}")

for path in glob.glob('app/src/main/java/com/example/ui/**/*.kt', recursive=True):
    fix_file(path)
