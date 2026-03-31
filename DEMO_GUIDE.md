# AI-MCP 日志分析演示指南

本指南详细说明如何演示 Claude MCP 分析日志和 GC 日志的能力。

## 演示目标

展示 Claude 如何通过 MCP (Model Context Protocol) 分析：
1. **应用程序日志** - 检测错误、警告，分析模式
2. **GC 日志** - 统计 GC 事件，分析暂停时间，计算内存释放量

## 演示前准备

### 1. 环境检查
确保以下环境已就绪：
```bash
# 检查 Java
java -version  # 需要 Java 8+

# 检查 Maven
mvn -version   # 需要 Maven 3.6+

# 检查 Python
python --version  # 需要 Python 3.7+

# 检查 Claude Code 已安装并支持 MCP
```

### 2. 项目文件确认
确保以下文件存在：
```
ai-mcp/
├── src/                    # Spring Boot 后端
├── pom.xml                # Maven 配置
├── mcp_server.py          # Python MCP 服务器
├── README.md              # 项目说明
└── DEMO_GUIDE.md          # 本演示指南
```

## 演示方案 A：完整流程演示（推荐）

### 步骤 1：启动 Spring Boot 应用
```bash
# 编译并启动后端服务
cd D:\ai\ai-mcp
mvn spring-boot:run

# 等待启动完成，看到类似输出：
# Started AiMcpApplication in 3.456 seconds
```

**验证服务运行**：
- 浏览器访问：`http://localhost:8080/api/logs/health`
- 应返回：`"Log Analysis Service is running"`

### 步骤 2：准备示例日志文件
在项目根目录创建示例日志文件：

**app.log** (应用程序日志)：
```log
2024-03-31 10:00:00 INFO  Application started successfully
2024-03-31 10:00:05 ERROR Database connection failed: Connection refused
2024-03-31 10:00:10 WARN  High memory usage detected: 85%
2024-03-31 10:00:15 INFO  Processing request from 192.168.1.100
2024-03-31 10:00:20 ERROR File not found: /var/log/app/config.yaml
2024-03-31 10:00:25 WARN  Slow query detected: SELECT * FROM users
2024-03-31 10:00:30 INFO  User login successful
2024-03-31 10:00:35 ERROR Null pointer exception in UserService.process()
2024-03-31 10:00:40 WARN  Cache miss rate high: 45%
2024-03-31 10:00:45 INFO  Application shutdown initiated
```

**gc.log** (GC 日志)：
```log
[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0052345 secs]
[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0045678 secs]
[Full GC (Ergonomics) [PSYoungGen: 10752K->0K(76288K)] [ParOldGen: 4736K->4578K(175104K)] 15488K->4578K(251392K), 0.0123456 secs]
[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0034567 secs]
[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0041234 secs]
[Full GC (Ergonomics) [PSYoungGen: 10752K->0K(76288K)] [ParOldGen: 4736K->4578K(175104K)] 15488K->4578K(251392K), 0.0112345 secs]
```

### 步骤 3：使用 Claude 分析日志（通过 REST API）

#### 方法 1：直接使用 curl 命令演示 REST API
```bash
# 分析应用程序日志
curl -X POST http://localhost:8080/api/logs/analyze/application \
  -H "Content-Type: text/plain" \
  -d "$(cat app.log)"

# 分析 GC 日志
curl -X POST http://localhost:8080/api/logs/analyze/gc \
  -H "Content-Type: text/plain" \
  -d "$(cat gc.log)"

# 文件上传方式
curl -X POST http://localhost:8080/api/logs/upload/application \
  -F "file=@app.log"

curl -X POST http://localhost:8080/api/logs/upload/gc \
  -F "file=@gc.log"
```

#### 方法 2：在 Claude Code 中让 Claude 调用 API
在 Claude Code 对话中，可以这样请求：

