import re,sys,collections
s=open(sys.argv[1],encoding='utf-8').read()
courses=re.findall(r'\bc\("([^"]+)",\s*(\d+),\s*"([^"]+)"',s)
cids=[c[0] for c in courses]
projects=re.findall(r'\bP\("([^"]+)",\s*(\d+),\s*"([^"]+)"',s)
pids=[p[0] for p in projects]
steps=re.findall(r'\bs\("([^"]+)",\s*(\d+),\s*(\d+),\s*(\w+),\s*"([^"]+)"(.*?)\),?\n',s,re.S)
sids=[x[0] for x in steps]
dup=lambda l:[k for k,v in collections.Counter(l).items() if v>1]
print("cursos",len(cids),"projetos",len(pids),"tarefas",len(sids))
print("ids repetidos:",dup(cids),dup(pids),dup(sids))
for st in steps:
    rest=st[5]
    for m in re.findall(r'course = "([^"]+)"',rest):
        if m not in cids: print("curso inexistente",st[0],m)
    for m in re.findall(r'project = "([^"]+)"',rest):
        if m not in pids: print("projeto inexistente",st[0],m)
stages={0:(1,1),1:(2,6),2:(7,8),3:(9,12),4:(13,16),5:(17,20),6:(21,23),7:(24,29),8:(30,37),9:(38,49)}
prev=0
for st in steps:
    stg,wk=int(st[1]),int(st[2])
    a,b=stages[stg]
    if not a<=wk<=b: print("semana fora da etapa",st[0],stg,wk)
    if wk<prev: print("semana volta atrás",st[0],wk,prev)
    prev=wk
