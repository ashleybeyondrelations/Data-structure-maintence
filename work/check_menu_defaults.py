exec(open('work/audit_menu_launches.py').read().split("d={'programs'")[0])
items=[]
for r in rows:
 if not r['program'] or not r['title']:continue
 target=r['table']+(r['screen'] or 'MASTER');items.append({**r,'effectiveTarget':target,'hasContainer':target in frames,'hasContent':target in content})
report={'menuRecords':len(rows),'programEntries':len(items),'explicitContentWithoutContainer':[r for r in items if r['screen'] and r['hasContent'] and not r['hasContainer']],'defaultContentWithoutContainer':[r for r in items if not r['screen'] and r['hasContent'] and not r['hasContainer']],'browserEntriesMissingDefault':[r for r in items if r['program']=='AZIN0000' and not r['hasContainer']],'programs':dict(collections.Counter(r['program'] for r in rows))}
Path('outputs/menu-container-audit.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
