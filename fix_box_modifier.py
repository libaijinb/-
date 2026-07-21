import re
with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

content = content.replace('''        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SolidColor(BgColor)
                )
        )
.padding(innerPadding)
        ) {''', '''        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgColor)
                .padding(innerPadding)
        ) {''')

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)
