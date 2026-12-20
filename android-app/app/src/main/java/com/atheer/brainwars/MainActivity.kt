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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class AppSpace(val title: String, val subtitle: String) {
    TEACHER("مساحة المعلم", "إدارة التعلم والأنشطة ومتابعة التقدم"),
    GUARDIAN("مساحة ولي الأمر", "متابعة ما شاركه المعلم والمساندة المنزلية"),
    STUDENT("مساحة الطالب", "أنشطة تعليمية مبسطة وتفاعلية")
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
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                BrandHeader()
                if (selectedSpace == null) {
                    Text(
                        "اختر مساحة الاستخدام",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "تجربة واحدة بثلاث واجهات تناسب دور كل مستخدم.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RoleCard(
                        title = AppSpace.TEACHER.title,
                        description = "إنشاء الخطط، تنظيم الجلسات، اختيار الأنشطة ومراجعة النتائج.",
                        action = "الدخول إلى مساحة المعلم",
                        onClick = { selectedSpace = AppSpace.TEACHER }
                    )
                    RoleCard(
                        title = AppSpace.GUARDIAN.title,
                        description = "الاطلاع على الملخصات والأنشطة المنزلية التي أتاحها المعلم فقط.",
                        action = "الدخول إلى مساحة ولي الأمر",
                        onClick = { selectedSpace = AppSpace.GUARDIAN }
                    )
                    RoleCard(
                        title = AppSpace.STUDENT.title,
                        description = "الوصول إلى الأنشطة المخصصة للطالب وتجربة التعلم التفاعلي.",
                        action = "الدخول إلى مساحة الطالب",
                        onClick = { selectedSpace = AppSpace.STUDENT }
                    )
                    Text(
                        "نموذج واجهات أولي — لا يتضمن تسجيل دخول أو صلاحيات إنتاجية بعد.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    OutlinedButton(onClick = { selectedSpace = null }) {
                        Text("العودة إلى اختيار المساحة")
                    }
                    when (selectedSpace) {
                        AppSpace.TEACHER -> TeacherDashboard()
                        AppSpace.GUARDIAN -> GuardianDashboard()
                        AppSpace.STUDENT -> StudentDashboard()
                        null -> Unit
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "ATHEER  •  BRAIN WARS AR  •  نسخة تجريبية 0.1",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "BRAIN WARS AR",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "التعلّم ينمو خطوة بخطوة",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    action: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text(action)
            }
        }
    }
}

@Composable
private fun DashboardTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DashboardItem(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TeacherDashboard() {
    DashboardTitle(AppSpace.TEACHER.title, AppSpace.TEACHER.subtitle)
    DashboardItem("ملفات الطلاب", "إضافة ملفات تعليمية ومتابعة الأهداف الفردية.")
    DashboardItem("مخطط التعلم", "بناء خطة وأنشطة مناسبة للأهداف التعليمية.")
    DashboardItem("استوديو الأنشطة", "إعداد أنشطة من قوالب تعليمية معتمدة.")
    DashboardItem("الجلسات والنتائج", "تنظيم الجلسات ومراجعة مؤشرات أداء المهام.")
    DashboardItem("التواصل مع ولي الأمر", "اختيار ملخصات وأنشطة منزلية لمشاركتها.")
}

@Composable
private fun GuardianDashboard() {
    DashboardTitle(AppSpace.GUARDIAN.title, AppSpace.GUARDIAN.subtitle)
    DashboardItem("ملخص التقدم المشترك", "تظهر هنا المعلومات التي يختار المعلم مشاركتها معك.")
    DashboardItem("أنشطة المنزل", "راجع الأنشطة المنزلية المرسلة وسجّل إتمامها.")
    DashboardItem("ملاحظات ولي الأمر", "أرسل ملاحظة للمعلم حول تجربة النشاط في المنزل.")
    Text(
        "لا تعرض هذه الواجهة ملاحظات المعلم الخاصة أو سجلات طلاب آخرين.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun StudentDashboard() {
    DashboardTitle(AppSpace.STUDENT.title, AppSpace.STUDENT.subtitle)
    DashboardItem("أنشطتي", "الأنشطة التي خُصصت لك ستكون متاحة هنا.")
    DashboardItem("ابدأ نشاطاً", "تجربة تفاعلية قصيرة مع تعليمات واضحة.")
    DashboardItem("تقدمي", "عرض مبسط لتقدمك في الأنشطة المخصصة.")
    Text(
        "التجربة مصممة لتكون واضحة ومناسبة للعمر وسهلة الاستخدام.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
