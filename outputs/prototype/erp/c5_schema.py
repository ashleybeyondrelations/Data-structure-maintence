"""Compatibility API for callers of the retired C5 projection generator.

Only the metadata-derived native SQL schema is returned; no staging store exists
in the application database and no view may be regenerated over archived data.
"""
def published(source_id):
 from .sql_storage import definition
 return definition(source_id)

def projection(source_id):
 from .sql_storage import schema_plan
 spec=published(source_id)
 return schema_plan(spec['table'],source_id) if spec else None
