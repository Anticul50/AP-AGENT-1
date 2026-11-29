"""Derived local index: no duplicate persistent personal data. Not neural embeddings."""
import hashlib
import json
import re
from memory_rank import normalize
from jarvis.utils.vector_store import PythonVectorStore
from jarvis.memory.graph import GraphMemoryStore, BRANCH_USER
from jarvis.memory.recall_gate import should_recall


def features(text):
    words = re.findall(r'\w{3,}', normalize(text))
    v = [0.0] * 512
    for word in words:
        for token in [word] + [word[i:i+3] for i in range(len(word)-2)]:
            h = int.from_bytes(hashlib.blake2b(token.encode(), digest_size=4).digest(), 'little')
            v[h % 512] += 1 if h & 512 else -1
    return v


def rank(query, candidates_json):
    items = json.loads(candidates_json)[-500:]
    q = features(query[:300])
    if not any(q) or not should_recall(query, []):
        return '[]'
    store = PythonVectorStore(':memory:')
    graph = GraphMemoryStore(':memory:')
    try:
        ids = {}
        for i, text in enumerate(items):
            if not isinstance(text, str):
                continue
            text = text[:2000]
            v = features(text)
            if any(v):
                store.add_vector(i, v)
            node = graph.create_node(str(i), '', normalize(text), BRANCH_USER)
            ids[node.id] = i
        scores = {i: 1-float(d) for i,d in store.search(q, 10) if d < 0.72}
        for node in graph.search_nodes(normalize(query[:300]), limit=10):
            if node.id in ids:
                i = ids[node.id]
                scores[i] = scores.get(i, 0) + 0.15
        return json.dumps(sorted(scores, key=scores.get, reverse=True)[:5])
    finally:
        graph.close()