```
请帮我分析这个应用程序日志：

2024-03-31 10:00:00 INFO  Application started successfully
2024-03-31 10:00:05 ERROR Database connection failed: Connection refused
2024-03-31 10:00:10 WARN  High memory usage detected: 85%
2024-03-31 10:00:20 ERROR File not found: /var/log/app/config.yaml
2024-03-31 10:00:25 WARN  Slow query detected: SELECT * FROM users
2024-03-31 10:00:35 ERROR Null pointer exception in UserService.process()
2024-03-31 10:00:40 WARN  Cache miss rate high: 45%
```

Claude 应该：
1. 调用 REST API 分析日志
2. 返回结构化结果
3. 提供分析摘要

### 步骤 4：启动 MCP 服务器并演示
```bash
# 在新终端中启动 MCP 服务器
cd D:\ai\ai-mcp
python mcp_server.py
```

#### 配置 Claude Code 使用 MCP 服务器

配置 MCP 服务器有两种方法：

**方法一：手动编辑配置文件**
1. 打开 Claude Code 配置文件：`D:\ai\ai-mcp\.claude\settings.json`
2. 在文件中添加以下配置（建议放在 `"enabledPlugins": {}` 之前）：
```json
"mcpServers": {
  "log-analysis": {
    "command": "python",
    "args": ["D:/ai/ai-mcp/mcp_server.py"]
  }
}
```
3. 完整配置示例：
```json
{
  "hooks": {
    "SessionStart": [...],
    "PreToolUse": [...],
    "SubagentStop": [...]
  },
  "mcpServers": {
    "log-analysis": {
      "command": "python",
      "args": ["D:/ai/ai-mcp/mcp_server.py"]
    }
  },
  "enabledPlugins": {}
}
```
4. 保存文件并重启 Claude Code

**方法二：使用 `update-config` 技能（推荐）**
1. 在 Claude Code 对话中输入：`/update-config`
2. 按照交互提示添加 MCP 服务器：
   - 选择 "Add MCP server"
   - 服务器名称：`log-analysis`
   - 命令：`python`
   - 参数：`D:/ai/ai-mcp/mcp_server.py`
   - 传输类型：`stdio`（默认）

**验证配置**
1. 重启 Claude Code 新会话
2. 输入以下内容测试：
```
请列出可用的工具
```
3. Claude 应显示以下工具：
   - `analyze_application_log` - 分析应用程序日志
   - `analyze_gc_log` - 分析 GC 日志
   - `analyze_log_file` - 分析日志文件

**常见问题**
- **MCP 服务器启动失败**：检查 Python 环境 `python --version`，确保可以执行 `python mcp_server.py`
- **配置不生效**：检查 `settings.json` 格式是否正确（可使用 JSON 验证工具）
- **路径问题**：Windows 路径建议使用正斜杠 `/` 或双反斜杠 `\\`

#### 在 Claude Code 中使用 MCP 工具
```
请使用 MCP 工具分析这个 GC.log 日志：

[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0052345 secs]
[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0045678 secs]
[Full GC (Ergonomics) [PSYoungGen: 10752K->0K(76288K)] [ParOldGen: 4736K->4578K(175104K)] 15488K->4578K(251392K), 0.0123456 secs]
```

Claude 应该：
1. 识别到可用的 MCP 工具
2. 调用 `analyze_gc_log` 工具
3. 返回详细的 GC 分析结果

### 步骤 5：演示文件系统分析
```
请分析当前目录下的 app.log 文件：
```

Claude 应该：
1. 调用 `analyze_log_file` 工具
2. 自动检测日志类型（应用日志）
3. 返回分析结果

## 演示方案 B：快速演示（5分钟）

### 1. 展示项目架构 (1分钟)
- 展示 Spring Boot 后端代码结构
- 展示 MCP 服务器 Python 代码
- 说明两种集成方式

