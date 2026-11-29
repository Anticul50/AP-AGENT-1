"""Offline approximate retrieval using the original Jarvis fuzzy matcher."""
import json
import re
import unicodedata
from jarvis.utils.fuzzy_search import fuzzy_match_results, RAPIDFUZZ_AVAILABLE


def normalize(text):
    return ''.join(c for c in unicodedata.normalize('NFD', text.casefold()) if not unicodedata.combining(c))


def rank(query, candidates_json):
    query = normalize(query)[:300].strip()
    candidates = json.loads(candidates_json)
    if not RAPIDFUZZ_AVAILABLE or len(query) < 4:
        return '[]'
    words = set(re.findall(r'\w{4,}', query))
    if not words:
        return '[]'
    candidates = [(i, normalize(t)[:2000]) for i, t in enumerate(candidates[:500]) if isinstance(t, str)]
    results = fuzzy_match_results(query, candidates, threshold=85)
    return json.dumps([i for i, _, _ in results[:5]])
