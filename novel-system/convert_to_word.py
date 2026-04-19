# -*- coding: utf-8 -*-
"""
河南工程学院毕业设计（论文）格式转换脚本
将Markdown论文转换为符合学校格式规范的Word文档
"""

import re
from docx import Document
from docx.shared import Pt, Cm, Inches, Twips, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
from docx.enum.style import WD_STYLE_TYPE
import os

# 读取Markdown文件
md_file = r'd:\code\novel-system\论文初稿 copy 2.md'
with open(md_file, 'r', encoding='utf-8') as f:
    md_content = f.read()

# 创建Word文档
doc = Document()

# ==================== 页面设置 ====================
section = doc.sections[0]
section.page_width = Cm(21)  # A4宽度
section.page_height = Cm(29.7)  # A4高度
section.top_margin = Cm(2.6)
section.bottom_margin = Cm(2.6)
section.left_margin = Cm(3)
section.right_margin = Cm(2.5)
section.header_distance = Cm(2.5)
section.footer_distance = Cm(2)

# ==================== 设置默认字体 ====================
style = doc.styles['Normal']
style.font.name = '宋体'
style.font.size = Pt(12)  # 小四号
style.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
style.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
style.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
style.paragraph_format.first_line_indent = Pt(24)  # 首行缩进2字符

# ==================== 辅助函数 ====================

def set_cell_shading(cell, color):
    """设置单元格背景色"""
    shading_elm = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{color}"/>')
    cell._tc.get_or_add_tcPr().append(shading_elm)

def set_cell_border(cell, **kwargs):
    """设置单元格边框"""
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    tcBorders = parse_xml(r'<w:tcBorders %s/>' % nsdecls('w'))
    for edge in ('top', 'left', 'bottom', 'right', 'insideH', 'insideV'):
        if edge in kwargs:
            data = kwargs.get(edge)
            tag = 'w:{}'.format(edge)
            element = parse_xml(r'<{} {} w:color="auto"/>'.format(tag, nsdecls('w')))
            element.set(qn('w:val'), data.get('val', 'single'))
            element.set(qn('w:sz'), data.get('sz', '4'))
            tcBorders.append(element)
    tcPr.append(tcBorders)

def add_paragraph_with_format(doc, text, font_name='宋体', font_size=12, bold=False, 
                               alignment=WD_ALIGN_PARAGRAPH.JUSTIFY, 
                               line_spacing=1.5, space_before=0, space_after=0,
                               first_line_indent=None, color=None):
    """添加带格式的段落"""
    p = doc.add_paragraph()
    p.alignment = alignment
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE if line_spacing == 1.5 else WD_LINE_SPACING.SINGLE
    if line_spacing == 1.2:
        p.paragraph_format.line_spacing = Pt(14.4)  # 1.2倍行距
    
    if space_before > 0:
        p.paragraph_format.space_before = Pt(space_before)
    if space_after > 0:
        p.paragraph_format.space_after = Pt(space_after)
    if first_line_indent is not None:
        p.paragraph_format.first_line_indent = Pt(first_line_indent)
    
    run = p.add_run(text)
    run.font.name = font_name
    run.font.size = Pt(font_size)
    run.font.bold = bold
    run.element.rPr.rFonts.set(qn('w:eastAsia'), font_name)
    if color:
        run.font.color.rgb = RGBColor(*color)
    
    return p

def add_mixed_font_paragraph(doc, text_parts, default_font='宋体', default_size=12, 
                              bold=False, alignment=WD_ALIGN_PARAGRAPH.JUSTIFY,
                              line_spacing=1.5, space_before=0, space_after=0,
                              first_line_indent=None):
    """添加混合字体段落（中文用宋体，英文数字用Times New Roman）"""
    p = doc.add_paragraph()
    p.alignment = alignment
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE if line_spacing == 1.5 else WD_LINE_SPACING.SINGLE
    if line_spacing == 1.2:
        p.paragraph_format.line_spacing = Pt(14.4)
    
    if space_before > 0:
        p.paragraph_format.space_before = Pt(space_before)
    if space_after > 0:
        p.paragraph_format.space_after = Pt(space_after)
    if first_line_indent is not None:
        p.paragraph_format.first_line_indent = Pt(first_line_indent)
    
    for part in text_parts:
        if isinstance(part, tuple):
            text, font, size, is_bold = part
        else:
            text = part
            font = default_font
            size = default_size
            is_bold = bold
        
        run = p.add_run(text)
        run.font.name = font
        run.font.size = Pt(size)
        run.font.bold = is_bold
        run.element.rPr.rFonts.set(qn('w:eastAsia'), font)
    
    return p

