import json
import unittest
from memory_vector import rank
from jarvis.memory.recall_gate import should_recall
from jarvis.utils.vector_store import PythonVectorStore

class MemoryVectorTest(unittest.TestCase):
    def test_retrieval(self):
        self.assertEqual(json.loads(rank('accesibilitate',json.dumps(['accesibilitatea siteului','reteta supa'])))[0],0)
    def test_empty(self):
        self.assertEqual(rank('', '["test"]'),'[]')
    def test_no_stale(self):
        rank('accesibilitate','["accesibilitate"]')
        self.assertEqual(rank('accesibilitate','[]'),'[]')
    def test_gate(self):
        self.assertFalse(should_recall('accessibility report',[{'role':'tool','content':'accessibility report'}]))
    def test_vector(self):
        s=PythonVectorStore(':memory:'); s.add_vector(1,[1,0]); s.add_vector(2,[0,1]); self.assertEqual(s.search([1,0])[0][0],1)
