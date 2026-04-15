#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
测试评分提取逻辑
"""
import re

def test_score_extraction(response_text):
    """测试评分提取"""
    print(f"\n{'='*60}")
    print(f"测试文本（前200字符）: {response_text[:200]}...")
    print(f"{'='*60}")
    
    # 提取category_scores
    category_score_patterns = [
        r'([\w/\s-]+?)\s*[:：]?\s*(?:得分|分数)\s*[:：]?\s*([0-9]+)\s*分?',
        r'([\w/]+?)\s*[:：]\s*([0-9]+)\s*分?',
    ]
    
    category_scores = {}
    total_score = 0
    
    for pattern in category_score_patterns:
        matches = re.findall(pattern, response_text, re.IGNORECASE)
        for match in matches:
            category = match[0].strip()
            score = int(match[1])
            if category not in category_scores:
                category_scores[category] = score
                total_score += score
    
    print(f"\n提取到的category_scores: {category_scores}")
    print(f"累加的total_score: {total_score}")
    
    # 尝试提取明确的总分
    total_score_match = re.search(r'(?:总分|总分为|最终得分|综合评分)\s*[:：]?\s*([0-9]+)\s*分?', response_text, re.IGNORECASE)
    if total_score_match:
        explicit_score = int(total_score_match.group(1))
        print(f"\n✓ 找到明确的总分: {explicit_score}")
        final_score = explicit_score
    else:
        print(f"\n✗ 未找到明确的总分")
        # 过滤不合理的分数
        filtered_scores = {k: v for k, v in category_scores.items() if 0 <= v <= 100}
        print(f"过滤后的scores: {filtered_scores}")
        
        if filtered_scores:
            calculated_score = sum(filtered_scores.values())
            print(f"计算的总分: {calculated_score}")
            
            if calculated_score > 100:
                print(f"⚠ 计算的总分超过100，尝试其他模式...")
                score_patterns = [
                    r'(?:总分|总分为|最终得分|综合评分|得分)\s*[:：]?\s*([0-9]+)\s*分',
                    r'([0-9]{2})\s*分\s*(?:合格|不合格)',
                    r'当前.*?([0-9]{2})\s*分'
                ]
                for pattern in score_patterns:
                    match = re.search(pattern, response_text, re.IGNORECASE)
                    if match:
                        extracted_score = int(match.group(1))
                        if 60 <= extracted_score <= 100:
                            final_score = extracted_score
                            print(f"✓ 使用模式找到有效分数: {final_score}")
                            break
                else:
                    final_score = 75
                    print(f"✗ 未找到有效分数，使用默认值: {final_score}")
            else:
                final_score = calculated_score
        else:
            final_score = 75
            print(f"✗ 没有有效的分类分数，使用默认值: {final_score}")
    
    # 确保在合理范围内
    final_score = max(60, min(100, final_score))
    print(f"\n最终分数: {final_score}")
    return final_score


# 测试用例1: 第1次评估（85分）
test_case_1 = """### 一、文档拆解结果

#### 主模块-子模块层级
1. **摘要**
   - 学生姓名：XXX
   - 学号：XXXX
   - 实验日期：XXXX年XX月XX日

### 三、综合评分

**总分：85分**
**扣分汇总：**
- 学术价值扣0分
- 研究方法扣0分
"""

# 测试用例2: 第2次评估（错误地计算为100分）
test_case_2 = """### 实验四：基于SpringBoot+MyBatis-Plus的数据库CRUD操作

#### 四、实验仪器设备
1．计算机（Windows/Mac/Linux 系统均可）
2．Java JDK 17+ 版本
3．IntelliJ IDEA 2023.x + 版本
4．Maven 3.8 + 版本
5．MySQL 8.0+ 版本

#### 1. 数据库表创建 (10 分)
**得分：10 分**

#### 2. 依赖与配置 (15 分)
**得分：15 分**
"""

print("=" * 80)
print("测试用例1: 明确标注总分85分")
print("=" * 80)
score1 = test_score_extraction(test_case_1)

print("\n" + "=" * 80)
print("测试用例2: 包含版本号和日期的文本")
print("=" * 80)
score2 = test_score_extraction(test_case_2)

print("\n" + "=" * 80)
print("测试结果总结")
print("=" * 80)
print(f"测试用例1 最终分数: {score1} (预期: 85)")
print(f"测试用例2 最终分数: {score2} (预期: 不应该是100)")
