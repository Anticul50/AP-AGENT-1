"""Local discovery using Jarvis's original tool contract; no external execution."""
import unicodedata
import re
from jarvis.tools.base import Tool
from jarvis.tools.types import ToolExecutionResult

CATALOG = (
 ('resources','resurse dispozitiv telefon','resurse'),
 ('apps','aplicatii instalate telefon','aplicații'),
 ('history','istoric comenzi','istoric'),
 ('memory','memorie amintiri preferinte','aminteste [termen]'),
 ('prompts','prompturi sabloane biblioteca','prompturi [termen]'),
 ('context','context proiect conversatii','context [termen]'),
 ('web','internet web cautare online','caută pe internet [termen]'),
 ('local_ai','model inteligenta artificiala ollama','AI local [model] [întrebare]'),
)
def tokens(s):
    return set(re.findall(r'\w+', ''.join(c for c in unicodedata.normalize('NFD',s.lower()) if not unicodedata.combining(c))))
class Discover(Tool):
    @property
    def name(self): return 'discover'
    @property
    def description(self): return 'Discover local commands without executing them'
    @property
    def inputSchema(self): return {'type':'object','properties':{'query':{'type':'string'}},'required':['query']}
    def run(self,args,context):
        q=args.get('query','') if isinstance(args,dict) else ''
        if not isinstance(q,str) or len(q)>1000: return ToolExecutionResult(False,'Interogare invalidă.')
        words=tokens(q)
        ranked=sorted(CATALOG,key=lambda x:-len(words & tokens(x[1])))
        rows=[x for x in ranked if not words or words & tokens(x[1])]
        return ToolExecutionResult(True,'\n'.join(x[2] for x in rows) or 'Niciun instrument local potrivit.')
def discover(query):
    result=Discover().run({'query':query},None)
    return result.reply_text
