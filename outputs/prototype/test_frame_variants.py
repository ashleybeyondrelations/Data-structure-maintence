import copy,unittest
from unittest.mock import patch
from erp import frame_variants as v

def row(key,mobile=False,alternate='',group=''):
 r={'key_text':key,'strings':['']*95,'numbers':['0']*100};r['strings'][38]=alternate;r['strings'][39]=group;r['numbers'][38]=str(int(mobile));return r
class FrameVariantTests(unittest.TestCase):
 def test_explicit_mobile_and_desktop_selection(self):
  desktop=row('AA9001MASTER',alternate='MOBILE');mobile=row('AA9001MOBILE',True,'MASTER')
  with patch.object(v.m,'records',return_value=[desktop,mobile]):
   self.assertEqual(v.select('AA9001MASTER','mobile'),'AA9001MOBILE');self.assertEqual(v.select('AA9001MASTER'),'AA9001MASTER');self.assertEqual(v.select('AA9001MOBILE','desktop'),'AA9001MASTER')
 def test_backlink_requires_unique_flagged_mobile(self):
  desktop=row('AA9001MASTER');mobile=row('AA9001MOBILE',True,'MASTER')
  self.assertEqual(v.mobile_target(desktop,[desktop,mobile]),mobile)
  self.assertIsNone(v.mobile_target(desktop,[desktop,mobile,row('AA9001MOBIL2',True,'MASTER')]))
  self.assertIsNone(v.mobile_target(desktop,[desktop,row('AA9001MOBILE',False,'MASTER')]))
 def test_missing_wrong_flag_cross_table_hidden_or_denied_falls_back(self):
  for target in [None,row('AA9001MOBILE'),row('BB9001MOBILE',True),row('AA9001MOBILE',True,group='Z')]:
   desktop=row('AA9001MASTER',alternate='MOBILE');rows=[desktop]+([target] if target else [])
   with patch.object(v.m,'records',return_value=rows):self.assertEqual(v.select(desktop['key_text'],'mobile',{'group':'A'}),desktop['key_text'])
  target=row('AA9001MOBILE',True);target['numbers'][92]='1'
  with patch.object(v.m,'records',return_value=[row('AA9001MASTER',alternate='MOBILE'),target]):self.assertEqual(v.select('AA9001MASTER','mobile',{'group':'Z'}),'AA9001MASTER')
 def test_no_recursive_cycles_or_unknown_modes(self):
  rows=[row('AA9001MASTER',False,'MASTER')]
  with patch.object(v.m,'records',return_value=rows):self.assertEqual(v.select('AA9001MASTER','mobile'),'AA9001MASTER')
  with self.assertRaises(ValueError):v.select('AA9001MASTER','arbitrary')
 def test_navigation_inherits_only_authorized_mobile_links(self):
  from erp import navigation as nav
  desktop=row('AA9001MASTER',alternate='MOBILE');desktop['strings'][15]='OLDPAN'
  for group in ['', 'Z']:
   mobile=row('AA9001MOBILE',True,'MASTER',group=group);mobile['strings'][15]='NEWPAN'
   panels=[{'key_text':key,'strings':['',key],'numbers':[]} for key in ['AA9001OLDPAN','AA9001NEWPAN']]
   def records(table,**kwargs):return {'AZ1039':[desktop,mobile],'AZ1033':panels}.get(table,[])
   with patch.object(nav,'CACHE',{}),patch.object(nav.m,'records',side_effect=records),patch.object(nav.m,'epoch',return_value='variant-navigation-test-'+group),patch.object(nav.m,'source',return_value=None),patch.object(nav.m,'query',return_value=[]),patch.object(nav.menu_permissions,'state',return_value=({},'fixture')),patch.object(nav.menu_generator,'render',return_value=('ROOT',{}, {'route':{'screen':'AA9001MASTER','table':'AA9001'}})):
    result=nav.graph({'group':'A','studio':False})
   self.assertIn('AA9001OLDPAN',result['screens'])
   if not group:self.assertTrue({'AA9001MOBILE','AA9001NEWPAN'}<=result['screens'])
   else:self.assertNotIn('AA9001MOBILE',result['screens']);self.assertNotIn('AA9001NEWPAN',result['screens'])
 def test_generation_offer_requires_studio_and_absent_variant(self):
  desktop=row('AA9001MASTER')
  with patch.object(v.m,'records',return_value=[desktop]):
   self.assertTrue(v.can_generate(desktop['key_text'],{'studio':True}))
   self.assertFalse(v.can_generate(desktop['key_text'],{'studio':False}))
  mobile=row('AA9001MOBILE',True,'MASTER')
  with patch.object(v.m,'records',return_value=[desktop,mobile]):self.assertFalse(v.can_generate(desktop['key_text'],{'studio':True}))
 def test_absent_object_ids_are_copied_as_null_references(self):
  field=row('AA9001MASTER001000');field['strings'][13]='000000';field['strings'][14]='001200';field['strings'][39]='000000'
  v.normalize_object_refs(field)
  self.assertEqual([field['strings'][i] for i in [13,14,39]],['','001200',''])
 def test_mobile_tabs_inherit_desktop_permission_identity(self):
  from erp import security
  frame={'id':'AA9001MOBILE','securitySourceFrameId':'AA9001MASTER','enforceSecurity':True,'panels':[{'id':'AA9001MOBILE 001000'}]}
  with patch.object(security,'check',return_value=False) as check:
   result=security.tabs(frame,{'group':'A'},{'MF4000':[],'AA9086':[],'HR7315':[]})
  self.assertFalse(result['AA9001MOBILE 001000']['edit'])
  self.assertEqual(check.call_args.args[2],['AA','9001','MASTER','001000','TabEdit'])
 def test_pair_validation(self):
  with patch.object(v.m,'records',return_value=[row('AA9001MOBILE',True)]):self.assertEqual(v.validate('AA9001MASTER','AA9001MOBILE',False),'MOBILE')
  for alt,flag in [('MASTER',False),('BB9001MOBILE',False),('',1)]:
   with self.assertRaises(ValueError):v.validate('AA9001MASTER',alt,flag)
 def test_vertical_reflow_preserves_nested_groups_order_and_bindings(self):
  panels=[{'id':'outer','kind':'vertical','x':0,'y':0,'width':800,'height':600},{'id':'inner','kind':'horizontal','x':10,'y':10,'width':700,'height':500}]
  fields=[{'id':str(i),'field':'AA9001A003','x':100+i*240,'y':60,'width':40,'label':'A long enough field label','ui':{'kind':'textarea'} if i else {},'rows':4,'defaultValue':'preserve','panelRefs':{'horizontal':'inner'}} for i in range(2)]
  content={'panels':panels,'fields':fields};before=copy.deepcopy(content);model,embedded,height=v.reflow(content,[],352)
  self.assertEqual(content,before);self.assertEqual(model['fields'][0]['x'],model['fields'][1]['x']);self.assertGreater(model['fields'][1]['y'],model['fields'][0]['y']+32)
  self.assertEqual([f['defaultValue'] for f in model['fields']],['preserve','preserve']);self.assertGreater(model['panels'][0]['height'],model['panels'][1]['height'])
  for p in model['panels']:self.assertLessEqual(p['x']+p['width'],352)
  self.assertGreater(height,model['fields'][1]['y']+76)
 def test_side_by_side_panels_stack_and_wide_fields_collapse(self):
  panels=[{'id':'left','kind':'horizontal','x':0,'y':0,'width':450,'height':200},{'id':'right','kind':'horizontal','x':460,'y':0,'width':450,'height':200}]
  fields=[{'id':str(i),'field':'AA9001A001','x':x,'y':40,'width':60,'label':'Description','panelRefs':{'horizontal':owner}} for i,(x,owner) in enumerate([(20,'left'),(240,'left'),(480,'right')])]
  result,_,height=v.reflow({'panels':panels,'fields':fields},[],320)
  left,right=result['panels'];self.assertGreater(right['y'],left['y']+left['height'])
  a,b,c=result['fields'];self.assertEqual(a['x'],b['x']);self.assertGreater(b['y'],a['y']+32)
  for f in result['fields']:self.assertLessEqual(f['x']+f['width']*8+(32 if f.get('lookup') else 0),320)
 def test_deep_nesting_does_not_push_date_controls_off_canvas(self):
  panels=[{'id':str(i),'kind':'horizontal','x':i*5,'y':i*5,'width':1000-i*10,'height':1000-i*10} for i in range(12)]
  field={'id':'date','field':'AA9001N001','x':100,'y':100,'width':30,'label':'Date','ui':{'kind':'datetime'},'panelRefs':{'horizontal':'11'}}
  result,_,_=v.reflow({'panels':panels,'fields':[field]},[],320)
  self.assertLessEqual(result['fields'][0]['x']+225,320)
  for p in result['panels']:self.assertLessEqual(p['x']+p['width'],320)
 def test_embedded_browser_gets_its_own_vertical_slot(self):
  obj=row('AA9001MASTER005000');obj['numbers'][5]='1';obj['numbers'][0]='20';obj['numbers'][2]='2';obj['numbers'][1]='80';obj['numbers'][3]='15'
  _,embeds,height=v.reflow({'fields':[],'panels':[]},[obj]);self.assertEqual(embeds[0]['width'],296);self.assertGreater(height,embeds[0]['height'])
