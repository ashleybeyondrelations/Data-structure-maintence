from pathlib import Path
import subprocess,json,time
root=Path('work/bdk-runtime/programs');out=Path('work/na-all-program-listings');out.mkdir(exist_ok=True)
exe='/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/runtime-test/vendor/installFiles/pro5/pro5lst';report=[]
for folder in sorted(p for p in root.rglob('*') if p.is_dir() and not {'archive','trash'} & set(p.relative_to(root).parts)):
 target=out/folder.relative_to(root);target.mkdir(parents=True,exist_ok=True);files=sorted(p for p in folder.iterdir() if p.is_file())
 for start in range(0,len(files),200):
  batch=files[start:start+200];r=subprocess.run([exe,'-d'+str(target),*[str(p) for p in batch]],capture_output=True)
  report.append({'folder':folder.name,'requested':len(batch),'status':r.returncode,'stderr':r.stderr.decode(errors='replace')[:1500]})
 print(folder.name,len(files),len(list(target.iterdir())),flush=True)
Path('work/na-all-program-listing-manifest.json').write_text(json.dumps(report,indent=2))
