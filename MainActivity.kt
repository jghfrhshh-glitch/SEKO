package com.seko.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF111318)
private val Panel = Color(0xFF1D2028)
private val Gold = Color(0xFFD8BD86)
private val Muted = Color(0xFF9A9DA7)
private val Paper = Color(0xFFF5F2EA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SekoApp() }
    }
}

@Composable
fun SekoApp() {
    var signedIn by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("الرئيسية") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            background = Ink,
            surface = Panel,
            onBackground = Paper,
            onSurface = Paper
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (!signedIn) {
                LoginScreen(onContinue = { signedIn = true })
            } else {
                MainShell(page = page, onPage = { page = it })
            }
        }
    }
}

@Composable
fun LoginScreen(onContinue: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("S E K O", color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(if (createMode) "أنشئ حسابك" else "أهلاً بك من جديد", color = Paper, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("مساحتك الاجتماعية، بأسلوبك", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(34.dp))
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("البريد الإلكتروني أو اسم المستخدم") },
            singleLine = true,
            colors = fieldColors()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("كلمة المرور") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = fieldColors()
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (createMode) "إنشاء حساب" else "تسجيل الدخول", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { createMode = !createMode }) {
            Text(if (createMode) "لديك حساب؟ تسجيل الدخول" else "إنشاء حساب جديد", color = Gold)
        }
        Spacer(Modifier.height(28.dp))
        Text("SEKO  •  الإصدار الأولي", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold,
    unfocusedBorderColor = Color(0xFF454954),
    focusedLabelColor = Gold,
    unfocusedLabelColor = Muted,
    focusedTextColor = Paper,
    unfocusedTextColor = Paper,
    cursorColor = Gold
)

@Composable
fun MainShell(page: String, onPage: (String) -> Unit) {
    Scaffold(
        containerColor = Ink,
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(Ink).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SEKO", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                IconButton(onClick = { onPage("الإشعارات") }) { Icon(Icons.Default.NotificationsNone, null, tint = Paper) }
                IconButton(onClick = { onPage("الرسائل") }) { Icon(Icons.Default.ChatBubbleOutline, null, tint = Paper) }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Paper) {
                val items = listOf(
                    Triple("الرئيسية", Icons.Default.Home, "الرئيسية"),
                    Triple("الفيديو", Icons.Default.PlayCircle, "الفيديو"),
                    Triple("إنشاء", Icons.Default.AddCircleOutline, "إنشاء"),
                    Triple("الأصدقاء", Icons.Default.People, "الأصدقاء"),
                    Triple("حسابي", Icons.Default.Person, "حسابي")
                )
                items.forEach { (label, icon, target) ->
                    NavigationBarItem(
                        selected = page == target,
                        onClick = { onPage(target) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            selectedTextColor = Gold,
                            indicatorColor = Color(0xFF34302A),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (page) {
            "الفيديو" -> VideosPage(Modifier.padding(padding))
            "إنشاء" -> CreatePage(Modifier.padding(padding))
            "الأصدقاء" -> FriendsPage(Modifier.padding(padding))
            "حسابي" -> ProfilePage(Modifier.padding(padding))
            "الرسائل" -> SimplePage("الرسائل", "ستظهر محادثاتك هنا", Modifier.padding(padding))
            "الإشعارات" -> SimplePage("الإشعارات", "ستظهر التنبيهات هنا", Modifier.padding(padding))
            else -> FeedPage(Modifier.padding(padding))
        }
    }
}

@Composable
fun FeedPage(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        item {
            Text("آخر المستجدات", color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 14.dp))
            StoriesRow()
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(Gold, CircleShape), contentAlignment = Alignment.Center) {
                    Text("S", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text("بماذا تفكر؟", color = Muted, modifier = Modifier.weight(1f))
                Icon(Icons.Default.Image, null, tint = Gold)
            }
            Spacer(Modifier.height(14.dp))
        }
        items(5) { index ->
            PostCard(
                name = listOf("سارة أحمد", "محمد علي", "نور حسن", "عمر خالد", "ليان")[index],
                body = listOf(
                    "بداية يوم جديد مليء بالأمل ✨",
                    "لحظات جميلة تستحق المشاركة.",
                    "كل شيء جميل يبدأ بخطوة صغيرة.",
                    "مساء هادئ للجميع 🌙",
                    "شاركوني آراءكم!"
                )[index]
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun StoriesRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        listOf("قصتك", "سارة", "محمد", "نور", "عمر").forEachIndexed { i, name ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(54.dp).background(if (i == 0) Panel else Color(0xFF39332A), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(if (i == 0) Icons.Default.Add else Icons.Default.Person, null, tint = Gold)
                }
                Spacer(Modifier.height(5.dp))
                Text(name, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PostCard(name: String, body: String) {
    var liked by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(12) }
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(Color(0xFF39332A), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Gold)
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Paper, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("منذ قليل", color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.MoreHoriz, null, tint = Muted)
        }
        Spacer(Modifier.height(12.dp))
        Text(body, color = Paper, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(145.dp).background(Color(0xFF292C34), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Text("مساحة الصورة أو الفيديو", color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text("$count إعجاباً  •  3 تعليقات", color = Muted, fontSize = 12.sp)
        HorizontalDivider(color = Color(0xFF383B44), modifier = Modifier.padding(vertical = 8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            TextButton(onClick = { liked = !liked; count += if (liked) 1 else -1 }) {
                Icon(Icons.Default.Favorite, null, tint = if (liked) Color(0xFFE47B83) else Muted)
                Spacer(Modifier.width(5.dp)); Text("إعجاب", color = if (liked) Gold else Muted)
            }
            TextButton(onClick = {}) { Icon(Icons.Default.ChatBubbleOutline, null, tint = Muted); Spacer(Modifier.width(5.dp)); Text("تعليق", color = Muted) }
            TextButton(onClick = {}) { Icon(Icons.Default.Share, null, tint = Muted); Spacer(Modifier.width(5.dp)); Text("مشاركة", color = Muted) }
        }
    }
}

@Composable
fun VideosPage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("اكتشف الفيديوهات", color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        repeat(3) { i ->
            Box(Modifier.fillMaxWidth().weight(1f).padding(bottom = 12.dp).background(Color(0xFF252832), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PlayCircle, null, tint = Gold, modifier = Modifier.size(54.dp))
                    Text("فيديو تجريبي ${i + 1}", color = Paper)
                    Text("سيتم ربط تشغيل الفيديو لاحقاً", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun CreatePage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.AddCircle, null, tint = Gold, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("أنشئ منشوراً جديداً", color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("شارك صورة أو فيديو أو فكرة مع مجتمع SEKO", color = Muted)
        Spacer(Modifier.height(20.dp))
        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)) { Text("اختيار صورة أو فيديو") }
    }
}

@Composable
fun FriendsPage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("الأصدقاء والمتابعة", color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        repeat(6) { i ->
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(Color(0xFF39332A), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Gold) }
                Spacer(Modifier.width(12.dp))
                Text("مستخدم SEKO ${i + 1}", color = Paper, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = {}, colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold)) { Text("متابعة") }
            }
        }
    }
}

@Composable
fun ProfilePage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(25.dp))
        Box(Modifier.size(92.dp).background(Color(0xFF39332A), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, null, tint = Gold, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("مستخدم SEKO", color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("@seko_user", color = Muted)
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Stat("0", "منشور")
            Stat("0", "متابع")
            Stat("0", "يتابع")
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = {}, colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold)) { Text("تعديل الملف الشخصي") }
    }
}

@Composable
fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Paper, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun SimplePage(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(title, color = Paper, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Muted)
    }
}