# ==================== 1. 封面页 ====================
print("正在生成封面页...")

# 学校代码和学号
add_paragraph_with_format(doc, '学校代码：11517', '宋体', 12, False, WD_ALIGN_PARAGRAPH.LEFT, 1.5, 0, 0, 0)
add_paragraph_with_format(doc, '学    号：202452213611', '宋体', 12, False, WD_ALIGN_PARAGRAPH.LEFT, 1.5, 0, 0, 0)

# 空行
doc.add_paragraph()

# 学校英文名称
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('HENAN UNIVERSITY OF ENGINEER')
run.font.name = 'Times New Roman'
run.font.size = Pt(14)
run.element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

# 空行
doc.add_paragraph()

# 毕业设计标题
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('毕业设计')
run.font.name = '宋体'
run.font.size = Pt(22)  # 二号
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 空行
doc.add_paragraph()

# 信息表格
table = doc.add_table(rows=8, cols=2)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.autofit = False

# 设置列宽
for row in table.rows:
    row.cells[0].width = Cm(4)
    row.cells[1].width = Cm(8)

# 表格数据
table_data = [
    ('题    目：', '基于SpringBoot的小说阅读平台'),
    ('', '系统的设计与实现'),
    ('学生姓名：', '张统帅'),
    ('专业班级：', '软件工程2426'),
    ('学    号：', '202452213611'),
    ('学    院：', '软件学院'),
    ('指导教师（职称）：', '董挺锴（助教）'),
    ('完成时间：', '2026年5月22日'),
]

for i, (label, value) in enumerate(table_data):
    row = table.rows[i]
    # 左单元格
    cell_left = row.cells[0]
    cell_left.text = label
    cell_left.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.RIGHT
    for para in cell_left.paragraphs:
        for run in para.runs:
            run.font.name = '宋体'
            run.font.size = Pt(12)
            run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    
    # 右单元格
    cell_right = row.cells[1]
    cell_right.text = value
    cell_right.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    for para in cell_right.paragraphs:
        for run in para.runs:
            run.font.name = '宋体'
            run.font.size = Pt(12)
            run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 设置表格边框
for row in table.rows:
    for cell in row.cells:
        set_cell_border(cell, top={'val': 'single', 'sz': '4'}, 
                       left={'val': 'single', 'sz': '4'},
                       bottom={'val': 'single', 'sz': '4'}, 
                       right={'val': 'single', 'sz': '4'})

# 空行
doc.add_paragraph()

# 河南工程学院
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('河南工程学院')
run.font.name = '宋体'
run.font.size = Pt(16)  # 三号
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 分页
doc.add_page_break()

# ==================== 2. 原创性声明 ====================
print("正在生成原创性声明...")

# 标题
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('河南工程学院')
run.font.name = '宋体'
run.font.size = Pt(16)
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('学位论文原创性声明')
run.font.name = '宋体'
run.font.size = Pt(16)
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 空一行
doc.add_paragraph()

# 声明正文
statement_text = '本人郑重声明：所呈交的学位论文，是本人在指导教师指导下，进行研究工作所取得的成果。除文中已经注明引用的内容外，本学位论文的研究成果不包含任何他人创作的、已公开发表或者没有公开发表的作品的内容。对本学位论文所涉及的研究工作做出贡献的其他个人和集体，均已在文中以明确方式标明。本学位论文原创性声明的法律责任由本人承担。'
add_paragraph_with_format(doc, statement_text, '宋体', 12, False, WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, 24)

# 空行
doc.add_paragraph()
doc.add_paragraph()
doc.add_paragraph()

