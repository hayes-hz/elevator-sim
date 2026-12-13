# -*- coding: utf-8 -*-
"""
生成《电梯调度模拟系统课程设计报告.docx》

输入：docs/report_src/part1.md ~ part4.md（含 <<FIG:...>>、<<CODE>>、<<PAGEBREAK>> 标记）
      docs/images/*.png（11 张配图）
输出：电梯调度模拟系统课程设计报告.docx

用法：python generate_report.py
"""
import os
import re

from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.section import WD_SECTION
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

BASE = os.path.dirname(os.path.abspath(__file__))
SRC_DIR = os.path.join(BASE, "docs", "report_src")
IMG_DIR = os.path.join(BASE, "docs", "images")
OUTPUT = os.path.join(BASE, "电梯调度模拟系统课程设计报告.docx")

TOC_ITEMS = [
    "摘  要",
    "第一章 选题背景与意义",
    "第二章 需求分析与系统设计",
    "第三章 系统实现",
    "第四章 系统测试",
    "第五章 结论",
    "第六章 个人感受与体会",
]


# ---------------------------------------------------------------- 基础排版工具

def set_font(run, name="宋体", size=12, bold=False, color=None, ascii_name=None):
    run.font.name = ascii_name or name
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:eastAsia"), name)
    rfonts.set(qn("w:ascii"), ascii_name or name)
    rfonts.set(qn("w:hAnsi"), ascii_name or name)
    run.font.size = Pt(size)
    run.font.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)


def add_heading(doc, text, level):
    """添加中文标题。level 1/2/3 对应章/节/小节。"""
    sizes = {1: 16, 2: 14, 3: 12}
    p = doc.add_paragraph(style="Heading %d" % level)
    run = p.add_run(text)
    set_font(run, "黑体", sizes.get(level, 12), bold=True, ascii_name="黑体")
    p.paragraph_format.space_before = Pt(12 if level == 1 else 8)
    p.paragraph_format.space_after = Pt(8 if level == 1 else 4)
    return p


def add_para(doc, text, size=12, bold=False, align="left", indent=True, name="宋体"):
    p = doc.add_paragraph()
    if align == "center":
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    elif align == "right":
        p.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    if indent:
        p.paragraph_format.first_line_indent = Cm(0.74)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    add_runs(p, text, name=name, size=size, bold=bold)
    return p


INLINE_RE = re.compile(r"(\*\*.+?\*\*|`[^`]+`)")


def add_runs(p, text, name="宋体", size=12, bold=False):
    """解析 **加粗** 与 `行内代码` 两种行内标记。"""
    for seg in INLINE_RE.split(text):
        if not seg:
            continue
        if seg.startswith("**") and seg.endswith("**") and len(seg) > 4:
            r = p.add_run(seg[2:-2])
            set_font(r, name, size, bold=True)
        elif seg.startswith("`") and seg.endswith("`") and len(seg) > 2:
            r = p.add_run(seg[1:-1])
            set_font(r, "Consolas", size - 1, bold=bold, ascii_name="Consolas")
        else:
            r = p.add_run(seg)
            set_font(r, name, size, bold=bold)


def shade(p, hex_color):
    """给段落加底纹。"""
    pr = p._element.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), hex_color)
    pr.append(shd)


def add_code_block(doc, lines):
    """代码块：Consolas 9pt，浅灰底纹，无首行缩进。"""
    for i, line in enumerate(lines):
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(0.6)
        p.paragraph_format.line_spacing = 1.15
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.space_before = Pt(0)
        run = p.add_run(line if line else " ")
        set_font(run, "Consolas", 9, ascii_name="Consolas")
        shade(p, "F5F5F5")
        if i == 0:
            p.paragraph_format.space_before = Pt(4)
        if i == len(lines) - 1:
            p.paragraph_format.space_after = Pt(6)
    return


def add_figure(doc, filename, caption, width_cm=14.0):
    path = os.path.join(IMG_DIR, filename)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(2)
    if os.path.exists(path):
        p.add_run().add_picture(path, width=Cm(width_cm))
    else:
        r = p.add_run("[缺图：%s]" % filename)
        set_font(r, "宋体", 10)
    cp = doc.add_paragraph()
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cp.paragraph_format.space_after = Pt(10)
    r = cp.add_run(caption)
    set_font(r, "宋体", 10)


def add_table(doc, headers, rows):
    t = doc.add_table(rows=1, cols=len(headers))
    t.style = "Light Grid Accent 1"
    t.autofit = True
    for i, h in enumerate(headers):
        cell = t.rows[0].cells[i]
        cell.text = ""
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(h)
        set_font(r, "黑体", 10, bold=True, ascii_name="黑体")
    for row in rows:
        cells = t.add_row().cells
        for i, val in enumerate(row):
            cell = cells[i]
            cell.text = ""
            p = cell.paragraphs[0]
            p.paragraph_format.line_spacing = 1.15
            add_runs(p, str(val), size=10)
    doc.add_paragraph().paragraph_format.space_after = Pt(0)
    return t


