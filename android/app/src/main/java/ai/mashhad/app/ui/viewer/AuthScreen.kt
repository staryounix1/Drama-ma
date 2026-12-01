package ai.mashhad.app.ui.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.data.Cloud
import ai.mashhad.app.data.CloudException
import ai.mashhad.app.ui.PrimaryButton
import ai.mashhad.app.ui.theme.Cairo
import ai.mashhad.app.ui.theme.Fg
import ai.mashhad.app.ui.theme.Gold
import ai.mashhad.app.ui.theme.Heading
import ai.mashhad.app.ui.theme.Ink
import ai.mashhad.app.ui.theme.Line
import ai.mashhad.app.ui.theme.Muted
import ai.mashhad.app.ui.theme.Rose
import ai.mashhad.app.ui.theme.RoseSoft
import ai.mashhad.app.ui.theme.Surface1
import ai.mashhad.app.ui.theme.Surface2
import kotlinx.coroutines.launch

/**
 * شاشة الدخول الحقيقية (15): بريد وكلمة مرور أو رمز تحقق عبر Supabase Auth،
 * مع مسار ضيف يبقى متاحًا.
 */
@Composable
fun AuthScreen(
    onSignedIn: () -> Unit,
    onGuest: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var otpSent by rememberSaveable { mutableStateOf(false) }
    var otpMode by rememberSaveable { mutableStateOf(false) }
    var creating by rememberSaveable { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }

    fun fail(e: Throwable) {
        error = when (e) {
            is CloudException -> e.message ?: "تعذّر إكمال الطلب."
            else -> "تعذّر إكمال الطلب — تحقق من الاتصال."
        }
    }

    fun submit() {
        error = null
        notice = null
        if (!email.contains('@') || email.length < 5) {
            error = "اكتب بريدًا إلكترونيًا صحيحًا."
            return
        }
        if (password.length < 8) {
            error = "كلمة المرور 8 أحرف على الأقل."
            return
        }
        busy = true
        scope.launch {
            try {
                if (creating) {
                    val opened = Cloud.signUp(email, password, "")
                    if (opened) onSignedIn() else {
                        notice = "أنشأنا حسابك — افتح رسالة التأكيد على بريدك ثم سجّل الدخول."
                        creating = false
                    }
                } else {
                    Cloud.signIn(email, password)
                    onSignedIn()
                }
            } catch (e: Throwable) {
                fail(e)
            } finally {
                busy = false
            }
        }
    }

    fun sendCode() {
        error = null
        notice = null
        if (!email.contains('@')) {
            error = "اكتب بريدًا إلكترونيًا صحيحًا."
            return
        }
        busy = true
        scope.launch {
            try {
                Cloud.sendEmailOtp(email)
                otpSent = true
                notice = "أرسلنا رمزًا من 6 أرقام إلى بريدك."
            } catch (e: Throwable) {
                fail(e)
            } finally {
                busy = false
            }
        }
    }

    fun verifyCode() {
        error = null
        if (code.trim().length < 4) {
            error = "اكتب الرمز الذي وصلك."
            return
        }
        busy = true
        scope.launch {
            try {
                Cloud.verifyEmailOtp(email, code)
                onSignedIn()
            } catch (e: Throwable) {
                fail(e)
            } finally {
                busy = false
            }
        }
    }

    fun recover() {
        error = null
        notice = null
        if (!email.contains('@')) {
            error = "اكتب بريدك أولًا ثم اضغط «نسيت كلمة المرور»."
            return
        }
        busy = true
        scope.launch {
            try {
                Cloud.recover(email)
                notice = "أرسلنا رابط إعادة تعيين كلمة المرور إلى بريدك."
            } catch (e: Throwable) {
                fail(e)
            } finally {
                busy = false
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Ink),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Rose.copy(alpha = 0.22f), Color(0xFF2A1030).copy(alpha = 0.35f), Ink),
                    ),
                ),
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(30.dp))
            Box(
                Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Rose, Color(0xFF8B3FF0)))),
                contentAlignment = Alignment.Center,
            ) {
                Text("م", color = Color.White, fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 28.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "مشهد دراما",
                style = MaterialTheme.typography.labelLarge,
                color = Heading,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "منصة المسلسلات القصيرة الفاخرة",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
            Spacer(Modifier.height(22.dp))
            Text(
                "مرحبًا بك مجددًا",
                style = MaterialTheme.typography.headlineMedium,
                color = Heading,
                textAlign = TextAlign.Center,
            )
            Text(
                "سجّل الدخول لتتابع من حيث توقفت على كل أجهزتك.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Gold.copy(alpha = 0.18f), Color(0xFF3A2A08))))
                    .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Gold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.Star, null, tint = Gold, modifier = Modifier.size(17.dp)) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("مكافأة التسجيل — 50 عملة", style = MaterialTheme.typography.titleSmall, color = Gold)
                    Text(
                        "تُضاف مرة واحدة إلى رصيد حسابك السحابي.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE6D3A3),
                    )
                }
            }
            if (!Cloud.configured) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "لم تُضبط مفاتيح Supabase في نسخة البناء، لذلك تعطّل الدخول السحابي. تابع كزائر.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseSoft,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
                    .padding(3.dp),
            ) {
                listOf("كلمة المرور" to false, "رمز التحقق (OTP)" to true).forEach { (label, isOtp) ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (otpMode == isOtp) Surface2 else Color.Transparent)
                            .clickable {
                                otpMode = isOtp
                                error = null
                                notice = null
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (otpMode == isOtp) Heading else Muted,
                            fontWeight = if (otpMode == isOtp) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            AuthField(
                value = email,
                onChange = { email = it.trim() },
                hint = "البريد الإلكتروني",
                keyboard = KeyboardType.Email,
            )
            Spacer(Modifier.height(10.dp))
            if (!otpMode) {
                AuthField(
                    value = password,
                    onChange = { password = it },
                    hint = if (creating) "كلمة مرور جديدة (8 أحرف+)" else "كلمة المرور",
                    keyboard = KeyboardType.Password,
                    secret = true,
                    shown = showPassword,
                    onToggleShown = { showPassword = !showPassword },
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        "نسيت كلمة المرور؟",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseSoft,
                        modifier = Modifier.clickable(enabled = !busy) { recover() },
                    )
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    if (busy) "جارٍ…" else if (creating) "إنشاء حساب" else "تسجيل الدخول",
                    Modifier.fillMaxWidth(),
                    enabled = !busy,
                ) { submit() }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (creating) "لديك حساب بالفعل؟ سجّل الدخول" else "ليس لديك حساب؟ إنشاء حساب جديد",
                    style = MaterialTheme.typography.labelMedium,
                    color = Heading,
                    modifier = Modifier.clickable {
                        creating = !creating
                        error = null
                        notice = null
                    },
                )
            } else {
                if (!otpSent) {
                    PrimaryButton(if (busy) "جارٍ الإرسال…" else "أرسل الرمز إلى بريدي", Modifier.fillMaxWidth(), enabled = !busy) {
                        sendCode()
                    }
                } else {
                    AuthField(
                        value = code,
                        onChange = { code = it.filter { c -> c.isDigit() }.take(6) },
                        hint = "الرمز المكوّن من 6 أرقام",
                        keyboard = KeyboardType.NumberPassword,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(if (busy) "جارٍ التحقق…" else "تحقّق وتابع", Modifier.fillMaxWidth(), enabled = !busy) {
                        verifyCode()
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "لم يصلك الرمز؟ أعد الإرسال",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseSoft,
                        modifier = Modifier.clickable(enabled = !busy) { sendCode() },
                    )
                }
            }
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    error.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = RoseSoft,
                    textAlign = TextAlign.Center,
                )
            }
            if (notice != null) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Check, null, tint = Color(0xFF6EE7A8), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(notice.orEmpty(), style = MaterialTheme.typography.labelSmall, color = Color(0xFF6EE7A8))
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f).height(1.dp).background(Line))
                Text("أو", style = MaterialTheme.typography.labelSmall, color = Muted, modifier = Modifier.padding(horizontal = 8.dp))
                Box(Modifier.weight(1f).height(1.dp).background(Line))
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
                    .clickable(onClick = onGuest)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "المتابعة كزائر — التقدم يُحفظ على هذا الجهاز",
                    style = MaterialTheme.typography.labelMedium,
                    color = Fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "بالمتابعة أنت توافق على الشروط وسياسة الخصوصية.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun AuthField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    keyboard: KeyboardType,
    secret: Boolean = false,
    shown: Boolean = false,
    onToggleShown: () -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(color = Fg, fontFamily = Cairo, fontSize = 14.sp),
            cursorBrush = SolidColor(Rose),
            keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = ImeAction.Next),
            visualTransformation = if (secret && !shown) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(hint, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    inner()
                }
            },
        )
        if (secret) {
            Spacer(Modifier.width(8.dp))
            Icon(
                if (shown) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                "إظهار كلمة المرور",
                tint = Muted,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onToggleShown() },
            )
        }
    }
}
