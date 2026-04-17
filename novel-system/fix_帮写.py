# -*- coding: utf-8 -*-
import codecs

filepath = r'd:\code\novel-system\论文初稿.md'

# Read file with latin-1 to handle any encoding
with codecs.open(filepath, 'r', 'latin-1') as f:
    content = f.read()

# Fix line 324 area - the old paragraph about AI帮写/AI扩写
old1 = '如图2-4所示，AI辅助创作功能的调用流程如下：作者在编辑章节页面输入提示词或已有段落后，点击"AI帮写"或"AI扩写"按钮，前端将章节标题、内容提示词等信息发送至后端。后端组装请求参数，调用AI大模型API。AI服务返回生成的文本内容后，后端将结果返回前端，展示在编辑区域供作者参考和修改。'
content = content.replace(old1, '')

# Fix AI帮写模块 paragraph
old2 = '\nAI帮写模块：作者输入章节标题和简要情节描述，AI自动生成完整的章节内容。该功能适用于作者遇到创作瓶颈或需要快速产出内容的场景。'
content = content.replace(old2, '')

# Fix line 487 area - 4.2.2 AI辅助创作模块
old3 = '（4）AI辅助创作模块：AiService 为作者提供智能写作辅助功能。系统接入大语言模型API，支持AI帮写和AI扩写两大核心功能。AI帮写模块根据作者输入的章节标题和情节描述，自动生成完整章节内容；AI扩写模块对作者已有段落进行内容扩展和风格润色。该模块有效降低创作门槛，提升内容产出效率。'
new3 = '（4）AI辅助创作模块：AiService 为作者提供智能写作辅助功能。系统接入大语言模型API，支持AI扩写功能。AI扩写模块对作者已有段落进行内容扩展，帮助作者快速丰富章节内容，有效降低创作门槛。'
content = content.replace(old3, new3)

# Write back with utf-8-sig
with codecs.open(filepath, 'w', 'utf-8-sig') as f:
    f.write(content)

print('Done')