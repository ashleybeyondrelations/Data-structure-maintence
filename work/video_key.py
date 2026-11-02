import json,sys,time,urllib.request
keys=sys.argv[1].encode().decode('unicode_escape') if len(sys.argv)>1 else ''
if keys:
 urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:8788/key',data=json.dumps({'keys':keys}).encode(),headers={'Content-Type':'application/json'})).read();time.sleep(.35)
print(json.load(urllib.request.urlopen('http://127.0.0.1:8788/state'))['text'])
