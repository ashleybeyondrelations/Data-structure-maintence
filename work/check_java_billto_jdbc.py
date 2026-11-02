"""Pass private credentials only over stdin; run generated Java SELECTs against native SQL."""
import sys,subprocess
sys.path.insert(0,'outputs/prototype')
from erp.db import config
c=config();classpath='outputs/java-feasibility/classes:work/java-feasibility-toolchain/mariadb-driver/usr/share/java/mariadb-java-client.jar'
r=subprocess.run(['/usr/lib/jvm/java-25-openjdk-amd64/bin/java','-cp',classpath,'probe.ReadOnlyJdbcValidation'],input='jdbc:mariadb://127.0.0.1:'+str(c['port'])+'/bdk?allowPublicKeyRetrieval=true\nerp\n'+c['password']+'\n',text=True,capture_output=True)
# Output from this class contains row/property counts, never actual values or credentials.
print(r.stdout,end='')
if r.returncode:print(r.stderr,file=sys.stderr)
raise SystemExit(r.returncode)
