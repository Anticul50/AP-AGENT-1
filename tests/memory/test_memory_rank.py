import unittest,json
from memory_rank import rank
class MemoryRankTest(unittest.TestCase):
 def test_typo(self): self.assertEqual(json.loads(rank('accesibiltate',json.dumps(['accesibilitate','catering']))),[0])
 def test_diacritics(self): self.assertEqual(json.loads(rank('conversatie',json.dumps(['conversație']))),[0])
 def test_unrelated(self): self.assertEqual(json.loads(rank('elefant',json.dumps(['catering']))),[])
 def test_empty(self): self.assertEqual(rank('', '[]'),'[]')
if __name__=='__main__': unittest.main()
