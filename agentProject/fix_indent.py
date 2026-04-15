#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
修复document_processor.py中evaluate_graduation_paper方法的缩进
"""

# 读取文件
with open('utils/document_processor.py', 'r', encoding='utf-8') as f:
    lines = f.readlines()

# 找到需要修复的范围（从第443行到第830行左右）
# 这些行需要增加4个空格的缩进
start_line = 452  # 从 "# 优先按照文件名判断文档类型" 开始
end_line = 830    # 到方法结束

# 修复缩进
fixed_lines = []
for i, line in enumerate(lines, 1):
    if start_line <= i <= end_line:
        # 如果不是空行，增加4个空格
        if line.strip():
            fixed_lines.append('    ' + line)
        else:
            fixed_lines.append(line)
    else:
        fixed_lines.append(line)

# 写回文件
with open('utils/document_processor.py', 'w', encoding='utf-8') as f:
    f.writelines(fixed_lines)

print("Indentation fixed!")
