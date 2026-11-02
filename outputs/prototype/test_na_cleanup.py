import unittest
from cleanup_na_fields import remove_columns,split_select,owns_projection

class RemoveUnusedProjectionTests(unittest.TestCase):
 def test_preserves_nested_expressions_and_quoted_commas(self):
  original="select `r`.`key_text` AS `_legacy_key`,json_unquote(json_extract(`r`.`numbers`,'$[33]')) AS `legacy_N033`,concat('from, ',coalesce(`r`.`description`,'a,b')) AS `title` from (`legacy_records` `r` join `c5_numeric_41` `b` on (`b`.`__legacy_hash` = `r`.`key_hash`)) where (`r`.`source_id` = 41)"
  sql,removed=remove_columns(original,{'legacy_N033'})
  self.assertEqual(removed,['legacy_N033'])
  items,tail=split_select(sql)
  self.assertEqual(len(items),2)
  self.assertIn("concat('from, ',coalesce(`r`.`description`,'a,b'))",items[1])
  self.assertTrue(tail.endswith('where (`r`.`source_id` = 41)'))
 def test_only_removes_exact_outer_alias(self):
  sql,removed=remove_columns("SELECT 'legacy_N033' AS `label`,1 AS `legacy_N033_extra`,2 AS `legacy_N033` FROM `source`",{'legacy_N033'})
  self.assertEqual(removed,['legacy_N033'])
  self.assertIn("'legacy_N033' AS `label`",sql)
  self.assertIn('`legacy_N033_extra`',sql)
 def test_quoted_from_and_escaped_quotes(self):
  items,tail=split_select("SELECT 'it''s, from here' AS `message`,concat('a\\\'b',',') AS `title` FROM `t`")
  self.assertEqual(len(items),2)
  self.assertEqual(tail,'FROM `t`')
 def test_refuses_to_remove_every_column(self):
  with self.assertRaises(ValueError):remove_columns('SELECT 1 AS `legacy_N001` FROM `t`',{'legacy_N001'})
 def test_refuses_unrecognized_sql(self):
  with self.assertRaises(ValueError):split_select('DELETE FROM `t`')
  with self.assertRaises(ValueError):split_select('SELECT 1')
 def test_archived_registry_alias_does_not_count_one_view_twice(self):
  sql='select `r`.`key_text` AS `_legacy_key` from `legacy_records` `r` where (`r`.`source_id` = 407)'
  self.assertTrue(owns_projection({'source_id':407,'active':1},sql))
  self.assertFalse(owns_projection({'source_id':658,'active':0},sql))
 def test_explicit_view_source_takes_precedence_over_registry_flag(self):
  sql='select 1 AS `value` from `legacy_records` `r` where (`r`.`source_id` = 407)'
  self.assertFalse(owns_projection({'source_id':658,'active':1},sql))
  self.assertTrue(owns_projection({'source_id':407,'active':0},sql))

if __name__=='__main__':unittest.main()
