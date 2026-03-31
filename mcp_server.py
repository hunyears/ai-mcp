#!/usr/bin/env python3
"""
MCP Server for Log and GC Log Analysis
This server provides tools for Claude to analyze application logs and GC logs.
"""

import json
import re
import sys
from typing import Dict, List, Any
import mimetypes

# MCP protocol implementation
class MCPServer:
    def __init__(self):
        ## 工具列表
        self.tools = [
            {
                "name": "analyze_application_log",
                "description": "Analyze application log content for errors, warnings, and patterns",
                "inputSchema": {
                    "type": "object",
                    "properties": {
                        "log_content": {
                            "type": "string",
                            "description": "The log content to analyze"
                        }
                    },
                    "required": ["log_content"]
                }
            },
            {
                "name": "analyze_gc_log",
                "description": "Analyze GC log content for GC events, pause times, and memory usage",
                "inputSchema": {
                    "type": "object",
                    "properties": {
                        "gc_log_content": {
                            "type": "string",
                            "description": "The GC log content to analyze"
                        }
                    },
                    "required": ["gc_log_content"]
                }
            },
            {
                "name": "analyze_log_file",
                "description": "Analyze a log file from the filesystem",
                "inputSchema": {
                    "type": "object",
                    "properties": {
                        "file_path": {
                            "type": "string",
                            "description": "Path to the log file"
                        }
                    },
                    "required": ["file_path"]
                }
            }
        ]

    def handle_initialize(self, params: Dict) -> Dict:
        return {
            "protocolVersion": params.get("protocolVersion", "2024-11-05"),
            "capabilities": {
                "tools": {}
            },
            "serverInfo": {
                "name": "log-analysis-server",
                "version": "1.0.0"
            }
        }

    def handle_tools_list(self) -> Dict:
        return {
            "tools": self.tools
        }

    def handle_tools_call(self, calls: List[Dict]) -> Dict:
        results = []
        for call in calls:
            tool_name = call["name"]
            args = call.get("arguments", {})

            if tool_name == "analyze_application_log":
                result = self.analyze_application_log(args.get("log_content", ""))
            elif tool_name == "analyze_gc_log":
                result = self.analyze_gc_log(args.get("gc_log_content", ""))
            elif tool_name == "analyze_log_file":
                result = self.analyze_log_file(args.get("file_path", ""))
            else:
                result = {"error": f"Unknown tool: {tool_name}"}

            results.append({
                "content": [
                    {
                        "type": "text",
                        "text": json.dumps(result, indent=2, ensure_ascii=False)
                    }
                ]
            })

        return {
            "results": results
        }

    def analyze_application_log(self, log_content: str) -> Dict[str, Any]:
        """Analyze application log content."""
        lines = log_content.splitlines()

        error_count = 0
        warning_count = 0
        error_lines = []
        warning_lines = []
        error_patterns = {}

        error_pattern = re.compile(r'(?i)(error|exception|fatal|critical)')
        warn_pattern = re.compile(r'(?i)(warn|warning)')

        for line in lines:
            if error_pattern.search(line):
                error_count += 1
                error_lines.append(line)
                # Simple pattern extraction
                if 'exception' in line.lower():
                    error_patterns['exception'] = error_patterns.get('exception', 0) + 1
                elif 'error' in line.lower():
                    error_patterns['error'] = error_patterns.get('error', 0) + 1
            elif warn_pattern.search(line):
                warning_count += 1
                warning_lines.append(line)

        return {
            "total_lines": len(lines),
            "error_count": error_count,
            "warning_count": warning_count,
            "error_lines": error_lines[:10],  # Limit output
            "warning_lines": warning_lines[:10],
            "error_patterns": error_patterns,
            "summary": f"Found {error_count} errors and {warning_count} warnings in {len(lines)} lines"
        }

    def analyze_gc_log(self, gc_log_content: str) -> Dict[str, Any]:
        """Analyze GC log content."""
        lines = gc_log_content.splitlines()

        total_gc_events = 0
        full_gc_events = 0
        pause_times = []
        memory_before = []
        memory_after = []

        # Patterns for GC log analysis
        gc_pattern = re.compile(r'\[GC|\[Full GC')
        pause_pattern = re.compile(r'(\d+\.\d+)\s*secs')
        memory_pattern = re.compile(r'(\d+)K->(\d+)K\((\d+)K\)')

        for line in lines:
            if gc_pattern.search(line):
                total_gc_events += 1
                if '[Full GC' in line:
                    full_gc_events += 1

                # Extract pause time
                pause_match = pause_pattern.search(line)
                if pause_match:
                    try:
                        pause_times.append(float(pause_match.group(1)))
                    except ValueError:
                        pass

                # Extract memory usage
                mem_match = memory_pattern.search(line)
                if mem_match:
                    try:
                        before = int(mem_match.group(1))
                        after = int(mem_match.group(2))
                        memory_before.append(before)
                        memory_after.append(after)
                    except ValueError:
                        pass

        # Calculate statistics
        avg_pause = sum(pause_times) / len(pause_times) if pause_times else 0
        max_pause = max(pause_times) if pause_times else 0
        min_pause = min(pause_times) if pause_times else 0

        total_memory_freed = 0
        for before, after in zip(memory_before, memory_after):
            total_memory_freed += (before - after)

        return {
            "total_gc_events": total_gc_events,
            "full_gc_events": full_gc_events,
            "pause_times": pause_times,
            "memory_before_kb": memory_before,
            "memory_after_kb": memory_after,
            "average_pause_sec": avg_pause,
            "max_pause_sec": max_pause,
            "min_pause_sec": min_pause,
            "total_memory_freed_kb": total_memory_freed,
            "summary": f"Found {total_gc_events} GC events ({full_gc_events} full GCs). Average pause: {avg_pause:.3f}s"
        }

    def analyze_log_file(self, file_path: str) -> Dict[str, Any]:
        """Analyze a log file from filesystem."""
        try:
            with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()

            # Determine if it's a GC log or application log
            if any(keyword in content[:1000] for keyword in ['[GC', '[Full GC', 'GC(']):
                return self.analyze_gc_log(content)
            else:
                return self.analyze_application_log(content)
        except Exception as e:
            return {"error": str(e)}

    def run(self):
        """Run the MCP server."""
        while True:
            try:
                line = sys.stdin.readline()
                if not line:
                    break

                request = json.loads(line.strip())
                method = request.get("method")
                params = request.get("params", {})

                if method == "initialize":
                    response = self.handle_initialize(params)
                elif method == "tools/list":
                    response = self.handle_tools_list()
                elif method == "tools/call":
                    response = self.handle_tools_call(params.get("calls", []))
                else:
                    response = {"error": f"Unknown method: {method}"}

                response_json = json.dumps(response, ensure_ascii=False)
                sys.stdout.write(response_json + "\n")
                sys.stdout.flush()

            except Exception as e:
                error_response = json.dumps({"error": str(e)}, ensure_ascii=False)
                sys.stdout.write(error_response + "\n")
                sys.stdout.flush()

if __name__ == "__main__":
    server = MCPServer()
    print("MCP Server starting...", file=sys.stderr)
    server.run()