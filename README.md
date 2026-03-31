# AI-MCP: Log and GC Log Analysis with Claude MCP

This project demonstrates how to use Claude MCP (Model Context Protocol) to analyze application logs and GC logs.

## Features

1. **Spring Boot REST API** - Java-based log analysis service
2. **Python MCP Server** - MCP server providing tools for Claude to analyze logs
3. **Log Analysis** - Error, warning detection and pattern analysis
4. **GC Log Analysis** - GC event counting, pause time analysis, memory usage tracking

## Project Structure

```
src/main/java/com/example/aimcp/
├── AiMcpApplication.java          # Main Spring Boot application
├── controller/
│   └── LogAnalysisController.java # REST API endpoints
├── service/
│   └── LogAnalysisService.java    # Log analysis business logic
└── model/
    ├── LogAnalysisResult.java     # Application log analysis result
    └── GcAnalysisResult.java      # GC log analysis result

mcp_server.py                      # Python MCP server
```

## Prerequisites

- Java 8 or later
- Maven 3.6+
- Python 3.7+ (for MCP server)
- Claude Code with MCP support

## Running the Spring Boot Application

```bash
# Compile and run
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/ai-mcp-0.0.1-SNAPSHOT.jar
```

The REST API will be available at `http://localhost:8080`

### REST API Endpoints

- `POST /api/logs/analyze/application` - Analyze application log content
- `POST /api/logs/analyze/gc` - Analyze GC log content
- `POST /api/logs/upload/application` - Upload and analyze application log file
- `POST /api/logs/upload/gc` - Upload and analyze GC log file
- `GET /api/logs/health` - Health check

## Running the MCP Server

The Python MCP server allows Claude to directly analyze log files:

```bash
# Install dependencies (if any)
# No external dependencies required

# Run the MCP server
python mcp_server.py
```

### MCP Tools Provided

1. **analyze_application_log** - Analyze application log content
   - Input: `log_content` (string)
   - Output: Error count, warning count, patterns, and summary

2. **analyze_gc_log** - Analyze GC log content
   - Input: `gc_log_content` (string)
   - Output: GC event counts, pause times, memory usage statistics

3. **analyze_log_file** - Analyze log file from filesystem
   - Input: `file_path` (string)
   - Output: Automatic detection of log type and analysis results

## Using with Claude Code

### Option 1: REST API Integration
Claude can call the REST API using HTTP requests (requires the Spring Boot app running).

### Option 2: MCP Server Integration
Configure Claude Code to use the MCP server:

1. Ensure the MCP server is running (`python mcp_server.py`)
2. Configure Claude Code to connect to the server (MCP settings)
3. Use natural language to ask Claude to analyze logs:
   - "Analyze this application log: [paste log content]"
   - "Analyze the GC log file at /path/to/gc.log"

### Example Claude Prompts

```
Can you analyze this application log for errors and warnings?

[log content here]
```

```
Please analyze the GC log at ./logs/gc.log and tell me about GC pauses.
```

## Log Analysis Capabilities

### Application Log Analysis
- Error detection (keywords: error, exception, fatal, critical)
- Warning detection (keywords: warn, warning)
- Pattern analysis (error type categorization)
- Line count and summary statistics

### GC Log Analysis
- Total GC event counting
- Full GC event identification
- Pause time extraction and statistics (avg, max, min)
- Memory usage tracking (before/after GC)
- Total memory freed calculation

## Sample Log Formats

### Application Log Sample
```
2024-01-01 10:00:00 INFO  Application started
2024-01-01 10:00:05 ERROR Database connection failed
2024-01-01 10:00:10 WARN  High memory usage detected
2024-01-01 10:00:15 INFO  Processing completed
```

### GC Log Sample (simplified)
```
[GC (Allocation Failure) [PSYoungGen: 65536K->10752K(76288K)] 65536K->15488K(251392K), 0.0052345 secs]
[Full GC (Ergonomics) [PSYoungGen: 10752K->0K(76288K)] [ParOldGen: 4736K->4578K(175104K)] 15488K->4578K(251392K), 0.0123456 secs]
```

## Development

### Adding New Log Patterns
Edit `LogAnalysisService.java` to add new regex patterns for log analysis.

### Extending MCP Tools
Modify `mcp_server.py` to add new tools or enhance existing ones.

### Building and Testing
```bash
# Run tests
mvn test

# Check code style
mvn checkstyle:check
```

## License

MIT

## Acknowledgments

- [Claude MCP](https://modelcontextprotocol.io) for the protocol specification
- Spring Boot for the REST API framework
- The OpenSpec and Trellis teams for AI workflow tools