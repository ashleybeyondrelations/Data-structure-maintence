import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
rows=query('SELECT r.source_id,s.path,r.key_text,HEX(r.key_bytes) key_hex,OCTET_LENGTH(r.key_bytes) byte_length,CHAR_LENGTH(r.key_text) text_length,r.description FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash JOIN sources s ON s.id=r.source_id WHERE i.field_id=%s AND i.ignored_reason IS NULL',('AZ1005C001',))
print(json.dumps(rows,indent=2))