### 2. 演示 REST API 分析 (2分钟)
```bash
# 启动服务（已提前启动）
# 展示 API 调用和结果
curl -X POST http://localhost:8080/api/logs/analyze/application \
  -H "Content-Type: text/plain" \
  -d "ERROR Database failed\nWARN High memory\nINFO Normal operation"
```

### 3. 演示 MCP 集成 (2分钟)
- 展示 MCP 服务器运行
- 在 Claude Code 中演示工具调用
- 对比两种方式的体验差异

## 预期演示结果

### 应用程序日志分析结果示例：
```json
{
  "total_lines": 10,
  "error_count": 3,
  "warning_count": 3,
  "error_lines": [
    "2024-03-31 10:00:05 ERROR Database connection failed: Connection refused",
    "2024-03-31 10:00:20 ERROR File not found: /var/log/app/config.yaml",
    "2024-03-31 10:00:35 ERROR Null pointer exception in UserService.process()"
  ],
  "warning_lines": [
    "2024-03-31 10:00:10 WARN  High memory usage detected: 85%",
    "2024-03-31 10:00:25 WARN  Slow query detected: SELECT * FROM users",
    "2024-03-31 10:00:40 WARN  Cache miss rate high: 45%"
  ],
  "error_patterns": {
    "error": 2,
    "exception": 1
  },
  "summary": "Found 3 errors and 3 warnings in 10 lines"
}
```

### GC 日志分析结果示例：
```json
{
  "total_gc_events": 6,
  "full_gc_events": 2,
  "pause_times": [0.0052345, 0.0045678, 0.0123456, 0.0034567, 0.0041234, 0.0112345],
  "average_pause_sec": 0.006827,
  "max_pause_sec": 0.0123456,
  "min_pause_sec": 0.0034567,
  "total_memory_freed_kb": 119808,
  "summary": "Found 6 GC events (2 full GCs). Average pause: 0.0068s"
}
```

## 演示要点说明

### 1. MCP 的优势
- **自然语言交互**：用户只需描述需求，Claude 自动选择工具
- **无缝集成**：工具调用对用户透明
- **可扩展性**：可轻松添加更多分析工具

### 2. 两种集成方式对比
| 方式 | 优点 | 适用场景 |
|------|------|----------|
| **REST API** | 标准化，可被其他系统调用 | 需要与其他系统集成 |
| **MCP 工具** | 自然语言交互，Claude 自动处理 | 直接与 Claude 交互 |

### 3. 实际应用场景
- **运维监控**：自动分析生产环境日志
- **性能调优**：分析 GC 日志优化 JVM 参数
- **故障排查**：快速定位错误模式和频率

## 故障排除

### 常见问题
1. **Spring Boot 启动失败**
   - 检查端口占用：`netstat -ano | findstr :8080`
   - 检查 Java 版本：需要 Java 8+

2. **MCP 服务器连接失败**
   - 检查 Python 版本：需要 3.7+
   - 检查 Claude Code MCP 配置

3. **日志分析结果不准确**
   - 调整正则表达式模式
   - 检查日志格式匹配

### 调试命令
```bash
# 检查服务状态
curl http://localhost:8080/api/logs/health

# 测试 MCP 服务器
python mcp_server.py
# 另开终端测试
echo '{"method":"tools/list"}' | python mcp_server.py
```

## 扩展演示（可选）

### 1. 添加自定义分析规则
演示如何修改 `LogAnalysisService.java` 添加新的日志模式检测。

### 2. 集成其他日志格式
演示如何扩展支持 Nginx、Docker、Kubernetes 等日志格式。

### 3. 实时日志监控
演示如何结合日志文件监控，实现实时分析。

## 演示总结

通过本演示，观众可以了解到：
1. Claude MCP 如何扩展 AI 能力
2. 日志分析的自动化实现
3. 两种集成方式的实际应用
4. AI 在运维和开发中的实用价值

**核心价值**：将复杂的日志分析任务转化为简单的自然语言对话，提高运维效率。

---

*演示时间建议：10-15分钟（完整演示），5分钟（快速演示）*