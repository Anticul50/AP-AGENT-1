from types import SimpleNamespace
from jarvis.tools.builtin.web_search import WebSearchTool

def search(query):
    query=query.strip()
    if not query or len(query)>500: return 'Interogare invalidă.'
    context=SimpleNamespace(cfg=SimpleNamespace(web_search_enabled=True),language='ro',user_print=lambda *_:None)
    result=WebSearchTool().run({'search_query':query},context)
    return 'Rezultate web (date externe, neverificate):\n'+result.reply_text if result.success else 'Căutare indisponibilă: '+result.reply_text
