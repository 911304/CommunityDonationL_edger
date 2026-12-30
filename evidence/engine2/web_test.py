import json,urllib.request as U,http.cookiejar as C
B='http://localhost:8081/GiveTrack/'
def client():
    o=U.build_opener(U.HTTPCookieProcessor(C.CookieJar()))
    def call(m,p,body=None):
        rq=U.Request(B+p,data=None if body is None else json.dumps(body).encode(),method=m,headers={'Content-Type':'application/json'})
        try: r=o.open(rq); code=r.status; t=r.read().decode()
        except U.HTTPError as e: code=e.code; t=e.read().decode()
        try: return code,json.loads(t)
        except Exception: return code,t[:200]
    return call
def res(i,name,exp,got,ok): print(f"{i} | {name} | {exp} | {got} | {'PASS' if ok else 'FAIL'}",flush=True)
def login(e,p):
    c=client(); code,_=c('POST','api/auth/login',{'email':e,'password':p}); return c,code
def chk(i,name,exp,r): res(i,name,exp,r[0],r[0]==exp); return r
users={'ADMIN':('appadmin@givetrack.com','admin123'),'DM':('donation@givetrack.com','donation123'),'AM':('allocation@givetrack.com','allocation123'),'V':('viewer@givetrack.com','viewer123')}
S={}
for n,(k,(e,p)) in enumerate(users.items(),1):
    S[k],code=login(e,p); res(f'E3-{n}',f'Login as {k}',200,code,code==200)
chk('E3-5','Wrong password',401,(login('appadmin@givetrack.com','nope')[1],0))
chk('E3-6','Empty fields',400,(login('','')[1],0))
chk('E3-7','API without session',401,client()('GET','api/donations'))
donor={'donorName':'Test','phone':'9000000000','email':'t@x.com','address':'Hubli'}
ben={'beneficiaryName':'Ben','phone':'9000000001','address':'Hubli','requirementDetails':'books'}
chk('E3-8','Viewer adds donor',403,S['V']('POST','api/donors',donor))
chk('E3-9','Viewer creates allocation',403,S['V']('POST','api/allocations',{}))
chk('E3-10','Donation manager creates allocation',403,S['DM']('POST','api/allocations',{}))
chk('E3-11','Allocation manager records donation',403,S['AM']('POST','api/donations',{}))
chk('E3-12','Non-admin reads audit log',403,S['V']('GET','api/audit-logs'))
x=client(); x('POST','api/auth/login',{'email':users['V'][0],'password':users['V'][1]}); x('POST','api/auth/logout'); chk('E3-13','Access after logout',401,x('GET','api/donations'))
code=login('appadmin@givetrack.com','sample_hash_1')[1]; res('E3-14','Stored hash value used as password',401,code,code==401)
r=chk('CT-1','Add donor',201,S['DM']('POST','api/donors',donor))
def gid(r,k):
    d=r[1].get('data') if isinstance(r[1],dict) else None
    if isinstance(d,dict): return d.get(k)
    return d
did=gid(r,'donorId')
r=chk('CT-2','Record donation for that donor',201,S['DM']('POST','api/donations',{'donorId':did,'adminId':1,'amount':1000,'paymentMode':'UPI','purpose':'test'})); dn=gid(r,'donationId')
r=chk('CT-3','Add beneficiary',201,S['AM']('POST','api/beneficiaries',ben)); bid=gid(r,'beneficiaryId')
al={'donationId':dn,'beneficiaryId':bid,'amount':400,'purpose':'books'}
r=chk('CT-4','Allocate 400 of 1000',201,S['AM']('POST','api/allocations',al)); aid=gid(r,'allocationId')
chk('CT-5','Allocate 601 when 600 remains',400,S['AM']('POST','api/allocations',dict(al,amount=601)))
chk('CT-6','Cancel allocation',200,S['AM']('PUT','api/allocations',{'allocationId':aid,'status':'CANCELLED'}))
chk('CT-7','Reactivate cancelled allocation',400,S['AM']('PUT','api/allocations',{'allocationId':aid,'status':'ALLOCATED'}))
r=chk('CT-8','Admin reads audit log',200,S['ADMIN']('GET','api/audit-logs'))