# 签名区域
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('学位论文作者签名：')
run.font.name = '宋体'
run.font.size = Pt(14)  # 四号
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('日期：    年    月    日')
run.font.name = '宋体'
run.font.size = Pt(14)
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 分页
doc.add_page_break()

# ==================== 3. 使用授权声明 ====================
print("正在生成使用授权声明...")

# 标题
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('河南工程学院')
run.font.name = '宋体'
run.font.size = Pt(16)
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('学位论文使用授权声明')
run.font.name = '宋体'
run.font.size = Pt(16)
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 空一行
doc.add_paragraph()

# 声明正文
auth_text = '本人完全了解河南工程学院关于收集、保存、使用学位论文的规定，同意如下各项内容：按照学校要求提交毕业学位论文的印刷本和电子版本；学校有权保存学位论文的印刷本和电子版本，并提供目录检索与阅览服务；学校可以采用影印、缩印、数字化或其它复制手段保存论文；在不以赢利为目的的前提下，学校可以适当复制论文的部分或全部内容用于学术活动。'
add_paragraph_with_format(doc, auth_text, '宋体', 12, False, WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, 24)

# 空行
doc.add_paragraph()
doc.add_paragraph()
doc.add_paragraph()

# 签名区域 - 两列
table = doc.add_table(rows=2, cols=2)
table.alignment = WD_TABLE_ALIGNMENT.CENTER

row1 = table.rows[0]
row1.cells[0].text = '学位论文作者签名：'
row1.cells[1].text = '指导教师签名：'

row2 = table.rows[1]
row2.cells[0].text = '日期：    年    月    日'
row2.cells[1].text = '日期：    年    月    日'

for row in table.rows:
    for cell in row.cells:
        for para in cell.paragraphs:
            para.alignment = WD_ALIGN_PARAGRAPH.CENTER
            for run in para.runs:
                run.font.name = '宋体'
                run.font.size = Pt(14)
                run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 隐藏表格边框
for row in table.rows:
    for cell in row.cells:
        set_cell_border(cell, top={'val': 'none'}, left={'val': 'none'},
                       bottom={'val': 'none'}, right={'val': 'none'})

# 分页
doc.add_page_break()

# ==================== 4. 中文摘要 ====================
print("正在生成中文摘要...")

# 标题"摘要"
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(24)
p.paragraph_format.space_after = Pt(18)
run = p.add_run('摘要')
run.font.name = '黑体'
run.font.size = Pt(16)  # 三号
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')

# 摘要正文
abstract_text = '本文设计并实现了一个基于Spring Boot框架的小说阅读平台系统。系统采用前后端分离的B/S架构，后端使用Spring Boot 3.2.5整合MyBatis-Plus 3.5.6连接MySQL 8.4.8数据库进行数据访问，前端使用Vue3构建单页面应用。系统实现了用户管理、小说创作发布、阅读购买、评论互动、充值套餐、收益结算、用户反馈和系统管理等核心功能模块。在创作辅助方面，系统引入AI智能写作功能，通过调用大语言模型API，为作者提供章节内容智能扩写、情节灵感生成等辅助创作服务，降低创作门槛，提升内容产出效率。在安全性方面，系统采用JWT实现无状态身份认证，结合RBAC模型实现细粒度的权限控制，同时集成XSS过滤、CSRF防护、接口限流等安全机制。在性能方面，系统引入Redis缓存热门数据，减少查询压力，提升系统响应速度。系统采用模块化设计，具有良好的可维护性和可扩展性，能够满足用户阅读、作者创作和管理员运营的基本需求。'
add_paragraph_with_format(doc, abstract_text, '宋体', 12, False, WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, 24)

# 空一行
doc.add_paragraph()

# 关键词
p = doc.add_paragraph()
p.paragraph_format.first_line_indent = Pt(24)
run1 = p.add_run('关键词：')
run1.font.name = '宋体'
run1.font.size = Pt(12)
run1.font.bold = True
run1.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

run2 = p.add_run('Spring Boot；前后端分离；MySQL；JWT；AI辅助创作')
run2.font.name = '宋体'
run2.font.size = Pt(12)
run2.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 分页
doc.add_page_break()

