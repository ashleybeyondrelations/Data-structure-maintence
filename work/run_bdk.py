import os
from pathlib import Path
root=Path(__file__).resolve().parent/'bdk-runtime'
vendor=Path('/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/runtime-test/vendor/installFiles/pro5')
config=root/'config.bbx'
termcap=root/'termcap-original'
config.write_text(f'ALIAS T0 {os.ttyname(0)} linux-l\nFCBS=512\nCIBS=1024\nSTBLEN=32768\n')
os.chdir(root/'programs')
os.system('stty cols 100 rows 35')
env=os.environ.copy()
env.update(TERM='linux-l',TERMCAP=str(termcap),BDK_COMPANY='JDK',BDK_FILE_SYSTEM='CUBE',BDK_HOME=str(root),LOGNAME='devuser',BDK_HOSTNAME='brs-swordfish.workflo.local')
os.execve(str(vendor/'pro5s'),[str(vendor/'pro5s'),'-tT0','-c'+str(config),'-q','-m5000','AZBEGIN'],env)
