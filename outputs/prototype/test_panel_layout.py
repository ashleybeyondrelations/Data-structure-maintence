import unittest
from erp.panel_layout import parents
from erp import layout
class PanelHierarchyTests(unittest.TestCase):
 def test_smallest_strict_container_wins(self):
  root={'id':'outer','x':0,'y':0,'width':600,'height':400};child={'id':'middle','x':16,'y':19,'width':400,'height':300};inner={'id':'inner','x':32,'y':38,'width':200,'height':100}
  self.assertEqual(parents([inner,root,child]),{'inner':'middle','outer':None,'middle':'outer'})
 def test_equal_bounds_do_not_form_a_cycle_and_hidden_panels_are_excluded(self):
  p={'id':'one','x':0,'y':0,'width':100,'height':100};self.assertEqual(parents([p,{**p,'id':'two'}]),{'one':None,'two':None});self.assertEqual(parents([p,{**p,'id':'hidden','width':200,'hidden':True}]),{'one':None})
 def test_vertical_and_horizontal_panels_and_titles_are_rendered(self):
  def panel(id,x,y,w,h,kind):
   s=['']*25;n=[0]*25;s[3]='Title';s[5]='Footer';s[4]='CENTER';s[6]='RIGHT';n[0:4]=[x,w,y,h];n[15 if kind=='vertical' else 16]=1;return {'key_text':id,'strings':s,'numbers':n}
  value=layout.screen([panel('outer',0,0,80,20,'vertical'),panel('inner',2,1,40,5,'horizontal')],[]);self.assertEqual(len(value['panels']),2);by={p['id']:p for p in value['panels']};self.assertEqual(by['inner']['parent'],'outer');self.assertEqual(by['outer']['bottomTitle'],'Footer');self.assertEqual(by['inner']['titleAlign'],'CENTER')
 def test_textarea_growth_expands_ancestors_without_losing_parent(self):
  def p(id,x,y,w,h):
   s=['']*25;n=[0]*25;n[0:4]=[x,w,y,h];n[16]=1;return {'key_text':id,'strings':s,'numbers':n}
  field={'ignored':False,'ui':{'kind':'textarea','rows':12},'placement':{'data':{'x':40,'y':57}},'displayLength':20};value=layout.screen([p('outer',0,0,80,8),p('inner',2,1,40,5)],[field]);by={p['id']:p for p in value['panels']};self.assertEqual(by['inner']['parent'],'outer');self.assertGreaterEqual(by['outer']['height'],by['inner']['y']+by['inner']['height'])