# ==================== 5. 英文摘要 ====================
print("正在生成英文摘要...")

# 标题"ABSTRACT"
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(24)
p.paragraph_format.space_after = Pt(18)
run = p.add_run('ABSTRACT')
run.font.name = 'Times New Roman'
run.font.size = Pt(16)  # 三号
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

# 英文摘要正文
abstract_en = 'This paper designs and implements a novel reading platform system based on the Spring Boot framework. The system adopts a B/S architecture with front-end and back-end separation. The back-end uses Spring Boot 3.2.5 integrated with MyBatis-Plus 3.5.6 to connect to MySQL 8.4.8 database for data access, and the front-end uses Vue3 to build a single-page application. The system implements core functional modules including user management, novel creation and publishing, reading and purchasing, comment interaction, recharge packages, revenue settlement, user feedback, and system management. In terms of creative assistance, the system introduces AI-powered intelligent writing functionality. By calling large language model APIs, it provides authors with auxiliary creative services such as intelligent chapter expansion and plot inspiration generation, effectively lowering the creative threshold and improving content production efficiency. In terms of security, the system uses JWT to implement stateless identity authentication, combines the RBAC model to achieve fine-grained access control, and integrates security mechanisms including XSS filtering, CSRF protection, and API rate limiting. In terms of performance, the system introduces Redis to cache popular data, reducing query pressure and improving system response speed. The system adopts modular design with good maintainability and scalability, which can meet the basic needs of user reading, author creation, and administrator operation.'
p = doc.add_paragraph()
p.paragraph_format.first_line_indent = Pt(24)
p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
p.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
run = p.add_run(abstract_en)
run.font.name = 'Times New Roman'
run.font.size = Pt(12)
run.element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

# 空一行
doc.add_paragraph()

# 英文关键词
p = doc.add_paragraph()
p.paragraph_format.first_line_indent = Pt(24)
run1 = p.add_run('KEY WORDS: ')
run1.font.name = 'Times New Roman'
run1.font.size = Pt(12)
run1.font.bold = True
run1.element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

run2 = p.add_run('Spring Boot; Front-end and Back-end Separation; MySQL; JWT; AI-Assisted Writing')
run2.font.name = 'Times New Roman'
run2.font.size = Pt(12)
run2.element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

# 分页
doc.add_page_break()

# ==================== 6. 目录 ====================
print("正在生成目录...")

# 标题"目录"
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(24)
p.paragraph_format.space_after = Pt(18)
run = p.add_run('目  录')
run.font.name = '黑体'
run.font.size = Pt(16)  # 三号
run.font.bold = True
run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')

