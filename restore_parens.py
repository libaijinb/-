import sys

def restore_parens(filepath):
    with open(filepath, 'r') as f:
        lines = f.readlines()

    out_lines = []
    stack = []

    for idx, line in enumerate(lines):
        stripped = line.strip()
        if not stripped or stripped.startswith('//'):
            out_lines.append(line)
            continue
            
        I_line = len(line) - len(line.lstrip())
        first_char = stripped[0]
        
        while stack:
            top_char, I_open, _ = stack[-1]
            if top_char == '(':
                should_close = False
                if I_line < I_open:
                    should_close = True
                elif I_line == I_open:
                    if first_char not in [')', ',']:
                        should_close = True
                        
                if should_close:
                    out_lines.append((' ' * I_open) + ')\n')
                    stack.pop()
                else:
                    break
            else:
                break
                
        in_string = False
        escape = False
        for char in stripped:
            if escape:
                escape = False
                continue
            if char == '\\':
                escape = True
                continue
            if char == '"':
                in_string = not in_string
                continue
            if in_string:
                continue
                
            if char in ['(', '{', '[']:
                stack.append((char, I_line, idx))
            elif char in [')', '}', ']']:
                if stack:
                    if char == '}' and stack[-1][0] == '(':
                        while stack and stack[-1][0] == '(':
                            stack.pop()
                    if stack and stack[-1][0] == char.replace(')', '(').replace('}', '{').replace(']', '['):
                        stack.pop()
                        
        out_lines.append(line)

    with open(filepath, 'w') as f:
        f.writelines(out_lines)

for arg in sys.argv[1:]:
    restore_parens(arg)
