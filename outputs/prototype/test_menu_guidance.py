import unittest
from erp import menu_generator
from test_unified_menus import fixture
class MenuGuidanceTest(unittest.TestCase):
 def test_page_metadata_carries_guidance_and_sections_without_creating_routes(self):
  rows=fixture();rows[0]['parameters']={'description':'Start here','guidance':[{'title':'Tables','description':'Choose one.','route':'B'}],'sections':[{'title':'Data','routes':['B']}]}
  user={'group':'Z','studio':False,'menuAccess':True,'menuFlags':{}};header={'strings':['']*30,'numbers':['0']*150}
  root,pages,routes=menu_generator.render(rows,user,{'AA9001MASTER':header},lambda _: {'kind':'browser'}, {})
  self.assertEqual(pages[root]['description'],'Start here');self.assertEqual(pages[root]['guidance'][0]['route'],'B');self.assertEqual(pages[root]['sections'][0]['routes'],['B']);self.assertEqual(set(routes),{'B'})
if __name__=='__main__':unittest.main()
