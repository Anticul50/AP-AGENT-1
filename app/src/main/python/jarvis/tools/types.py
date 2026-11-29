from dataclasses import dataclass
@dataclass
class ToolExecutionResult:
    success: bool
    reply_text: str
