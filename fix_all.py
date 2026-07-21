import re

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'r') as f:
    content = f.read()

# 1. Fix line 595: extra parens
content = content.replace('.background(AccentColor.copy(alpha = 0.1f)), RoundedCornerShape(8.dp))\n.padding(horizontal = 10.dp, vertical = 4.dp),', 
'.background(AccentColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))\n.padding(horizontal = 10.dp, vertical = 4.dp),')

# 2. Fix missing closing paren for OutlinedTextField around line 1307
content = content.replace('.testTag("search_input")\n\n        // Domain Filters', '.testTag("search_input")\n            )\n\n        // Domain Filters')

# 3. Fix missing comma around line 1768
content = content.replace('viewModel,\n                                    )\n                                    color = com.example.ui.theme.FgColor,', 'viewModel\n                                    ),\n                                    color = com.example.ui.theme.FgColor,')

with open('app/src/main/java/com/example/ui/LifeOSApp.kt', 'w') as f:
    f.write(content)

