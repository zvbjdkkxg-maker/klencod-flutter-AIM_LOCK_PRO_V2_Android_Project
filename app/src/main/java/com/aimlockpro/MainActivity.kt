package com.aimlockpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val Bg = Color(0xFF070B0A)
private val Panel = Color(0xFF101A16)
private val Neon = Color(0xFF39FF88)
private val Muted = Color(0xFF9BB5A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AimLockApp() }
    }
}

@Composable
fun AimLockApp() {
    var tab by remember { mutableIntStateOf(0) }
    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Text("AIM LOCK PRO", color = Neon, fontSize = 27.sp)
            Text("TRAIN • TUNE • IMPROVE", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("الرئيسية", "أهداف متحركة", "رد الفعل", "الحساسية").forEachIndexed { i, label ->
                    Button(onClick = { tab = i }, modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tab == i) Neon else Panel,
                            contentColor = if (tab == i) Bg else Neon
                        )) { Text(label, fontSize = 10.sp) }
                }
            }
            Spacer(Modifier.height(16.dp))
            when (tab) {
                0 -> HomeScreen { tab = 1 }
                1 -> MovingTargetScreen()
                2 -> ReactionScreen()
                else -> SensitivityScreen()
            }
            Spacer(Modifier.weight(1f))
            Text("تدريب مستقل — لا يتصل بببجي ولا يغيّر ملفات اللعبة", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun PanelBox(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(15.dp), content = content)
}

@Composable
fun HomeScreen(start: () -> Unit) {
    PanelBox {
        Text("مرحباً بك", color = Neon, fontSize = 22.sp)
        Spacer(Modifier.height(8.dp))
        Text("درّب سرعة الاستجابة وتتبع الأهداف، ثم دوّن إعداداتك داخل اللعبة يدوياً.", color = Color.White)
        Spacer(Modifier.height(12.dp))
        Text("الجهاز: Tecno Pova 7 Ultra 5G", color = Muted)
        Text("اللعبة: PUBG Mobile Global", color = Muted)
        Text("السلاح المستهدف: M416", color = Muted)
        Spacer(Modifier.height(12.dp))
        Button(onClick = start, colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Bg)) {
            Text("ابدأ تدريب الأهداف")
        }
    }
}

@Composable
fun MovingTargetScreen() {
    var running by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var seconds by remember { mutableIntStateOf(30) }
    var x by remember { mutableFloatStateOf(0.5f) }
    var y by remember { mutableFloatStateOf(0.5f) }
    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }
        if (seconds == 0) running = false
    }
    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(650)
            x = Random.nextFloat() * 0.82f + 0.08f
            y = Random.nextFloat() * 0.72f + 0.14f
        }
    }
    PanelBox {
        Text("تتبّع الأهداف المتحركة", color = Neon, fontSize = 19.sp)
        Text("المس الدائرة كلما انتقلت إلى مكان جديد. مدة الجولة 30 ثانية.", color = Muted)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("الوقت: ${seconds}s", color = Color.White)
            Text("النقاط: $score", color = Neon)
        }
        Spacer(Modifier.height(10.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().height(260.dp).background(Bg, RoundedCornerShape(14.dp))) {
            val targetSize = 48.dp
            val maxX = (maxWidth - targetSize).coerceAtLeast(0.dp)
            val maxY = (maxHeight - targetSize).coerceAtLeast(0.dp)
            val animatedX by animateDpAsState(maxX * x, tween(500), label = "targetX")
            val animatedY by animateDpAsState(maxY * y, tween(500), label = "targetY")
            if (running) {
                Box(Modifier.offset(animatedX, animatedY).size(targetSize)
                    .background(Neon.copy(alpha = 0.18f), CircleShape)
                    .clickable {
                        score++
                        x = Random.nextFloat() * 0.82f + 0.08f
                        y = Random.nextFloat() * 0.72f + 0.14f
                    }, contentAlignment = Alignment.Center) {
                    Text("◎", color = Neon, fontSize = 34.sp)
                }
            } else {
                Text(if (seconds == 0) "انتهت الجولة" else "اضغط ابدأ للانطلاق", color = Muted,
                    modifier = Modifier.align(Alignment.Center))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { score = 0; seconds = 30; x = .5f; y = .5f; running = true },
                colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Bg)) { Text("ابدأ الجولة") }
            OutlinedButton(onClick = { running = false; score = 0; seconds = 30 }) { Text("إعادة", color = Neon) }
        }
    }
}

@Composable
fun ReactionScreen() {
    var phase by remember { mutableStateOf("ready") }
    var startNanos by remember { mutableLongStateOf(0L) }
    var result by remember { mutableLongStateOf(0L) }
    var falseStart by remember { mutableStateOf(false) }

    LaunchedEffect(phase) {
        if (phase == "waiting") {
            delay(Random.nextLong(1500, 4500))
            if (phase == "waiting") {
                startNanos = System.nanoTime()
                phase = "go"
            }
        }
    }
    PanelBox {
        Text("اختبار سرعة رد الفعل", color = Neon, fontSize = 19.sp)
        Text("ابدأ، وانتظر تحوّل اللوحة إلى الأخضر، ثم المسها بأسرع ما تستطيع.", color = Muted)
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(190.dp)
            .background(when (phase) {
                "go" -> Neon
                "waiting" -> Color(0xFF6B2424)
                else -> Bg
            }, RoundedCornerShape(14.dp))
            .clickable {
                when (phase) {
                    "ready" -> { falseStart = false; phase = "waiting" }
                    "waiting" -> { falseStart = true; phase = "ready" }
                    "go" -> { result = (System.nanoTime() - startNanos) / 1_000_000; phase = "result" }
                    "result" -> phase = "ready"
                }
            }, contentAlignment = Alignment.Center) {
            Text(when (phase) {
                "waiting" -> "انتظر..."
                "go" -> "اضغط الآن!"
                "result" -> "${result} ms"
                else -> "المس للبدء"
            }, color = if (phase == "go") Bg else Color.White, fontSize = 25.sp)
        }
        Spacer(Modifier.height(10.dp))
        if (falseStart) Text("بداية مبكرة! حاول مرة ثانية.", color = Color(0xFFFF7777))
        if (phase == "result") Text("نتيجتك: $result ملي ثانية", color = Neon)
        Text("نصيحة: كرر الاختبار عدة مرات وقارن متوسط نتائجك.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun SensitivityScreen() {
    var gyro by remember { mutableFloatStateOf(60f) }
    var camera by remember { mutableFloatStateOf(100f) }
    PanelBox {
        Text("دفتر الحساسية", color = Neon, fontSize = 20.sp)
        Text("قيم للتدوين والتجربة اليدوية فقط؛ لا تغيّر إعدادات اللعبة تلقائياً.", color = Muted)
        Spacer(Modifier.height(12.dp))
        Text("الجيروسكوب: ${gyro.toInt()}", color = Color.White)
        Slider(value = gyro, onValueChange = { gyro = it }, valueRange = 0f..300f,
            colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon))
        Text("حساسية الكاميرا: ${camera.toInt()}", color = Color.White)
        Slider(value = camera, onValueChange = { camera = it }, valueRange = 0f..200f,
            colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon))
        Text("ابدأ بقيمة الجيروسكوب التي اعتدت عليها، ثم غيّر تدريجياً بعد التدريب.", color = Muted)
    }
}