# 目录内容（手动添加，因为python-docx不支持自动生成带页码的目录）
toc_items = [
    ('摘要', 'I', 1, 0),
    ('ABSTRACT', 'II', 1, 0),
    ('第1章 绪论', '1', 1, 0),
    ('1.1 研究背景与意义', '1', 2, 1),
    ('1.2 国内外研究现状', '2', 2, 1),
    ('1.3 研究内容与目标', '3', 2, 1),
    ('1.4 技术路线', '4', 2, 1),
    ('1.5 本章小结', '5', 2, 1),
    ('第2章 相关技术与理论基础', '6', 1, 0),
    ('2.1 Spring Boot框架', '6', 2, 1),
    ('2.2 前后端分离架构', '7', 2, 1),
    ('2.3 Redis缓存技术', '8', 2, 1),
    ('2.4 MySQL数据库技术', '9', 2, 1),
    ('2.5 JWT身份认证技术', '10', 2, 1),
    ('2.6 RBAC权限控制模型', '11', 2, 1),
    ('2.7 AI辅助创作技术', '12', 2, 1),
    ('2.8 本章小结', '13', 2, 1),
    ('第3章 系统需求分析', '14', 1, 0),
    ('3.1 系统整体需求', '14', 2, 1),
    ('3.2 功能性需求分析', '15', 2, 1),
    ('3.2.1 用户阅读消费闭环需求', '15', 3, 2),
    ('3.2.2 作者创作收益闭环需求', '16', 3, 2),
    ('3.2.3 管理员运营监管闭环需求', '17', 3, 2),
    ('3.3 非功能性需求分析', '18', 2, 1),
    ('3.4 用例分析与建模', '19', 2, 1),
    ('3.5 本章小结', '20', 2, 1),
    ('第4章 系统设计', '21', 1, 0),
    ('4.1 系统架构设计', '21', 2, 1),
    ('4.2 功能模块设计', '22', 2, 1),
    ('4.2.1 用户阅读消费闭环模块', '22', 3, 2),
    ('4.2.2 作者创作收益闭环模块', '23', 3, 2),
    ('4.2.3 管理员运营监管闭环模块', '24', 3, 2),
    ('4.3 数据库设计', '25', 2, 1),
    ('4.3.1 核心表关系', '25', 3, 2),
    ('4.3.2 核心表结构', '26', 3, 2),
    ('4.4 接口设计', '28', 2, 1),
    ('4.5 本章小结', '30', 2, 1),
    ('第5章 系统实现', '31', 1, 0),
    ('5.1 开发环境与配置', '31', 2, 1),
    ('5.2 核心功能实现', '32', 2, 1),
    ('5.2.1 用户阅读消费闭环实现', '32', 3, 2),
    ('5.2.2 作者创作收益闭环实现', '34', 3, 2),
    ('5.2.3 管理员运营监管闭环实现', '36', 3, 2),
    ('5.3 关键技术实现', '38', 2, 1),
    ('5.3.1 JWT认证实现', '38', 3, 2),
    ('5.3.2 Redis缓存策略', '39', 3, 2),
    ('5.3.3 分布式锁', '40', 3, 2),
    ('5.4 系统界面展示', '41', 2, 1),
    ('5.4.1 用户端界面', '41', 3, 2),
    ('5.4.2 作者端界面', '44', 3, 2),
    ('5.4.3 管理端界面', '47', 3, 2),
    ('5.5 本章小结', '50', 2, 1),
    ('第6章 系统测试', '51', 1, 0),
    ('6.1 测试环境与方法', '51', 2, 1),
    ('6.1.1 测试环境', '51', 3, 2),
    ('6.1.2 测试方法与策略', '52', 3, 2),
    ('6.2 单元测试', '53', 2, 1),
    ('6.2.1 购买服务单元测试', '53', 3, 2),
    ('6.2.2 小说服务单元测试', '54', 3, 2),
    ('6.2.3 评论服务单元测试', '55', 3, 2),
    ('6.3 集成测试', '56', 2, 1),
    ('6.3.1 作者模块集成测试', '56', 3, 2),
    ('6.3.2 管理员模块集成测试', '57', 3, 2),
    ('6.4 UI组件测试', '58', 2, 1),
    ('6.5 测试结果分析', '59', 2, 1),
    ('6.5.1 测试执行统计', '59', 3, 2),
    ('6.5.2 测试效果评估', '60', 3, 2),
    ('6.5.3 测试结论', '61', 3, 2),
    ('6.6 本章小结', '62', 2, 1),
    ('第7章 总结与展望', '63', 1, 0),
    ('7.1 工作总结', '63', 2, 1),
    ('7.1.1 完成工作', '63', 3, 2),
    ('7.1.2 技术亮点', '64', 3, 2),
    ('7.2 研究展望', '65', 2, 1),
    ('7.3 本章小结', '66', 2, 1),
    ('参考文献', '67', 1, 0),
    ('致谢', '68', 1, 0),
]

for title, page, level, indent in toc_items:
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE if level <= 2 else WD_LINE_SPACING.ONE_POINT_FIVE
    if level == 2:
        p.paragraph_format.line_spacing = Pt(14.4)  # 1.2倍
    if level == 3:
        p.paragraph_format.line_spacing = Pt(14.4)  # 1.2倍
    
    p.paragraph_format.first_line_indent = Pt(0)
    
    # 设置缩进
    if level == 1:
        p.paragraph_format.left_indent = Pt(0)
        font_size = 14  # 四号
    elif level == 2:
        p.paragraph_format.left_indent = Pt(24)  # 1个汉字符
        font_size = 12  # 小四号
    else:
        p.paragraph_format.left_indent = Pt(48)  # 2个汉字符
        font_size = 10.5  # 五号
    
    # 添加标题和页码（用制表符对齐）
    run1 = p.add_run(title)
    run1.font.name = '宋体'
    run1.font.size = Pt(font_size)
    run1.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    
    # 添加引导点
    dots = ' .' * 30
    run2 = p.add_run(dots)
    run2.font.name = '宋体'
    run2.font.size = Pt(font_size)
    run2.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    
    run3 = p.add_run(page)
    run3.font.name = '宋体'
    run3.font.size = Pt(font_size)
    run3.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 分页
