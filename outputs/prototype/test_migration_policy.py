import unittest
from erp.migration_policy import retired_kind,apply_report_scope,retired_relationship,field_overrides,related_read_state,related_read_binding,transient_table_reference,retired_metadata_record

def table(kind,comment='',label=''):
 s=['']*24;s[1]=label;s[18]=kind;s[23]=comment
 return {'strings':s}
class PolicyTests(unittest.TestCase):
 def test_java_replacements_retire_only_legacy_metadata(self):
  for key in ['AZ1018A024','AZ1001A010','AZ1333A013','AZ1333A014','AZ1312A010']:
   self.assertTrue(field_overrides(key)['compatibilityOnly'])
  for key in ['AZ1036A003','AZ1312A009','M24005A010','AZ1333A041']:
   self.assertIsNone(retired_relationship(key))
  for key in ['AZ1034','AZ1334','AZ1301']:
   self.assertTrue(retired_kind(dict(table(''),key_text=key)))
 def test_transient_object_does_not_imply_a_physical_table(self):
  self.assertTrue(transient_table_reference("AZ1001",("MF","4999")))
  self.assertFalse(transient_table_reference("AZ1001",("MF","4998")))
  self.assertFalse(transient_table_reference("AZ1439",("MF","4999")))
 def test_user_confirmed_dead_dictionary_records(self):
  self.assertTrue(retired_metadata_record("AZ1002","MF4279C000"))
  self.assertTrue(retired_metadata_record("AZ1333","AZ1311MASTER001000"))
  self.assertFalse(retired_metadata_record("AZ1002","MF4051C000"))
 def test_retired_tab_focus_does_not_retire_other_toolbar_fields(self):
  self.assertTrue(retired_metadata_record("AZ1312","M14005MASTER07","AZ1312A010"))
  self.assertFalse(retired_metadata_record("AZ1312","M14005MASTER07","AZ1312A009"))
 def test_all_note_flavors_use_inline_notes(self):
  self.assertEqual(retired_kind(table('Note','Not an SQL Table see AA-9089')),'inline_notes')
  self.assertEqual(retired_kind(table('Note','aparCustomerNotes')),'inline_notes')
 def test_retired_logs_use_application_trace(self):self.assertEqual(retired_kind(table('Log','Not an SQL Table see AA-9088')),'application_trace')
 def test_application_trace_and_business_logs_remain(self):
  self.assertIsNone(retired_kind(table('AppTrace','apaaApplicationTrace','Application Trace')))
  self.assertIsNone(retired_kind(table('Log','apicCASMonthlyLog','C A S Monthly Log')))
  self.assertIsNone(retired_kind(table('NotesType','','Notes Type')))
 def test_screen_wide_slot_is_compatibility_only(self):
  self.assertTrue(retired_relationship('AZ1033A036'));self.assertIsNone(field_overrides('AZ1033A036')['lookup']);self.assertFalse(field_overrides('AZ1033A035')['enabled'])
 def test_field_level_java_relationships_remain_active(self):
  for key in ['AZ1333A040','AZ1333A041','AZ1333A042','AZ1333A068','AZ1333A069']:
   self.assertIsNone(retired_relationship(key));self.assertEqual(field_overrides(key),{})
 def test_related_source_is_inactive_without_key_field(self):
  self.assertEqual(related_read_state('', 'M5','4020'),'unused_related_read')
  binding=related_read_binding('M54010THRM11','','M5','4020');self.assertFalse(binding['active']);self.assertFalse(binding['sourceOverrideActive']);self.assertEqual(binding['sourceTable'],'M54010')
 def test_related_source_defaults_match_java(self):
  for module,table in [('', '4020'),('M5','0000')]:
   self.assertEqual(related_read_state('A001',module,table),'default_related_read_source');self.assertEqual(related_read_binding('M54010THRM11','A001',module,table)['sourceTable'],'M54010')
 def test_active_source_override_is_not_ignored(self):
  binding=related_read_binding('M54010THRM11','A001','M5','4020');self.assertTrue(binding['active']);self.assertTrue(binding['sourceOverrideActive']);self.assertEqual(binding['sourceTable'],'M54020')
  self.assertEqual(related_read_state('A001','M5',''),'explicit_related_read_source')
 def test_scope_excludes_source_or_target_and_preserves_history(self):
  r={'definitionIssues':[{'field':'AZ1101C001'},{'field':'MF4000A001'},{'field':'MF4000A002'}]};ignored={'AZ1101':{}}
  apply_report_scope(r,ignored,{'MF4000A001':'AZ1101'})
  self.assertEqual(r['definitionIssues'],[{'field':'MF4000A002'}]);self.assertEqual(len(r['ignoredLegacy']['definitionIssues']),2)
  apply_report_scope(r,ignored,{'MF4000A001':'AZ1101'});self.assertEqual(len(r['ignoredLegacy']['definitionIssues']),2)
if __name__=='__main__':unittest.main(verbosity=2)
