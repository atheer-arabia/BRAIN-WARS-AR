package com.atheer.brainwars

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atheer.brainwars.data.local.AppUserEntity
import com.atheer.brainwars.data.local.BeneficiaryEntity
import com.atheer.brainwars.data.local.GoalEntity
import com.atheer.brainwars.data.local.UserRoles
import kotlinx.coroutines.launch
import java.util.UUID

private enum class AppSpace(val title: String) {
    TEACHER("مساحة المعلم"),
    GUARDIAN("مساحة ولي الأمر"),
    STUDENT("مساحة الطالب")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BrainWarsApp() }
    }
}

@Composable
private fun BrainWarsApp() {
    var selectedSpace by remember { mutableStateOf<AppSpace?>(null) }
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("BRAIN WARS AR", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Text("التعلّم ينمو خطوة بخطوة", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (selectedSpace == null) {
                    SectionTitle("اختر مساحة الاستخدام", "ثلاث تجارب مستقلة ضمن منظومة تعليمية واحدة.")
                    RoleCard(AppSpace.TEACHER.title, "إدارة الطلاب والأهداف التعليمية وبناء الأنشطة ومتابعة النتائج.") { selectedSpace = AppSpace.TEACHER }
                    RoleCard(AppSpace.GUARDIAN.title, "متابعة الملخصات والأنشطة المنزلية التي يشاركها المعلم.") { selectedSpace = AppSpace.GUARDIAN }
                    RoleCard(AppSpace.STUDENT.title, "الوصول إلى الأنشطة المخصصة وتجربة التعلم التفاعلي.") { selectedSpace = AppSpace.STUDENT }
                } else {
                    OutlinedButton(onClick = { selectedSpace = null }) { Text("العودة إلى المساحات") }
                    when (selectedSpace) {
                        AppSpace.TEACHER -> TeacherSpace()
                        AppSpace.GUARDIAN -> GuardianSpace()
                        AppSpace.STUDENT -> StudentSpace()
                        null -> Unit
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("ATHEER  •  BRAIN WARS AR  •  نموذج تطوير محلي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RoleCard(title: String, description: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text("فتح $title") }
        }
    }
}

@Composable
private fun TeacherSpace() {
    val app = LocalContext.current.applicationContext as BrainWarsApplication
    val dao = app.database.brainWarsDao()
    val scope = rememberCoroutineScope()
    var teacherId by remember { mutableStateOf(app.localSessionStore.teacherId()) }
    var teacherName by remember { mutableStateOf(app.localSessionStore.teacherName().orEmpty()) }
    var inputName by remember { mutableStateOf("") }

    if (teacherId == null) {
        SectionTitle("إعداد مساحة المعلم", "أنشئ ملفاً محلياً على هذا الجهاز لبدء النموذج الأولي.")
        OutlinedTextField(inputName, { inputName = it }, label = { Text("اسم المعلم") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(
            onClick = {
                val name = inputName.trim()
                if (name.isNotEmpty()) {
                    val id = UUID.randomUUID().toString()
                    scope.launch {
                        app.accessDao.insertUser(AppUserEntity(id, name, UserRoles.TEACHER, System.currentTimeMillis()))
                        app.localSessionStore.saveTeacher(id, name)
                        teacherName = name
                        teacherId = id
                    }
                }
            },
            enabled = inputName.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("إنشاء مساحة المعلم") }
        InfoNote("هذا ملف محلي تجريبي وليس حساباً محمياً بكلمة مرور أو وسيلة تحقق.")
    } else {
        val students by dao.observeTeacherBeneficiaries(teacherId!!).collectAsState(initial = emptyList())
        TeacherDashboard(
            teacherId = teacherId!!,
            teacherName = teacherName,
            students = students,
            onAddStudent = { name, ageBand ->
                scope.launch {
                    val now = System.currentTimeMillis()
                    app.database.studentEnrollmentDao().enrollStudent(
                        BeneficiaryEntity(
                            id = UUID.randomUUID().toString(),
                            displayName = name,
                            ageBand = ageBand,
                            teacherUserId = teacherId!!,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                }
            },
            onReset = {
                app.localSessionStore.clearTeacher()
                teacherId = null
                teacherName = ""
            }
        )
    }
}

@Composable
private fun TeacherDashboard(
    teacherId: String,
    teacherName: String,
    students: List<BeneficiaryEntity>,
    onAddStudent: (String, String) -> Unit,
    onReset: () -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var ageBand by remember { mutableStateOf("6–8") }
    var selectedStudent by remember { mutableStateOf<BeneficiaryEntity?>(null) }
    SectionTitle("مساحة المعلم", "مرحباً، $teacherName")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("ملفات الطلاب", students.size.toString(), Modifier.weight(1f))
        MetricCard("نمط العمل", "دون إنترنت", Modifier.weight(1f))
    }
    SectionTitle("إضافة طالب", "أنشئ ملفاً تعليمياً مختصراً. تجنب إدخال معلومات حساسة.")
    OutlinedTextField(studentName, { studentName = it }, label = { Text("اسم الطالب أو الاسم المختصر") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(ageBand, { ageBand = it }, label = { Text("الفئة العمرية") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    Button(
        onClick = {
            val clean = studentName.trim()
            if (clean.isNotEmpty() && ageBand.isNotBlank()) {
                onAddStudent(clean, ageBand.trim())
                studentName = ""
            }
        },
        enabled = studentName.isNotBlank() && ageBand.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("حفظ ملف الطالب") }

    SectionTitle("ملفات الطلاب", "الملفات المنشأة ضمن مساحة المعلم الحالية.")
    if (students.isEmpty()) {
        InfoNote("لا توجد ملفات بعد. أضف أول طالب لبدء إعداد الأهداف.")
    } else {
        students.forEach { student ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(student.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("الفئة العمرية: ${student.ageBand}", style = MaterialTheme.typography.bodySmall)
                    Text("معرّف ملف الطالب: ${student.id}", style = MaterialTheme.typography.labelSmall)
                    OutlinedButton(onClick = { selectedStudent = student }) { Text("فتح الأهداف التعليمية") }
                }
            }
        }
    }
    selectedStudent?.let { GoalEditor(it) }
    ActivityDraftEditor(teacherId)
    ActivityLibraryPanel()
    TeacherAssistantPanel()
    OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("إنهاء مساحة المعلم على هذا الجهاز") }
    InfoNote("هذه نسخة محلية أولية: لا يوجد تسجيل دخول أو ربط فعلي بولي الأمر أو الطالب حتى الآن.")
}

@Composable
private fun GoalEditor(student: BeneficiaryEntity) {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val scope = rememberCoroutineScope()
    val goals by dao.observeTeacherGoals(student.id, student.teacherUserId).collectAsState(initial = emptyList())
    var title by remember(student.id) { mutableStateOf("") }
    var description by remember(student.id) { mutableStateOf("") }
    SectionTitle("أهداف ${student.displayName}", "أهداف تعليمية قابلة للمتابعة وليست تشخيصاً.")
    OutlinedTextField(title, { title = it }, label = { Text("عنوان الهدف") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(description, { description = it }, label = { Text("وصف مختصر (اختياري)") }, modifier = Modifier.fillMaxWidth())
    Button(
        onClick = {
            val clean = title.trim()
            if (clean.isNotEmpty()) {
                val now = System.currentTimeMillis()
                scope.launch {
                    dao.addGoalForTeacher(
                        GoalEntity(UUID.randomUUID().toString(), student.id, clean, description.trim(), createdAt = now, updatedAt = now),
                        student.teacherUserId
                    )
                    title = ""
                    description = ""
                }
            }
        },
        enabled = title.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("إضافة هدف") }
    if (goals.isEmpty()) InfoNote("لم تتم إضافة أهداف لهذا الطالب بعد.")
    else goals.forEach { DashboardItem(it.title, it.description.ifBlank { "لا يوجد وصف إضافي." }) }
    SessionPlanner(student)
    ProgressPanel(student)
}

@Composable
private fun SessionPlanner(student: BeneficiaryEntity) {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val scope = rememberCoroutineScope()
    val sessions by dao.observeTeacherSessions(student.id, student.teacherUserId).collectAsState(initial = emptyList())
    var privateNotes by remember(student.id) { mutableStateOf("") }

    SectionTitle("مخطط الجلسات", "تنظيم جلسات التعلم مع إبقاء ملاحظات المعلم خاصة.")
    OutlinedTextField(
        privateNotes,
        { privateNotes = it },
        label = { Text("ملاحظات خاصة بالمعلم (اختياري)") },
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = {
            val now = System.currentTimeMillis()
            scope.launch {
                dao.createSessionForTeacher(
                    com.atheer.brainwars.data.local.SessionEntity(
                        id = UUID.randomUUID().toString(),
                        beneficiaryId = student.id,
                        status = "planned",
                        teacherPrivateNotes = privateNotes.trim(),
                        createdAt = now,
                        updatedAt = now
                    ),
                    student.teacherUserId
                )
                privateNotes = ""
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text("إنشاء جلسة") }

    Text("سجل الجلسات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    if (sessions.isEmpty()) {
        InfoNote("لا توجد جلسات مسجلة لهذا الطالب.")
    } else {
        sessions.forEach { session ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        when (session.status) {
                            "planned" -> "جلسة مخططة"
                            "in_progress" -> "جلسة جارية"
                            "completed" -> "جلسة مكتملة"
                            else -> "جلسة • ${session.status}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (session.teacherPrivateNotes.isNotBlank()) {
                        Text("ملاحظة خاصة: ${session.teacherPrivateNotes}", style = MaterialTheme.typography.bodySmall)
                    }
                    SessionActivityEditor(student, session.id)
                    when (session.status) {
                        "planned" -> Button(onClick = {
                            val now = System.currentTimeMillis()
                            scope.launch {
                                dao.updateSessionForTeacher(session.id, student.id, student.teacherUserId, "in_progress", now, null, now)
                            }
                        }) { Text("بدء الجلسة") }
                        "in_progress" -> Button(onClick = {
                            val now = System.currentTimeMillis()
                            scope.launch {
                                dao.updateSessionForTeacher(session.id, student.id, student.teacherUserId, "completed", session.startedAt, now, now)
                            }
                        }) { Text("إنهاء الجلسة") }
                        else -> Text("اكتملت هذه الجلسة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityDraftEditor(teacherId: String) {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val scope = rememberCoroutineScope()
    val drafts by dao.observeTeacherActivityDrafts(teacherId).collectAsState(initial = emptyList())
    var title by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("الإدراك البصري") }
    var objective by remember { mutableStateOf("") }

    SectionTitle("استوديو الأنشطة", "أنشئ مسودة من قالب محدود؛ لا تُتاح للطلاب قبل مراجعتها واعتمادها.")
    OutlinedTextField(title, { title = it }, label = { Text("اسم النشاط") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(domain, { domain = it }, label = { Text("المجال التعليمي") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(objective, { objective = it }, label = { Text("الهدف التعليمي") }, modifier = Modifier.fillMaxWidth())
    Button(
        onClick = {
            val cleanTitle = title.trim()
            val cleanObjective = objective.trim()
            if (cleanTitle.isNotEmpty() && cleanObjective.isNotEmpty()) {
                val now = System.currentTimeMillis()
                scope.launch {
                    dao.saveActivityDraftForTeacher(
                        com.atheer.brainwars.data.local.ActivityDefinitionEntity(
                            id = UUID.randomUUID().toString(),
                            title = cleanTitle,
                            skillDomain = domain.trim().ifBlank { "عام" },
                            objective = cleanObjective,
                            authorTeacherId = teacherId,
                            definitionJson = """{"template":"matching","input":"tap","feedback":"visual","schemaVersion":1}""",
                            reviewStatus = "draft",
                            supports2d = true,
                            supportsAr = false,
                            updatedAt = now
                        )
                    )
                    title = ""
                    objective = ""
                }
            }
        },
        enabled = title.isNotBlank() && objective.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("حفظ كمسودة للمراجعة") }

    if (drafts.isNotEmpty()) {
        Text("مسوداتك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        drafts.forEach { draft ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(draft.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${draft.skillDomain} • مسودة", style = MaterialTheme.typography.bodySmall)
                    Text(draft.objective, style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = {
                        scope.launch {
                            dao.approveActivityDraftForTeacher(draft.id, teacherId, System.currentTimeMillis())
                        }
                    }) { Text("مراجعة واعتماد للطلاب") }
                }
            }
        }
    } else {
        InfoNote("لا توجد مسودات أنشطة حتى الآن.")
    }
}

@Composable
private fun SessionActivityEditor(student: BeneficiaryEntity, sessionId: String) {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val scope = rememberCoroutineScope()
    val activities by dao.observeApprovedActivities().collectAsState(initial = emptyList())
    val attached by dao.observeTeacherSessionActivities(sessionId, student.teacherUserId).collectAsState(initial = emptyList())
    val attachedIds = attached.map { it.activityId }.toSet()

    Text("أنشطة الجلسة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    if (attached.isNotEmpty()) {
        attached.forEach { item ->
            val title = activities.firstOrNull { it.id == item.activityId }?.title ?: item.activityId
            Text("• $title", style = MaterialTheme.typography.bodySmall)
        }
    } else {
        Text("لم تتم إضافة نشاط لهذه الجلسة بعد.", style = MaterialTheme.typography.bodySmall)
    }
    activities.filterNot { it.id in attachedIds }.forEach { activity ->
        OutlinedButton(
            onClick = {
                scope.launch {
                    dao.addActivityToSessionForTeacher(
                        sessionId = sessionId,
                        studentId = student.id,
                        teacherId = student.teacherUserId,
                        sessionActivity = com.atheer.brainwars.data.local.SessionActivityEntity(
                            id = UUID.randomUUID().toString(),
                            sessionId = sessionId,
                            activityId = activity.id,
                            position = attached.size,
                            status = "pending"
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("إضافة: ${activity.title}") }
    }
    if (attached.isNotEmpty()) {
        Text(
            "ربط مشغل Unity بهذه الجلسة ما زال قيد التنفيذ؛ لم يتم تفعيل التشغيل أو تسجيل المحاولات من الواجهة بعد.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProgressPanel(student: BeneficiaryEntity) {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val sessions by dao.observeTeacherSessions(student.id, student.teacherUserId).collectAsState(initial = emptyList())
    val attempts by dao.observeTeacherAttemptEvents(student.id, student.teacherUserId).collectAsState(initial = emptyList())
    val completed = sessions.count { it.status == "completed" }

    SectionTitle("محلل تطور الأداء", "مؤشرات وصفية من الجلسات والمحاولات المسجلة.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("الجلسات المكتملة", completed.toString(), Modifier.weight(1f))
        MetricCard("المحاولات المسجلة", attempts.size.toString(), Modifier.weight(1f))
    }
    InfoNote(
        if (attempts.isEmpty()) {
            "لا توجد محاولات مسجلة بعد. لا يمكن استنتاج اتجاه أداء قبل توفر بيانات كافية."
        } else {
            "هذه أعداد تشغيلية للمهام المسجلة فقط. لا تمثل تشخيصاً أو حكماً عاماً على قدرات الطالب."
        }
    )
}

@Composable
private fun ActivityLibraryPanel() {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val activities by dao.observeApprovedActivities().collectAsState(initial = emptyList())
    SectionTitle("مكتبة الأنشطة", "لا تظهر هنا إلا الأنشطة التي تحمل حالة اعتماد.")
    if (activities.isEmpty()) {
        InfoNote("المكتبة المعتمدة فارغة حالياً. مسودات المعلمين لا تُعرض للطلاب قبل مراجعتها واعتمادها.")
    } else {
        activities.forEach { activity ->
            DashboardItem(activity.title, "${activity.skillDomain} • ${activity.objective}")
        }
    }
}

@Composable
private fun TeacherAssistantPanel() {
    var goal by remember { mutableStateOf("") }
    var suggestion by remember { mutableStateOf("") }
    SectionTitle("مساعد المعلم", "قوالب تخطيط محلية تساعد على تنظيم النشاط دون تشخيص أو وصف علاجي.")
    OutlinedTextField(goal, { goal = it }, label = { Text("اكتب هدفاً تعليمياً") }, modifier = Modifier.fillMaxWidth())
    Button(
        onClick = {
            val normalized = goal.trim()
            suggestion = when {
                normalized.contains("مطابقة") || normalized.contains("تمييز") ->
                    "اقتراح تنظيم: 1) اعرض نموذجاً واحداً بوضوح. 2) ابدأ بخيارين ثم زد الخيارات تدريجياً. 3) سجّل الاستجابة ومستوى المساعدة."
                normalized.contains("لغة") || normalized.contains("مفرد") || normalized.contains("تسمية") ->
                    "اقتراح تنظيم: 1) استخدم صوراً مألوفة. 2) قدّم نموذجاً لفظياً قصيراً. 3) امنح وقت استجابة وسجّل نوع التلميح المستخدم."
                normalized.contains("انتباه") || normalized.contains("تركيز") ->
                    "اقتراح تنظيم: 1) قسّم المهمة إلى خطوات قصيرة. 2) قلّل المشتتات في النشاط. 3) سجّل مدة المهمة وعدد مرات إعادة التوجيه."
                normalized.isNotEmpty() ->
                    "اقتراح عام: حدّد سلوكاً تعليمياً قابلاً للملاحظة، وقدّم نموذجاً واحداً، ثم نفّذ محاولات قصيرة وسجّل النتيجة ومستوى المساعدة."
                else -> ""
            }
        },
        enabled = goal.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("إنشاء مسودة تنظيم") }
    if (suggestion.isNotBlank()) {
        InfoNote(suggestion)
        Text("هذه أفكار تنظيمية عامة تحتاج إلى تقدير المعلم ومراجعة ملاءمتها للطالب.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ActivityAssignmentPanel(student: BeneficiaryEntity) {
    val app = LocalContext.current.applicationContext as BrainWarsApplication
    val dao = app.database.brainWarsDao()
    val access = app.accessDao
    val scope = rememberCoroutineScope()
    val activities by dao.observeApprovedActivities().collectAsState(initial = emptyList())
    val assignments by access.observeTeacherAssignments(student.teacherUserId, student.id).collectAsState(initial = emptyList())
    var message by remember(student.id) { mutableStateOf("") }

    SectionTitle("تخصيص الأنشطة", "اختر نشاطاً معتمداً لإضافته إلى قائمة الطالب.")
    if (activities.isEmpty()) {
        InfoNote("لا توجد أنشطة معتمدة. أنشئ مسودة في استوديو الأنشطة ثم راجعها واعتمدها أولاً.")
    } else {
        activities.forEach { activity ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(activity.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(activity.objective, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = {
                            scope.launch {
                                val now = System.currentTimeMillis()
                                val ok = access.createStudentAssignmentIfAuthorized(
                                    com.atheer.brainwars.data.local.ActivityAssignmentEntity(
                                        id = UUID.randomUUID().toString(),
                                        studentId = student.id,
                                        activityId = activity.id,
                                        assignedByTeacherId = student.teacherUserId,
                                        createdAt = now
                                    )
                                )
                                message = if (ok) "تم تخصيص النشاط للطالب." else "تعذر تخصيص النشاط؛ تحقق من صلاحية المعلم."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("تخصيص للطالب") }
                }
            }
        }
    }
    if (assignments.isNotEmpty()) {
        Text("الأنشطة المخصصة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        assignments.forEach { assignment ->
            val activity = activities.firstOrNull { it.id == assignment.activityId }
            DashboardItem(activity?.title ?: "نشاط مخصص", "الحالة: ${assignment.status}")
        }
    }
    if (message.isNotBlank()) InfoNote(message)
}

@Composable
private fun GuardianLinkPanel(student: BeneficiaryEntity) {
    val app = LocalContext.current.applicationContext as BrainWarsApplication
    val access = app.accessDao
    val scope = rememberCoroutineScope()
    var guardianId by remember(student.id) { mutableStateOf("") }
    var status by remember(student.id) { mutableStateOf("") }
    var homeInstructions by remember(student.id) { mutableStateOf("نفّذ النشاط بهدوء وسجّل ملاحظتك.") }
    var selectedActivityId by remember(student.id) { mutableStateOf<String?>(null) }
    val approvedActivities by app.database.brainWarsDao().observeApprovedActivities().collectAsState(initial = emptyList())
    val selectedActivity = approvedActivities.firstOrNull { it.id == selectedActivityId } ?: approvedActivities.firstOrNull()

    SectionTitle("الشراكة بين المنزل والمدرسة", "ربط ولي الأمر بعد التحقق، ثم انتظار موافقته قبل مشاركة البيانات.")
    InfoNote("ربط تجريبي على الجهاز الواحد فقط. المعرّف المحلي لا يثبت هوية ولي الأمر، ولا تستخدم هذه الشاشة مع بيانات حقيقية.")
    OutlinedTextField(
        guardianId,
        { guardianId = it },
        label = { Text("معرّف ولي الأمر المحلي") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Button(
        onClick = {
            val id = guardianId.trim()
            if (id.isNotEmpty()) {
                scope.launch {
                    val ok = access.verifyGuardianLinkIfAuthorized(
                        teacherId = student.teacherUserId,
                        guardianId = id,
                        studentId = student.id,
                        linkId = UUID.randomUUID().toString(),
                        now = System.currentTimeMillis()
                    )
                    status = if (ok) "تم إنشاء الربط. يجب على ولي الأمر تسجيل الموافقة." else "تعذر الربط: تحقق من معرّف ولي الأمر وملكية ملف الطالب."
                }
            }
        },
        enabled = guardianId.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("التحقق وربط ولي الأمر") }
    Button(
        onClick = {
            val id = guardianId.trim()
            if (id.isNotEmpty()) scope.launch {
                val ok = access.grantFieldToGuardianIfAuthorized(
                    student.teacherUserId, id, student.id, "student_name",
                    UUID.randomUUID().toString(), System.currentTimeMillis()
                )
                status = if (ok) "تم السماح بمشاركة اسم الطالب." else "لم تُمنح الصلاحية. تحقق من الربط وموافقة ولي الأمر."
            }
        },
        enabled = guardianId.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("السماح بمشاركة اسم الطالب") }
    Button(
        onClick = {
            val id = guardianId.trim()
            if (id.isNotEmpty()) scope.launch {
                val ok = access.grantFieldToGuardianIfAuthorized(
                    student.teacherUserId, id, student.id, "home_practice",
                    UUID.randomUUID().toString(), System.currentTimeMillis()
                )
                status = if (ok) "تم السماح بمشاركة الأنشطة المنزلية." else "لم تُمنح الصلاحية. تحقق من الربط وموافقة ولي الأمر."
            }
        },
        enabled = guardianId.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("السماح بمشاركة الأنشطة المنزلية") }
    SectionTitle("إرسال نشاط منزلي", "لا يمكن الإرسال إلا بعد اعتماد الربط والموافقة ومنح صلاحية الأنشطة المنزلية.")
    if (approvedActivities.isNotEmpty()) {
        approvedActivities.forEach { activity ->
            OutlinedButton(
                onClick = { selectedActivityId = activity.id },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (selectedActivity?.id == activity.id) "✓ ${activity.title}" else activity.title)
            }
        }
    } else {
        InfoNote("لا توجد أنشطة معتمدة لإرسالها.")
    }
    OutlinedTextField(
        homeInstructions,
        { homeInstructions = it },
        label = { Text("تعليمات النشاط المنزلي") },
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = {
            val guardian = guardianId.trim()
            val activity = selectedActivity
            if (guardian.isNotEmpty() && activity != null) scope.launch {
                val now = System.currentTimeMillis()
                val ok = access.createHomePracticeAssignmentIfAuthorized(
                    com.atheer.brainwars.data.local.HomePracticeAssignmentEntity(
                        id = UUID.randomUUID().toString(),
                        studentId = student.id,
                        guardianUserId = guardian,
                        activityId = activity.id,
                        assignedByTeacherId = student.teacherUserId,
                        instructions = homeInstructions.trim(),
                        createdAt = now
                    )
                )
                status = if (ok) "تم إرسال النشاط المنزلي." else "تعذر الإرسال. تحقق من الربط والموافقة والصلاحيات."
            }
        },
        enabled = guardianId.isNotBlank() && approvedActivities.isNotEmpty() && homeInstructions.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("إرسال النشاط المحدد للمنزل") }
    if (status.isNotBlank()) InfoNote(status)
    InfoNote("المعرّف المحلي ليس وسيلة تحقق آمنة. هذا الربط للتجربة على جهاز واحد فقط، ويحتاج إلى آلية اقتران موثوقة قبل الاستخدام بين أجهزة مختلفة.")
}

@Composable
private fun GuardianStudentCard(guardianId: String, studentId: String) {
    val app = LocalContext.current.applicationContext as BrainWarsApplication
    val access = app.accessDao
    val scope = rememberCoroutineScope()
    val visibleName by produceState<String?>(initialValue = null, guardianId, studentId) {
        value = access.getGuardianVisibleStudentNameAtRead(guardianId, studentId, System.currentTimeMillis())
    }
    val assignments by produceState(
        initialValue = emptyList<com.atheer.brainwars.data.local.HomePracticeAssignmentEntity>(),
        guardianId,
        studentId
    ) {
        value = access.getAuthorizedHomeAssignmentsAtRead(guardianId, studentId, System.currentTimeMillis())
    }
    var consentMessage by remember(studentId) { mutableStateOf("") }
    var observation by remember(studentId) { mutableStateOf("") }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(visibleName ?: "ملف مرتبط بانتظار إذن مشاركة الاسم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("معرّف الملف: ${studentId.take(8)}", style = MaterialTheme.typography.labelSmall)
            Button(
                onClick = {
                    scope.launch {
                        val now = System.currentTimeMillis()
                        val ok = access.recordGuardianConsentIfAuthorized(
                            com.atheer.brainwars.data.local.ConsentRecordEntity(
                                id = UUID.randomUUID().toString(),
                                studentId = studentId,
                                guardianUserId = guardianId,
                                consentType = "student_data_sharing",
                                status = "granted",
                                recordedAt = now
                            )
                        )
                        consentMessage = if (ok) "تم تسجيل موافقتك محلياً." else "لا يمكن تسجيل الموافقة قبل اعتماد الربط من المعلم."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("أوافق على مشاركة بيانات التعلم") }
            if (consentMessage.isNotBlank()) Text(consentMessage, style = MaterialTheme.typography.bodySmall)
            Text("الأنشطة المنزلية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (assignments.isEmpty()) {
                Text("لا توجد أنشطة منزلية متاحة أو لم يمنح المعلم صلاحية عرضها.", style = MaterialTheme.typography.bodySmall)
            } else {
                assignments.forEach { assignment ->
                    Text(assignment.instructions, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        observation,
                        { observation = it },
                        label = { Text("ملاحظتك حول النشاط") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                val now = System.currentTimeMillis()
                                val ok = access.recordGuardianFeedbackIfAuthorized(
                                    com.atheer.brainwars.data.local.GuardianFeedbackEntity(
                                        id = UUID.randomUUID().toString(),
                                        assignmentId = assignment.id,
                                        studentId = studentId,
                                        guardianUserId = guardianId,
                                        completionStatus = "completed",
                                        observation = observation.trim(),
                                        createdAt = now
                                    )
                                )
                                consentMessage = if (ok) "تم إرسال الملاحظة للمعلم." else "تعذر إرسال الملاحظة؛ تحقق من الصلاحيات."
                                if (ok) observation = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("تأكيد الإنجاز وإرسال الملاحظة") }
                }
            }
        }
    }
}

@Composable
private fun GuardianSpace() {
    val app = LocalContext.current.applicationContext as BrainWarsApplication
    val access = app.accessDao
    val scope = rememberCoroutineScope()
    var guardianId by remember { mutableStateOf(app.localSessionStore.guardianId()) }
    var guardianName by remember { mutableStateOf(app.localSessionStore.guardianName().orEmpty()) }
    var inputName by remember { mutableStateOf("") }

    if (guardianId == null) {
        SectionTitle("إعداد مساحة ولي الأمر", "أنشئ ملفاً محلياً تجريبياً على هذا الجهاز.")
        OutlinedTextField(inputName, { inputName = it }, label = { Text("اسم ولي الأمر") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(
            onClick = {
                val name = inputName.trim()
                if (name.isNotEmpty()) {
                    val id = UUID.randomUUID().toString()
                    scope.launch {
                        access.insertUser(AppUserEntity(id, name, UserRoles.GUARDIAN, System.currentTimeMillis()))
                        app.localSessionStore.saveGuardian(id, name)
                        guardianName = name
                        guardianId = id
                    }
                }
            },
            enabled = inputName.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("إنشاء ملف ولي الأمر") }
        InfoNote("هذا الملف لا يثبت الهوية ولا يحمي الحساب. لا تستخدم بيانات حقيقية في النموذج.")
    } else {
        val links by access.observeVerifiedLinksForGuardian(guardianId!!).collectAsState(initial = emptyList())
        SectionTitle("مساحة ولي الأمر", "مرحباً، $guardianName")
        InfoNote("معرّف الاقتران المحلي: ${guardianId!!}")
        Text("أرسل هذا المعرّف للمعلم في تجربة الجهاز الواحد فقط.", style = MaterialTheme.typography.bodySmall)
        SectionTitle("ملفات الأبناء المرتبطة", "لن تظهر معلومات الطالب إلا بعد الموافقة ومنح المعلم صلاحية الحقل.")
        if (links.isEmpty()) {
            InfoNote("لا توجد روابط معتمدة بعد. اطلب من المعلم ربط معرّفك بملف الطالب.")
        } else {
            links.forEach { link -> GuardianStudentCard(guardianId!!, link.studentId) }
        }
        OutlinedButton(
            onClick = {
                app.localSessionStore.clearGuardian()
                guardianId = null
                guardianName = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("إنهاء مساحة ولي الأمر على هذا الجهاز") }
    }
}
@Composable
private fun StudentSpace() {
    val app = LocalContext.current.applicationContext as BrainWarsApplication
    val scope = rememberCoroutineScope()
    var inputCode by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf<String?>(null) }
    var studentName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    if (studentId == null) {
        SectionTitle("مساحة الطالب", "أدخل معرّف ملفك لعرض الأنشطة المخصصة على هذا الجهاز.")
        OutlinedTextField(
            inputCode,
            { inputCode = it },
            label = { Text("معرّف ملف الطالب") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = {
                val id = inputCode.trim()
                scope.launch {
                    val user = app.accessDao.getActiveUserWithRole(id, UserRoles.STUDENT)
                    val profile = app.database.brainWarsDao().getActiveStudentProfile(id)
                    if (user != null && profile != null) {
                        studentId = id
                        studentName = profile.displayName
                        message = ""
                    } else {
                        message = "لم يتم العثور على ملف طالب صالح بهذا المعرّف."
                    }
                }
            },
            enabled = inputCode.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("فتح ملف الطالب") }
        if (message.isNotBlank()) InfoNote(message)
        InfoNote("هذه آلية اختيار محلية تجريبية وليست تسجيل دخول آمناً. لا تستخدمها لحماية بيانات حقيقية.")
    } else {
        val assignments by app.accessDao.observeStudentAssignments(studentId!!).collectAsState(initial = emptyList())
        SectionTitle("مرحباً، $studentName", "هذه قائمة الأنشطة التي خصصها المعلم لملفك.")
        if (assignments.isEmpty()) {
            InfoNote("لا توجد أنشطة مخصصة لك حالياً.")
        } else {
            assignments.forEach { StudentAssignmentCard(it.activityId, it.status) }
        }
        InfoNote("سيتم تشغيل الأنشطة التفاعلية بعد دمج محرك Unity. لا نعرض نتائج أو تقدماً وهمياً.")
        OutlinedButton(onClick = { studentId = null; studentName = ""; inputCode = "" }, modifier = Modifier.fillMaxWidth()) {
            Text("تبديل ملف الطالب")
        }
    }
}

@Composable
private fun StudentAssignmentCard(activityId: String, status: String) {
    val dao = (LocalContext.current.applicationContext as BrainWarsApplication).database.brainWarsDao()
    val activity by produceState<com.atheer.brainwars.data.local.ActivityDefinitionEntity?>(
        initialValue = null,
        activityId
    ) {
        value = dao.getActivity(activityId)
    }
    DashboardItem(
        activity?.title ?: "نشاط تعليمي",
        activity?.objective ?: "تفاصيل النشاط غير متاحة حالياً. الحالة: $status"
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DashboardItem(title: String, description: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoNote(message: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Text(message, Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall)
    }
}
