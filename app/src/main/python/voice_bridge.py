from jarvis.listening.echo_detection import EchoDetector
from jarvis.listening.transcript_buffer import TranscriptBuffer
from jarvis.listening.speech_context import SpeechContext
import time
_detector = EchoDetector()
_buffer = TranscriptBuffer()
_spoken = ''
def reset():
    global _detector, _spoken
    _detector = EchoDetector(); _buffer.clear(); _spoken = ''
def start(text):
    global _spoken
    _spoken = text; _detector.track_tts_start(text)
def finish():
    _detector.track_tts_finish()
def is_echo(text, speaking):
    return _detector.is_hot_window_echo(text, _spoken) if _spoken else False
def record(text):
    now = time.time(); _buffer.add(text, now, now)
def context(text):
    return SpeechContext.capture(_buffer.get_all(), current_text=text, last_tts=_spoken).render()
