def is_tool_message(msg: dict) -> bool:
    """True if a message is a tool-call request or a tool-result.

    Covers both protocols Jarvis speaks:
    - Native: ``role="tool"`` for results, or ``role="assistant"`` carrying
      a non-empty ``tool_calls`` list for the outbound call.
    - Text-tool fallback (small models): the tool result is appended as a
      ``role="user"`` message tagged with ``tool_name``. The tagging is
      done by the reply engine in `src/jarvis/reply/engine.py` (see the
      text-tool branch where ``"tool_name": tool_name`` is attached to
      the synthetic user message).
    """
    if not isinstance(msg, dict):
        return False
    role = msg.get("role")
    if role == "tool":
        return True
    if role == "assistant" and msg.get("tool_calls"):
        return True
    if role == "user" and msg.get("tool_name"):
        return True
    return False


