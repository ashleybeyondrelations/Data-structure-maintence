import json,sys,urllib.request
result=urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:8789/eval',data=json.dumps({'code':sys.stdin.read()}).encode(),headers={'Content-Type':'application/json'}));print(result.read().decode())
