package com.marrdev.fracasometro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Purple,
    unfocusedBorderColor = PurpleDark,
    focusedLabelColor = PurpleLight,
    unfocusedLabelColor = TextDim,
    cursorColor = Purple,
    focusedContainerColor = Surface1,
    unfocusedContainerColor = Surface1
)

@Composable
fun FormScreen(error: String?, onSubmit: (Profile) -> Unit) {
    var age by remember { mutableStateOf("") }
    var employed by remember { mutableStateOf(true) }
    var salary by remember { mutableStateOf("") }
    var dependents by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf("") }
    var ideals by remember { mutableStateOf("") }
    var context by remember { mutableStateOf("") }

    val ageInt = age.toIntOrNull()
    val valid = ageInt != null && ageInt in 14..110

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Fracasómetro", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = PurpleLight)
        Text("Cuéntanos tu situación. Sé honesto, el algoritmo también tiene corazón.", color = TextDim, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))

        OutlinedTextField(
            value = age, onValueChange = { age = it.filter(Char::isDigit).take(3) },
            label = { Text("Edad") }, singleLine = true, colors = fieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("¿Tiene trabajo?", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
            Switch(
                checked = employed, onCheckedChange = { employed = it },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Purple, checkedThumbColor = Color.White,
                    uncheckedTrackColor = Surface1, uncheckedThumbColor = TextDim,
                    uncheckedBorderColor = PurpleDark
                )
            )
        }

        OutlinedTextField(
            value = salary, onValueChange = { salary = it },
            label = { Text("Salario mensual (con moneda)") }, singleLine = true, colors = fieldColors(),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = dependents, onValueChange = { dependents = it.filter(Char::isDigit).take(2) },
            label = { Text("Personas que dependen de él") }, singleLine = true, colors = fieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = goals, onValueChange = { goals = it },
            label = { Text("Objetivos") }, minLines = 2, colors = fieldColors(),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = ideals, onValueChange = { ideals = it },
            label = { Text("Ideales") }, minLines = 2, colors = fieldColors(),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = context, onValueChange = { context = it },
            label = { Text("Circunstancias (opcional)") }, minLines = 2, colors = fieldColors(),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )

        if (error != null) {
            Text(error, color = Color(0xFFFF9EC4), fontSize = 13.sp)
        }

        Button(
            onClick = {
                onSubmit(
                    Profile(
                        age = ageInt ?: 0, employed = employed, salary = salary,
                        dependents = dependents.toIntOrNull() ?: 0,
                        goals = goals, ideals = ideals, context = context
                    )
                )
            },
            enabled = valid,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Purple, contentColor = Color.White,
                disabledContainerColor = Surface1, disabledContentColor = TextDim
            ),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) { Text("Calcular", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
fun LoadingScreen() {
    val t = rememberInfiniteTransition(label = "pulse")
    val s by t.animateFloat(
        0.85f, 1.1f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s"
    )
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(90.dp)
                .scale(s)
                .alpha(0.9f)
                .then(Modifier),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Purple, trackColor = Surface1, strokeWidth = 4.dp, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(24.dp))
        Text("Analizando tu destino…", color = PurpleLight, fontSize = 16.sp)
    }
}

@Composable
fun ResultScreen(v: Verdict, onRetry: () -> Unit) {
    val progress = remember { Animatable(0f) }
    var showDetails by remember { mutableStateOf(false) }

    LaunchedEffect(v) {
        progress.animateTo(v.score, tween(3000, easing = FastOutSlowInEasing))
        showDetails = true
    }

    val shown = progress.value
    val ringColor = lerp(PurpleLight, PurpleDark, (shown / 10f).coerceIn(0f, 1f))

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 22.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = Surface1, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                rotate(-90f) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(PurpleLight, ringColor)),
                        startAngle = 0f, sweepAngle = 360f * (shown / 10f), useCenter = false,
                        topLeft = Offset(inset, inset), size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    String.format(Locale.US, "%.1f", shown),
                    fontSize = 64.sp, fontWeight = FontWeight.Bold, color = Color.White
                )
                Text("de 10", color = TextDim, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(24.dp))

        AnimatedVisibility(
            visible = showDetails,
            enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 4 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    v.title, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                    color = PurpleLight, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(v.summary, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, fontSize = 15.sp)
                Spacer(Modifier.height(20.dp))

                Surface(color = Surface1, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Factores", color = TextDim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        v.factors.forEach {
                            Row {
                                Text("•  ", color = Purple, fontWeight = FontWeight.Bold)
                                Text(it, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Purple),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PurpleLight),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Calcular de nuevo") }
            }
        }
    }
}
