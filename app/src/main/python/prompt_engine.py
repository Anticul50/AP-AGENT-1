"""Local prompt catalogue. Imported instructions are never executed."""
import csv, sqlite3, re, unicodedata, json

def tokens(text):
    return set(re.findall(r'[^\W_]{3,}', ''.join(c for c in unicodedata.normalize('NFD',text.lower()) if not unicodedata.combining(c))))

def initialize(db, source):
    csv.field_size_limit(100_000_000)
    with sqlite3.connect(db) as con:
        con.execute('CREATE TABLE IF NOT EXISTS prompts(id INTEGER PRIMARY KEY, title TEXT, body TEXT, kind TEXT, contributor TEXT, dev TEXT, personal INTEGER DEFAULT 0)')
        con.execute('CREATE TABLE IF NOT EXISTS metadata(key TEXT PRIMARY KEY)')
        if not con.execute("SELECT 1 FROM metadata WHERE key='upstream-v1'").fetchone():
            with open(source, encoding='utf-8-sig', newline='') as f:
                con.executemany('INSERT INTO prompts(title,body,kind,contributor,dev) VALUES(?,?,?,?,?)', ((r['act'],r['prompt'],r['type'],r['contributor'],r['for_devs']) for r in csv.DictReader(f)))
            con.execute("INSERT INTO metadata VALUES('upstream-v1')")

def search(db, query, limit=20):
    q=tokens(query); matches=[]
    with sqlite3.connect(db) as con:
        for i,title,kind in con.execute('SELECT id,title,kind FROM prompts'):
            score=len(q & tokens(title+' '+kind))
            if score or not q: matches.append((score,i,title,kind))
    return json.dumps([{'id':i,'title':t,'type':k} for _,i,t,k in sorted(matches,key=lambda x:(-x[0],x[1]))[:max(1,min(int(limit),50))]],ensure_ascii=False)

def get(db, ident):
    with sqlite3.connect(db) as con:
        row=con.execute('SELECT body FROM prompts WHERE id=?',(int(ident),)).fetchone()
    return row[0] if row else ''

def save(db,title,body):
    if not title.strip() or not body.strip(): raise ValueError('Empty prompt')
    with sqlite3.connect(db) as con:
        return con.execute("INSERT INTO prompts(title,body,kind,contributor,dev,personal) VALUES(?,?,'personal','','',1)",(title,body)).lastrowid