class MobileRefinementTests(unittest.TestCase):
 def field(self,id,x=0,y=0,width=6,kind='text',**extra):
  return {'id':id,'field':'AA9001A001','x':x,'y':y,'width':width,'label':id,'ui':{'kind':kind},**extra}
 def test_short_source_neighbors_share_row_but_long_fields_do_not(self):
  fields=[self.field('Quantity'),self.field('Unit',x=180),self.field('Description',y=40,width=50),self.field('Later',y=80)]
  result,_,_=v.reflow({'panels':[],'fields':fields},[],352);a,b,long,later=result['fields']
  self.assertEqual(a['labelY'],b['labelY']);self.assertGreater(b['x'],a['x']);self.assertGreater(long['labelY'],a['y']+32);self.assertGreater(later['labelY'],long['y']+32)
  self.assertLessEqual(b['x']+b['width']*8,352)
 def test_lookup_and_related_description_are_not_paired(self):
  fields=[self.field('Customer',lookup={'table':'AA9001'}),self.field('Other',x=150),self.field('Related',y=40,descHidden=False),self.field('Next',x=150,y=40)]
  result,_,_=v.reflow({'panels':[],'fields':fields},[],320)
  for a,b in zip(result['fields'],result['fields'][1:]):self.assertGreater(b['labelY'],a['labelY'])
 def test_empty_panels_collapse_and_duplicate_nested_titles_are_suppressed(self):
  panels=[{'id':'outer','x':0,'y':0,'width':900,'height':500,'title':'Identity'}, {'id':'inner','x':5,'y':5,'width':800,'height':400,'title':'Identity'}, {'id':'empty','x':10,'y':600,'width':700,'height':300,'title':'Unused'}]
  f=self.field('Name',x=20,y=20,width=40,panelRefs={'horizontal':'inner'});panels[1]['kind']='horizontal'
  result,_,_=v.reflow({'panels':panels,'fields':[f]},[],352)
  by={p['id']:p for p in result['panels']};self.assertEqual(by['inner']['title'],'');self.assertEqual(by['empty']['height'],0);self.assertEqual(panels[1]['title'],'Identity')
 def test_hidden_vertical_caption_does_not_erase_visible_child_heading(self):
  panels=[{'id':'outer','kind':'vertical','x':0,'y':0,'width':900,'height':500,'title':'Identity','border':''},{'id':'inner','kind':'horizontal','x':5,'y':5,'width':800,'height':400,'title':'Identity'}]
  result,_,_=v.reflow({'panels':panels,'fields':[self.field('Name',x=20,y=20,width=40)]},[],352)
  self.assertEqual(result['panels'][1]['title'],'Identity')
 def test_serialization_replaces_stale_absolutes_and_keeps_integer_grid_offsets_zero(self):
  from erp import layout,positioning
  f=self.field('Name',x=500,y=100,width=40);content,_,_=v.reflow({'panels':[],'fields':[f]},[],352);f=content['fields'][0]
  record=row('AA9001MOBILE001000');record['numbers'][90:97]=['500','100','400','100','900','100','1']
  v.apply_mobile_field(record,f);placed=layout.field(record)
  self.assertEqual((placed['data']['x'],placed['data']['y']),(f['x'],f['y']))
  for _,a,l,t,u in positioning.PARTS:
   self.assertEqual(float(record['numbers'][a]),int(float(record['numbers'][a])));self.assertEqual(float(record['numbers'][l]),int(float(record['numbers'][l])));self.assertEqual(record['numbers'][t],'0')
  obj=row('AA9001MOBILE002000');obj['numbers'][90:97]=['900','900','0','0','0','0','1'];v.apply_mobile_object(obj,{'x':12,'y':38,'width':320,'height':228})
  self.assertEqual(positioning.object_position(obj)['x'],12);self.assertEqual(positioning.object_position(obj)['y'],38)
 def test_embedded_source_uses_absolute_position_for_group_membership(self):
  panel={'id':'p','kind':'horizontal','x':400,'y':200,'width':300,'height':300};obj=row('AA9001MASTER005000');obj['numbers'][5]='1';obj['numbers'][90]='420';obj['numbers'][91]='220';obj['numbers'][96]='1'
  model,embeds,_=v.reflow({'panels':[panel],'fields':[]},[obj]);self.assertGreater(embeds[0]['y'],model['panels'][0]['y']);self.assertGreater(model['panels'][0]['height'],embeds[0]['height'])

if __name__=='__main__':unittest.main()