doc.add_page_break()

# ==================== 7. 正文内容 ====================
print("正在生成正文内容...")

# 解析Markdown内容，提取正文部分
# 找到正文开始位置（目录之后）
body_start = md_content.find('# 第1章')
if body_start == -1:
    body_start = md_content.find('#第1章')

body_content = md_content[body_start:]

# 按章节分割
sections = re.split(r'\n(?=# 第\d+章|# 参考文献|# 致谢)', body_content)

for section_content in sections:
    section_content = section_content.strip()
    if not section_content:
        continue
    
    # 解析章节标题
    chapter_match = re.match(r'# (第\d+章\s+.+)', section_content)
    ref_match = re.match(r'# (参考文献)', section_content)
    thanks_match = re.match(r'# (致谢)', section_content)
    
    if chapter_match:
        # 章标题
        chapter_title = chapter_match.group(1)
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(24)
        p.paragraph_format.space_after = Pt(18)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
        run = p.add_run(chapter_title)
        run.font.name = '黑体'
        run.font.size = Pt(16)  # 三号
        run.font.bold = True
        run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        
        # 处理章节内容
        lines = section_content.split('\n')
        i = 1  # 跳过标题行
        while i < len(lines):
            line = lines[i].strip()
            if not line:
                i += 1
                continue
            
            # 一级标题 (## 1.1 xxx)
            h1_match = re.match(r'## (\d+\.\d+\s+.+)', line)
            if h1_match:
                title = h1_match.group(1)
                p = doc.add_paragraph()
                p.alignment = WD_ALIGN_PARAGRAPH.LEFT
                p.paragraph_format.space_before = Pt(24)
                p.paragraph_format.space_after = Pt(6)
                p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
                p.paragraph_format.first_line_indent = Pt(0)
                run = p.add_run(title)
                run.font.name = '黑体'
                run.font.size = Pt(14)  # 四号
                run.font.bold = True
                run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
                i += 1
                continue
            
            # 二级标题 (### 3.2.1 xxx)
            h2_match = re.match(r'### (\d+\.\d+\.\d+\s+.+)', line)
            if h2_match:
                title = h2_match.group(1)
                p = doc.add_paragraph()
                p.alignment = WD_ALIGN_PARAGRAPH.LEFT
                p.paragraph_format.space_before = Pt(12)
                p.paragraph_format.space_after = Pt(6)
                p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
                p.paragraph_format.first_line_indent = Pt(0)
                run = p.add_run(title)
                run.font.name = '黑体'
                run.font.size = Pt(12)  # 小四号
                run.font.bold = True
                run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
                i += 1
                continue
            
            # 表格
            if line.startswith('|') and '**' in line:
                # 收集表格行
                table_lines = []
                while i < len(lines) and lines[i].strip().startswith('|'):
                    table_lines.append(lines[i].strip())
                    i += 1
                
                if table_lines:
                    # 解析表格
                    headers = []
                    rows = []
                    for idx, tline in enumerate(table_lines):
                        if idx == 0:
                            # 表头
                            cells = [c.strip().replace('**', '') for c in tline.split('|')[1:-1]]
                            headers = cells
                        elif idx == 1:
                            # 分隔行，跳过
                            continue
                        else:
                            cells = [c.strip() for c in tline.split('|')[1:-1]]
                            rows.append(cells)
                    
                    if headers:
                        # 添加表格
                        table = doc.add_table(rows=len(rows)+1, cols=len(headers))
                        table.style = 'Table Grid'
                        
                        # 表头
                        for j, header in enumerate(headers):
                            cell = table.rows[0].cells[j]
                            cell.text = header
                            for para in cell.paragraphs:
                                para.alignment = WD_ALIGN_PARAGRAPH.CENTER
                                for run in para.runs:
                                    run.font.name = '宋体'
                                    run.font.size = Pt(10.5)  # 五号
                                    run.font.bold = True
                                    run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
                        
                        # 数据行
                        for r_idx, row_data in enumerate(rows):
                            for c_idx, cell_data in enumerate(row_data):
                                if c_idx < len(headers):
                                    cell = table.rows[r_idx+1].cells[c_idx]
                                    cell.text = cell_data
                                    for para in cell.paragraphs:
                                        para.alignment = WD_ALIGN_PARAGRAPH.CENTER
                                        for run in para.runs:
                                            run.font.name = '宋体'
                                            run.font.size = Pt(10.5)  # 五号
                                            run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
                
                continue
            
            # 图片标记（跳过，因为无法嵌入）
            if line.startswith('!['):
                i += 1
                continue
            
            # 图题
            fig_match = re.match(r'\*\*图\s*(\d+-\d+)\s*(.+)\*\*', line)
            if fig_match:
                fig_num = fig_match.group(1)
                fig_title = fig_match.group(2)
                p = doc.add_paragraph()
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                p.paragraph_format.space_before = Pt(0)
                p.paragraph_format.space_after = Pt(6)
                p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
                run = p.add_run(f'图{fig_num} {fig_title}')
                run.font.name = '宋体'
                run.font.size = Pt(10.5)  # 五号
                run.font.bold = True
                run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
                i += 1
                continue
            
            # 表题
            table_title_match = re.match(r'\*\*表\s*(\d+-\d+)\s*(.+)\*\*', line)
            if table_title_match:
                table_num = table_title_match.group(1)
                table_title = table_title_match.group(2)
                p = doc.add_paragraph()
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                p.paragraph_format.space_before = Pt(6)
                p.paragraph_format.space_after = Pt(6)
                p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
                run = p.add_run(f'表{table_num} {table_title}')
                run.font.name = '宋体'
                run.font.size = Pt(10.5)  # 五号
                run.font.bold = True
                run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
                i += 1
                continue
            
            # 普通段落（正文）
            # 清理Markdown格式
            clean_line = line.replace('**', '').replace('*', '')
            # 处理引用标记 [1] 等
            clean_line = re.sub(r'\\\[(\d+)\\\]', r'[\1]', clean_line)
            
            if clean_line:
                add_paragraph_with_format(doc, clean_line, '宋体', 12, False, 
                                         WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, 24)
            
            i += 1
    
    elif ref_match:
        # 参考文献
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(24)
        p.paragraph_format.space_after = Pt(18)
        run = p.add_run('参考文献')
        run.font.name = '黑体'
        run.font.size = Pt(16)  # 三号
        run.font.bold = True
        run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        
        # 处理参考文献内容
        lines = section_content.split('\n')
        for line in lines[1:]:
            line = line.strip()
            if not line:
                continue
            # 清理格式
            clean_line = line.replace('**', '').replace('*', '')
            clean_line = re.sub(r'\\\[(\d+)\\\]', r'[\1]', clean_line)
            if clean_line.startswith('['):
                add_paragraph_with_format(doc, clean_line, '宋体', 12, False,
                                         WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, 0)
    
    elif thanks_match:
        # 致谢
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(24)
        p.paragraph_format.space_after = Pt(18)
        run = p.add_run('致谢')
        run.font.name = '黑体'
        run.font.size = Pt(16)  # 三号
        run.font.bold = True
        run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        
        # 处理致谢内容
        lines = section_content.split('\n')
        for line in lines[1:]:
            line = line.strip()
            if not line:
                continue
            clean_line = line.replace('**', '').replace('*', '')
            if clean_line:
                add_paragraph_with_format(doc, clean_line, '宋体', 12, False,
                                         WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, 24)

# ==================== 保存文档 ====================
print("正在保存文档...")
output_file = r'd:\code\novel-system\毕业论文_张统帅.docx'
doc.save(output_file)
print(f"文档已保存至: {output_file}")
print("转换完成！")
