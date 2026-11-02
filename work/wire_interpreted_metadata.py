from pathlib import Path
p=Path('outputs/prototype/erp/metadata.py');s=p.read_text().replace('from .keys import policy as key_policy','from .keys import policy as key_policy\nfrom .interpretation import interpreted')
s=s.replace('def unpack(r):','def unpack(r,source_id=None):');needle=' return r\n\ndef records';s=s.replace(needle," if r.get('strings') is None and source_id is not None and r.get('key_hash') is not None:\n  overlay=query('SELECT strings,numbers FROM interpreted_record_arrays WHERE source_id=%s AND key_hash=%s',(source_id,r['key_hash']))\n  if overlay:\n   for k in ['strings','numbers']:r[k]=json.loads(overlay[0][k]) if isinstance(overlay[0][k],str) else overlay[0][k]\n   r['interpretedRecordLayout']=True\n return r\n\ndef records")
s=s.replace("SELECT key_text,strings,numbers FROM legacy_records", "SELECT key_hash,key_text,strings,numbers FROM legacy_records")
s=s.replace("return [unpack(r) for r in query(sql+' ORDER BY key_text',args)]", "return [unpack(r,source_id=s['id']) for r in query(sql+' ORDER BY key_text',args)]")
s=s.replace("SELECT key_text AS `key`,description,strings,numbers", "SELECT key_hash,key_text AS `key`,description,strings,numbers")
s=s.replace('r=unpack(r);cells=[]',"r=unpack(r,source_id=s['id']);cells=[]").replace('r=unpack(rs[0]);result={}',"r=unpack(rs[0],source_id=s['id']);result={}")
s=s.replace("'resolved':bool(d),'lookup'", "'resolved':bool(d),'interpretedFromData':interpreted(d) if d else False,'definitionOrigin':'interpreted_from_table_data' if d and interpreted(d) else 'explicit','lookup'")
s=s.replace("fields.append({'name':name,'legacyField':key,'storage':b,'type':d['strings'][16].strip(),", "fields.append({'name':name,'legacyField':key,'storage':b,'type':d['strings'][16].strip(),'interpretedFromData':interpreted(d),")
needle=" plan={'table':table,";i=s.index(needle);s=s[:i]+''' if any(f.get('interpretedFromData') for f in fields):
  resolved="(SELECT r.source_id,r.key_text,r.key_bytes,IF(JSON_TYPE(r.strings)='ARRAY',r.strings,i.strings) strings,IF(JSON_TYPE(r.numbers)='ARRAY',r.numbers,i.numbers) numbers FROM legacy_records r LEFT JOIN interpreted_record_arrays i ON i.source_id=r.source_id AND i.key_hash=r.key_hash) interpreted_records"
  sql=f'CREATE OR REPLACE VIEW `{view}` AS SELECT '+', '.join(selects)+f' FROM {resolved} WHERE source_id={s["id"]}'
'''+s[i:]
s=s.replace("'sqlNameSource':'AZ1001 string[3] (SQL Name)'", "'interpretedFromData':any(f.get('interpretedFromData') for f in fields),'sqlNameSource':'AZ1001 string[3] (SQL Name)'")
s=s.replace("reserved={'retired_toolbar_frame_targets'","reserved={'metadata_interpretations','interpreted_record_arrays','c5_inferred_view_backups','retired_toolbar_frame_targets'")
p.write_text(s)
p=Path('outputs/prototype/erp/frames.py');s=p.read_text().replace('SELECT key_text,strings,numbers FROM legacy_records','SELECT key_hash,key_text,strings,numbers FROM legacy_records').replace('record=m.unpack(rows[0]) if rows else None',"record=m.unpack(rows[0],source_id=src['id']) if rows else None");p.write_text(s)
p=Path('outputs/prototype/server.py');s=p.read_text().replace('auth,navigation as nav,frames','auth,navigation as nav,frames,interpretation');needle="   if path.path=='/api/status':";i=s.index(needle);s=s[:i]+'''   if path.path=='/api/metadata/interpretations':
    nav.require_studio(user);table=arg('table') or None;rows=interpretation.review(table)
    if table:
     definitions={r['key_text']:r for r in m.records('AZ1002',prefix=table)}
     for row in rows:
      d=definitions.get(row['record_id'])
      if d:row.update(label=d['strings'][1].strip(),sqlName=d['strings'][3].strip(),dataType=d['strings'][16].strip(),dictionaryFlag=interpretation.interpreted(d))
    else:
     headers={r['key_text']:r for r in m.records('AZ1001')}
     for row in rows:
      d=headers.get(row['record_id']);row['label']=d['strings'][1].strip() if d else row['record_id']
    return self.reply({'records':rows,'interpretedFromData':True,'explicitlyDefined':False})
'''+s[i:];p.write_text(s)
p=Path('outputs/prototype/web/index.html');s=p.read_text().replace('<label class="search-label studio-only"','<button class="nav studio-only" id="interpretedNav">Interpreted metadata</button><label class="search-label studio-only"',1);s=s.replace('<script src="frames.js">','''<dialog id="interpretedReview" class="wide-dialog" aria-labelledby="interpretedReviewTitle"><div class="dialog-head"><h2 id="interpretedReviewTitle">Interpreted metadata</h2><button id="closeInterpretedReview" aria-label="Close interpreted metadata">×</button></div><p class="notice">Generated from observed table data. These definitions need review and are not explicitly defined. The flag is stored in AZ1002.</p><label>Table <select id="interpretedTable"></select></label><p id="interpretedEvidence" role="status"></p><div class="table-scroll"><table><thead><tr><th>AZ1002 record</th><th>Proposed field</th><th>Type</th><th>Confidence</th><th>Interpreted</th></tr></thead><tbody id="interpretedFields"></tbody></table></div></dialog>
<script src="frames.js">''');p.write_text(s)
p=Path('outputs/prototype/web/app.js');s=p.read_text().replace("label.htmlFor=f.id;box.append(label);let input;", "label.htmlFor=f.id;if(f.interpretedFromData){label.append(el('small','interpreted-badge',' · Interpreted'));label.title='Interpreted from table data; not explicitly defined.';}box.append(label);let input;")
s+='''
let interpretationRequest=0;
async function loadInterpretedTable(){const request=++interpretationRequest;const data=await api('/api/metadata/interpretations?table='+encodeURIComponent($('interpretedTable').value));if(request!==interpretationRequest)return;const table=data.records.find(r=>r.record_kind==='table');$('interpretedEvidence').textContent=table?table.evidence.layoutMode+' · '+table.evidence.source.path+' · '+table.evidence.source.rowCount.toLocaleString()+' records. '+table.evidence.warnings.join(' '):'';$('interpretedFields').replaceChildren();for(const record of data.records.filter(r=>r.record_kind==='field')){const row=el('tr');for(const value of [record.record_id,record.label,record.dataType,record.confidence,record.dictionaryFlag?'Yes · needs review':'No'])row.append(el('td','',value));$('interpretedFields').append(row);}}
$('interpretedNav').onclick=async()=>{try{const data=await api('/api/metadata/interpretations');$('interpretedTable').replaceChildren();for(const record of data.records){const option=el('option','',record.table_id+' · '+record.label);option.value=record.table_id;$('interpretedTable').append(option);}await loadInterpretedTable();$('interpretedReview').showModal();}catch(e){status(e.message);}};
$('interpretedTable').onchange=()=>loadInterpretedTable().catch(e=>$('interpretedEvidence').textContent=e.message);
$('closeInterpretedReview').onclick=()=>$('interpretedReview').close();
''';p.write_text(s)
p=Path('outputs/prototype/web/style.css');s=p.read_text()+'\n.interpreted-badge{color:#90620e;font-size:.72rem;font-weight:600} #interpretedTable{max-width:100%;margin:8px 0 12px} #interpretedFields td{vertical-align:top}\n';p.write_text(s)