# ---------------------------------------------------------------- Markdown 解析

FIG_RE = re.compile(r"^<<FIG:(.+?)\|(.+?)>>$")
TAB_CAP_RE = re.compile(r"^表\s*\d+[-－]\d+")
H_RE = re.compile(r"^(#{1,3})\s+(.*)$")


def split_row(line):
    s = line.strip()
    if s.startswith("|"):
        s = s[1:]
    if s.endswith("|"):
        s = s[:-1]
    return [c.strip() for c in s.split("|")]


def is_sep_row(line):
    return bool(re.match(r"^\|[\s:|-]+\|$", line.strip())) and "-" in line


def render_markdown(doc, lines, state):
    """把 markdown 行序列写入 docx。state 用于跨文件保持（目录只插一次）。"""
    i = 0
    n = len(lines)
    while i < n:
        raw = lines[i]
        line = raw.rstrip()

        # 空行
        if not line.strip():
            i += 1
            continue

        # 代码块
        if line.strip() == "<<CODE>>":
            buf = []
            i += 1
            while i < n and lines[i].strip() != "<</CODE>>":
                buf.append(lines[i].rstrip("\n").rstrip())
                i += 1
            i += 1
            add_code_block(doc, buf)
            continue

        # 分页
        if line.strip() == "<<PAGEBREAK>>":
            if not state["toc_done"]:
                add_toc(doc)
                state["toc_done"] = True
            else:
                doc.add_page_break()
            i += 1
            continue

        # 插图
        m = FIG_RE.match(line.strip())
        if m:
            add_figure(doc, m.group(1).strip(), m.group(2).strip())
            i += 1
            continue

        # 标题
        m = H_RE.match(line.strip())
        if m:
            level = len(m.group(1))
            text = m.group(2).strip()
            if text == "摘要":
                text = "摘  要"
            add_heading(doc, text, level)
            i += 1
            continue

        # 表格
        if line.strip().startswith("|"):
            block = []
            while i < n and lines[i].strip().startswith("|"):
                if not is_sep_row(lines[i]):
                    block.append(split_row(lines[i]))
                i += 1
            if block:
                add_table(doc, block[0], block[1:])
            continue

        # 表题（表 X-Y 说明）
        if TAB_CAP_RE.match(line.strip()):
            add_para(doc, line.strip(), size=10, bold=True, align="center", indent=False)
            i += 1
            continue

        # 普通段落
        add_para(doc, line.strip())
        i += 1


def add_toc(doc):
    add_heading(doc, "目  录", 1)
    for item in TOC_ITEMS:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.5
        p.paragraph_format.space_after = Pt(2)
        r = p.add_run(item)
        set_font(r, "宋体", 12)
    doc.add_page_break()


# ---------------------------------------------------------------- 封面

def add_cover(doc):
    for _ in range(4):
        doc.add_paragraph()
    add_para(doc, "Java程序课程设计", size=22, bold=True, align="center", indent=False)
    add_para(doc, "课程设计报告", size=22, bold=True, align="center", indent=False)
    doc.add_paragraph()
    add_para(doc, "电梯调度模拟系统", size=26, bold=True, align="center", indent=False)
    for _ in range(6):
        doc.add_paragraph()
    for line in ("学    号：XXXXXXXXXX", "姓    名：XXX",
                 "班    级：25软件班", "完成时间：2026年12月"):
        add_para(doc, line, size=14, align="center", indent=False)
    doc.add_page_break()


# ---------------------------------------------------------------- 主流程

def setup_page(doc):
    sec = doc.sections[0]
    sec.page_width = Cm(21.0)
    sec.page_height = Cm(29.7)
    sec.top_margin = Cm(2.54)
    sec.bottom_margin = Cm(2.54)
    sec.left_margin = Cm(2.8)
    sec.right_margin = Cm(2.8)

    style = doc.styles["Normal"]
    style.font.name = "宋体"
    style.font.size = Pt(12)
    rpr = style.element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:eastAsia"), "宋体")
    rfonts.set(qn("w:ascii"), "宋体")
    rfonts.set(qn("w:hAnsi"), "宋体")


def main():
    doc = Document()
    setup_page(doc)
    add_cover(doc)

    state = {"toc_done": False}
    total_lines = 0
    for name in ("part1.md", "part2.md", "part3.md", "part4.md"):
        path = os.path.join(SRC_DIR, name)
        with open(path, "r", encoding="utf-8") as fh:
            lines = fh.read().split("\n")
        total_lines += len(lines)
        render_markdown(doc, lines, state)

    doc.save(OUTPUT)
    size = os.path.getsize(OUTPUT)
    print("已生成：%s" % OUTPUT)
    print("解析 markdown 行数：%d，输出大小：%d bytes" % (total_lines, size))


if __name__ == "__main__":
    main()
