import re, sqlite3, sys

DAO = "/home/claude/brain-wars-ar/android-app/app/src/main/java/com/atheer/brainwars/data/local/BrainWarsDao.kt"
src = open(DAO, encoding="utf-8").read()

def query_for(fn):
    # Find the @Query("""...""") immediately preceding the given function name.
    idx = src.index("fun " + fn + "(")
    block = src[:idx]
    q = re.findall(r'@Query\("""(.*?)"""\)', block, re.S)[-1]
    return " ".join(q.split())

SCHEMA = """
CREATE TABLE beneficiaries (id TEXT PRIMARY KEY, displayName TEXT, ageBand TEXT,
  teacherUserId TEXT NOT NULL DEFAULT '', notes TEXT DEFAULT '', createdAt INTEGER,
  updatedAt INTEGER, archived INTEGER NOT NULL DEFAULT 0);
CREATE TABLE app_users (id TEXT PRIMARY KEY, displayName TEXT, role TEXT, createdAt INTEGER, active INTEGER NOT NULL DEFAULT 1);
CREATE TABLE sessions (id TEXT PRIMARY KEY, beneficiaryId TEXT, status TEXT, specialistNotes TEXT,
  startedAt INTEGER, endedAt INTEGER, createdAt INTEGER, updatedAt INTEGER);
CREATE TABLE session_activities (id TEXT PRIMARY KEY, sessionId TEXT, activityId TEXT, position INTEGER, status TEXT);
"""

db = sqlite3.connect(":memory:")
db.executescript(SCHEMA)
db.executescript("""
INSERT INTO app_users VALUES ('teacher-a','A','teacher',0,1);
INSERT INTO app_users VALUES ('teacher-b','B','teacher',0,1);
INSERT INTO app_users VALUES ('stu-1','S1','student',0,1);
INSERT INTO app_users VALUES ('stu-off','S2','student',0,0);
INSERT INTO app_users VALUES ('stu-arch','S3','student',0,1);
INSERT INTO beneficiaries (id,displayName,ageBand,teacherUserId,notes,createdAt,updatedAt,archived)
  VALUES ('stu-1','Student One','6-8','teacher-a','PRIVATE TEACHER NOTE',0,0,0);
INSERT INTO beneficiaries (id,displayName,ageBand,teacherUserId,notes,createdAt,updatedAt,archived)
  VALUES ('stu-off','Off','6-8','teacher-a','',0,0,0);
INSERT INTO beneficiaries (id,displayName,ageBand,teacherUserId,notes,createdAt,updatedAt,archived)
  VALUES ('stu-arch','Arch','6-8','teacher-a','',0,0,1);
INSERT INTO sessions VALUES ('sess-1','stu-1','planned','',NULL,NULL,0,0);
INSERT INTO session_activities VALUES ('sa-1','sess-1','act-1',0,'pending');
""")

fails = 0
def check(name, cond):
    global fails
    print(("PASS " if cond else "FAIL ") + name)
    if not cond: fails += 1

# 1. getActiveStudentProfile
q = query_for("getActiveStudentProfile")
def profile(sid):
    return db.execute(re.sub(r':\w+', '?', q), [sid]).fetchall()
rows = profile("stu-1")
check("active student returns own profile", len(rows) == 1 and rows[0][1] == "Student One")
check("inactive student user is denied", profile("stu-off") == [])
check("archived student is denied", profile("stu-arch") == [])
check("teacher id is not a student profile", profile("teacher-a") == [])
check("unknown id returns nothing", profile("nobody") == [])

# 2. observeTeacherSessionActivities (named params: sessionId, teacherId)
q2 = query_for("observeTeacherSessionActivities")
# Room names are :sessionId then :teacherId in signature order; bind positionally by appearance.
def sa(session, teacher):
    params = []
    for m in re.finditer(r':(\w+)', q2):
        params.append({"sessionId": session, "teacherId": teacher}[m.group(1)])
    return db.execute(re.sub(r':\w+', '?', q2), params).fetchall()
check("owning teacher sees attached activity", len(sa("sess-1", "teacher-a")) == 1)
check("other teacher sees nothing", sa("sess-1", "teacher-b") == [])

print("\nFAILURES:", fails)
sys.exit(1 if fails else 0)
