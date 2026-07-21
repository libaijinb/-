import sys
lines_to_delete = {
    "app/src/main/java/com/example/ui/LifeOSApp.kt": [
        490, 532, 598, 633, 679, 770, 972, 1070, 1138, 1392, 1550, 1767, 1903, 2000, 2131, 2298, 2411, 2670, 2784
    ],
    "app/src/main/java/com/example/ui/ConceptMapScreen.kt": [
        464, 502, 566, 603
    ]
}

for filepath, lnums in lines_to_delete.items():
    with open(filepath, 'r') as f:
        lines = f.readlines()
    
    # Check if they are just parens
    for lnum in lnums:
        idx = lnum - 1
        print(f"{filepath}:{lnum} => {lines[idx].strip()}")
