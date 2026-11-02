import copy,unittest
from erp import positioning as p,layout,beans,native,metadata as m
from erp.db import connect
class PositioningTests(unittest.TestCase):
 def record(self):
  n=['0']*97;n[1]='10';n[2]='2';n[7]='3';n[8]='4';n[4]='20';n[5]='2';return {'strings':['']*90,'numbers':n}
 def test_legacy_fallback_and_independent_web_coordinates(self):
  r=self.record();self.assertEqual(layout.field(r)['data']['x'],80)
  r['numbers'][90:97]=['83','42','29','78','165','42','1'];f=layout.field(r)
  self.assertEqual((f['data']['x'],f['data']['y']),(83,42));self.assertEqual((f['data']['javaX'],f['data']['javaY']),(80,38));self.assertFalse(f['unpinned'])
 def test_gui_snaps_changed_axes_and_keeps_other_offsets_and_pinning(self):
  r=self.record();n=r['numbers'];n[22]='7';n[12]='4';original={'x':87,'y':38,'labelX':28,'labelY':76,'descX':160,'descY':38};model={**original,'x':83,'y':42};p.gui_field(n,model,original)
  self.assertEqual((n[1],n[2],n[22],n[23]),('10','2','0','0'));self.assertEqual((n[90],n[91],n[96]),('83','42','1'));self.assertEqual(n[12],'4');self.assertEqual(n[61],'0')
 def test_details_direction_conflict_and_zero_offsets(self):
  r=self.record();r['numbers'][96]='1';r['numbers'][90]='83';before=copy.deepcopy(r);r['numbers'][1]='12';r['numbers'][22]='4';changed={'N001'};p.reconcile('AZ1333',r,changed,before)
  self.assertEqual(r['numbers'][90],'96');self.assertEqual(r['numbers'][22],'0')
  before=copy.deepcopy(r);r['numbers'][90]='101';changed={'N090'};p.reconcile('AZ1333',r,changed,before);self.assertEqual(r['numbers'][1],'13')
  r['numbers'][90]='83';r['numbers'][1]='20'
  with self.assertRaises(ValueError):p.reconcile('AZ1333',r,{'N090','N001'},before)
 def test_activation_seeds_other_coordinates_and_explicit_disable(self):
  r=self.record();before=copy.deepcopy(r);r['numbers'][90]='83';changed={'N090'};p.reconcile('AZ1333',r,changed,before)
  self.assertEqual(r['numbers'][92],'24');self.assertEqual(r['numbers'][93],'76');self.assertEqual(r['numbers'][96],'1')
  before=copy.deepcopy(r);r['numbers'][96]='0';p.reconcile('AZ1333',r,{'N096'},before);self.assertEqual(r['numbers'][96],'0')
 def test_panel_uses_web_pixels_and_nearest_grid_without_offsets(self):
  r=self.record();n=r['numbers'];p.gui_object(n,{'x':83,'y':42},{'x':80,'y':38});self.assertEqual((n[0],n[2]),('10','2'));self.assertEqual(p.object_position(r)['x'],83)
 def test_details_panel_row_edit_moves_absolute_to_java_grid(self):
  native.begin_request();plan=beans.definition('AZ1633');key='AZ1033WFLDS 001000';original=beans.read(plan,key)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    beans.write(plan,key,{'N002':'4'},beans.version(original),q);after=beans.read(plan,key,q)
    self.assertEqual(int(after['numbers'][2]),4);self.assertEqual(int(after['numbers'][91]),76);self.assertEqual(after['numbers'][90],original['numbers'][90])
   finally:db.rollback()
 def test_details_field_row_and_column_write_native_absolute_pixels(self):
  native.begin_request();plan=beans.definition('AZ1333');key='AZ1033WHEAD 000100';original=beans.read(plan,key)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    beans.write(plan,key,{'N001':'17','N002':'7'},beans.version(original),q);after=beans.read(plan,key,q)
    self.assertEqual([int(after['numbers'][i]) for i in [1,2,90,91]],[17,7,136,133]);self.assertEqual([int(after['numbers'][i]) for i in [22,23]],[0,0]);self.assertEqual(after['numbers'][61],original['numbers'][61]);self.assertEqual(after['strings'],original['strings'])
   finally:db.rollback()
 def test_details_panel_column_and_row_write_native_absolute_pixels(self):
  native.begin_request();plan=beans.definition('AZ1633');key='AZ1033WFLDS 001000';original=beans.read(plan,key)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    beans.write(plan,key,{'N000':'17','N002':'7'},beans.version(original),q);after=beans.read(plan,key,q)
    self.assertEqual([int(after['numbers'][i]) for i in [0,2,90,91]],[17,7,136,133]);self.assertEqual(after['strings'],original['strings'])
   finally:db.rollback()
 def test_fractional_positions_are_rejected(self):
  r=self.record();before=copy.deepcopy(r);r['numbers'][90]='83.25'
  with self.assertRaises(ValueError):p.reconcile('AZ1333',r,{'N090'},before)
  with self.assertRaises(ValueError):p.gui_field(before['numbers'],{'x':83.25,'y':38,'labelX':24,'labelY':76,'descX':160,'descY':38},None)
  r=self.record();r['numbers'][1]='10.5'
  with self.assertRaises(ValueError):p.reconcile('AZ1333',r,{'N001'},self.record())
 def test_standard_sql_writer_reconciles_and_preserves_unrelated_values(self):
  native.begin_request();plan=beans.definition('AZ1333');key='AZ1033WHEAD 000100';original=beans.read(plan,key)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    beans.write(plan,key,{'N090':'83','N091':'42'},beans.version(original),q);after=beans.read(plan,key,q)
    self.assertEqual(float(after['numbers'][90]),83);self.assertEqual(float(after['numbers'][1]),10);self.assertEqual(float(after['numbers'][22]),0);self.assertEqual(after['strings'],original['strings']);self.assertEqual(after['numbers'][61],original['numbers'][61])
    with self.assertRaises(native.Conflict):beans.write(plan,key,{'N090':'84'},beans.version(original),q)
   finally:db.rollback()
  self.assertEqual(beans.version(beans.read(plan,key)),beans.version(original))
