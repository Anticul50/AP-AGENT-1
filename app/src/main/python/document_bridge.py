"""Local lexical retrieval from explicitly selected UTF-8 documents."""
import re, unicodedata

def tokens(text):
    return set(re.findall(r"\w+", "".join(c for c in unicodedata.normalize("NFD", text.casefold()) if not unicodedata.combining(c))))

def search(text, query):
    if len(text) > 262144: raise ValueError("Document too large")
    q = tokens(query)
    if not q: return "Introdu termenii de căutare."
    lines = text.splitlines()
    chunks = [(i+1, "\n".join(lines[i:i+10])[:2000]) for i in range(0,len(lines),10)]
    ranked = sorted(((len(q & tokens(chunk)), i, chunk) for i,chunk in chunks), key=lambda x:(-x[0],x[1]))
    return "\n\n".join(f"Linia {i}: {chunk}" for score,i,chunk in ranked[:5] if score) or "Niciun fragment relevant."
