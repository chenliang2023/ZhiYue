# 基于语义相似度的文本分类解决方案

## 概述

本解决方案提供了一个无需标注数据的文本分类方法，用于判断用户问题是否与书籍相关。该方法基于HanLP自然语言处理库，结合了关键词匹配、词性分析和语义相似度计算等多种技术。

## 技术架构

### 1. 核心组件

- **TextClassificationService**: 文本分类服务，负责判断问题是否与书籍相关
- **AiService**: AI服务，使用TextClassificationService进行问题过滤
- **HanLPConfig**: HanLP配置类，初始化自然语言处理库
- **TextClassificationController**: 测试控制器，提供文本分类API

### 2. 分类方法

#### 2.1 关键词匹配
- 使用预定义的书籍相关关键词进行匹配
- 关键词包括：书、书籍、阅读、小说、故事、作者等30个词汇

#### 2.2 词性分析
- 使用HanLP进行中文分词和词性标注
- 计算名词、动词、形容词等有意义的词性占比
- 当占比超过40%时，认为与书籍相关

#### 2.3 语义相似度
- 计算问题与书籍相关参考文本的语义相似度
- 使用HanLP的文本相似度计算功能
- 当相似度超过0.3时，认为与书籍相关

### 3. 综合判断策略

采用多种方法结合的策略，只要满足以下任一条件，即认为问题与书籍相关：
1. 包含书籍相关关键词
2. 书籍相关词性占比超过40%
3. 与书籍参考文本的语义相似度超过0.3

## 使用方法

### 1. 添加依赖

```xml
<!-- HanLP for NLP processing -->
<dependency>
    <groupId>com.hankcs</groupId>
    <artifactId>hanlp</artifactId>
    <version>portable-1.8.4</version>
</dependency>
```

### 2. 调用API

#### 2.1 文本分类API
```http
POST /api/text/classify
Content-Type: application/json

{
    "text": "《红楼梦》的主要人物有哪些？"
}
```

响应：
```json
{
    "code": 200,
    "message": "Success",
    "data": {
        "text": "《红楼梦》的主要人物有哪些？",
        "isBookRelated": true,
        "keywords": "红楼梦 主要 人物 哪些"
    }
}
```

#### 2.2 关键词提取API
```http
POST /api/text/keywords
Content-Type: application/json

{
    "text": "如何提高阅读速度？"
}
```

响应：
```json
{
    "code": 200,
    "message": "Success",
    "data": {
        "text": "如何提高阅读速度？",
        "keywords": "提高 阅读 速度"
    }
}
```

### 3. 在代码中使用

```java
@Autowired
private TextClassificationService textClassificationService;

// 判断是否与书籍相关
boolean isBookRelated = textClassificationService.isBookRelated("《红楼梦》的主要人物有哪些？");

// 提取关键词
String keywords = textClassificationService.getKeywords("如何提高阅读速度？");
```

## 测试

运行TextClassificationServiceTest类进行测试：

```bash
mvn test -Dtest=TextClassificationServiceTest
```

测试包括：
1. 书籍相关问题测试
2. 非书籍相关问题测试
3. 边界情况测试

## 优势

1. **无需标注数据**：不需要大量的标注数据集
2. **多方法结合**：结合多种技术，提高准确率
3. **轻量级**：不需要训练模型，资源消耗小
4. **实时响应**：计算速度快，适合实时应用
5. **易于扩展**：可以轻松添加新的关键词和规则

## 局限性

1. **依赖预定义关键词**：对于新出现的书籍相关词汇可能无法识别
2. **语义理解有限**：对于复杂或隐含的语义关系理解不足
3. **阈值固定**：相似度阈值固定，可能不适用于所有场景

## 改进方向

1. **动态关键词**：根据用户反馈动态调整关键词
2. **自适应阈值**：根据应用场景自动调整阈值
3. **混合模型**：结合预训练语言模型提高语义理解能力
4. **用户反馈**：收集用户反馈，持续优化模型

## 总结

本解决方案提供了一个简单、高效、无需标注数据的文本分类方法，适用于书籍相关问题的识别和过滤。通过结合多种技术，提高了分类的准确率，同时保持了系统的轻量级和实时性。