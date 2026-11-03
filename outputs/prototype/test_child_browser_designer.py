"""Shared metadata writer round trips for child-list design objects."""
import copy,unittest
from erp import screen_designer as sd,metadata as m,native,frames,sql_storage
from erp.db import connect,query
USER={'username':'CHILD_DESIGNER_TEST','group':'Z','studio':True}
CID='AZ1791UTBROW';CONTENT='AZ1791UTCHLD'
class ChildBrowserDesignerTests(unittest.TestCase):
 def test_create_edit_preserve_and_hide_child_list(self):
  self.assertFalse(m.records('AZ1039',keys=[CID]));self.addCleanup(self.cleanup)
  child={'id':'new:browser','title':'Test children','browser':'AZ1792CHILDS','editScreen':'AZ1792MASTER','defaultCommand':'','x':0,'y':0,'width':640,'height':304,'hidden':False}
  doc={'id':CID,'title':'Disposable child designer test','new':True,'width':1000,'height':760,'header':CID,'tabs':[{'id':'new:tab','title':'Children','screen':CONTENT}],'buttons':[],'screens':{s:{'id':s,'title':'Test content','fields':[],'panels':[],'browsers':[child] if s==CONTENT else []} for s in [CID,CONTENT]},'base':{}}
  result=sd.save(USER,{'document':doc,'base':{}});doc=result['document'];b=doc['screens'][CONTENT]['browsers'][0]
  self.assertIn({'table':'AZ1633','owner':CONTENT,'temporary':'new:browser','id':b['id']},result['identities'])
  self.assertEqual(b['browser'],'AZ1792CHILDS');self.assertEqual(b['resolvedEditor'],'AZ1792MASTER');self.assertEqual(b['relationships'][0]['parent'],'AZ1791')
  self.assertFalse(sd.save(USER,{'document':copy.deepcopy(doc),'base':doc['base']})['sources'])
  # A parent without the browsers property is an older editor, not a delete request.
  old=copy.deepcopy(doc);old['screens'][CONTENT].pop('browsers')
  self.assertFalse(sd.save(USER,{'document':old,'base':old['base']})['sources'])
  b.update(title='Adjusted children',x=16,y=19,width=720,height=342)
  sd.save(USER,{'document':doc,'base':doc['base']});fresh=sd.document(CID);changed=fresh['screens'][CONTENT]['browsers'][0]
  self.assertEqual((changed['x'],changed['y'],changed['width'],changed['height']),(16,19,720,342))
  runtime=frames.definition(CID)['screens'][CONTENT]['embeddedBrowsers'][0];self.assertEqual(runtime['title'],'Adjusted children');self.assertEqual(runtime['geometry']['width'],720)
  bad=copy.deepcopy(fresh);bad['screens'][CONTENT]['browsers'][0]['browser']='HR7020MASTER'
  with self.assertRaises(ValueError):sd.save(USER,{'document':bad,'base':bad['base']})
  unrelated={'id':'AZ1792UTBAD','title':'Invalid parent context','new':True,'width':1000,'height':760,'header':None,'tabs':[{'id':'new:tab','title':'Children','screen':CONTENT}],'screens':{CONTENT:copy.deepcopy(fresh['screens'][CONTENT])},'buttons':[],'base':fresh['base']}
  with self.assertRaisesRegex(ValueError,'parent relationship'):sd.save(USER,{'document':unrelated,'base':unrelated['base']})
  self.assertFalse(m.records('AZ1039',keys=['AZ1792UTBAD']))
  fresh['screens'][CONTENT]['browsers'][0]['removed']=True
  sd.save(USER,{'document':fresh,'base':fresh['base']});self.assertTrue(sd.document(CID)['screens'][CONTENT]['browsers'][0]['hidden'])
  with self.assertRaises(native.Conflict):sd.save(USER,{'document':doc,'base':doc['base']})
 def cleanup(self):
  with connect() as db,db.cursor() as q:
   for table in reversed(sd.TABLES):
    spec=sql_storage.definition(m.source(table)['id'])
    q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s OR __legacy_key LIKE %s',[CID+'%',CONTENT+'%'])
   q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key)=%s',['EDIT'+CID])
  m.CACHE.clear();frames.CACHE.clear();native.invalidate()
if __name__=='__main__':unittest.main()
