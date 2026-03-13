package com.fred.motocontrolapp.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.fred.motocontrolapp.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCarreraScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    var precio by remember { mutableStateOf("") }
    var destino by remember { mutableStateOf("") }
    var metodoPago by remember { mutableStateOf("Efectivo") }
    var showError by remember { mutableStateOf(false) }
    var isErrorActive by remember { mutableStateOf(false) }
    
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
            )
    )
    
    val isPrecioValid = try {
        precio.isNotBlank() && precio.toDouble() > 0
    } catch (e: Exception) {
        false
    }

    val amountTextColor by animateColorAsState(
        targetValue = if (isErrorActive) Color.Red else Color.White,
        animationSpec = tween(durationMillis = 300)
    )

    // Enfocar automáticamente el campo de precio al entrar
    LaunchedEffect(Unit) {
        delay(300)
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Carrera", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(paddingValues)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Espacio superior reducido
                Spacer(modifier = Modifier.height(16.dp))

                // Monto (Sin el offset lateral, solo centrado)
                Row(
                    modifier = Modifier.
                    padding(vertical = 12.dp).
                    offset(x = 132.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "S/ ",
                        style = MaterialTheme.typography.displayLarge,
                        color = amountTextColor,
                        fontWeight = FontWeight.Bold
                    )
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (precio.isEmpty()) {
                            Text(
                                "0.0",
                                style = MaterialTheme.typography.displayLarge,
                                color = amountTextColor.copy(alpha = 0.3f),
                                fontWeight = FontWeight.Bold)
                        }
                        BasicTextField(
                            value = precio,
                            onValueChange = { if (it.length <= 6) precio = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.focusRequester(focusRequester),
                            textStyle = TextStyle(
                                fontSize = 57.sp,
                                color = amountTextColor,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Start
                            ),
                            cursorBrush = SolidColor(Color.White),
                            singleLine = true
                        )
                    }
                }

                // Burbuja
                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Carrera (S/ ${if (precio.isEmpty()) "0.0" else precio})", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Pago
                Text("Tipo de Pago", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    PaymentMethodButton("Efectivo", Icons.Default.Payments, metodoPago == "Efectivo", Color(0xFFFFD54F), { metodoPago = "Efectivo" }, Modifier.weight(1f))
                    PaymentMethodButton("Yape/Plin", Icons.Default.QrCode, metodoPago == "Yape/Plin", Color(0xFF4FC3F7), { metodoPago = "Yape/Plin" }, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Destino
                OutlinedTextField(
                    value = destino,
                    onValueChange = { destino = it },
                    label = { Text("Destino (Opcional)", color = Color.White.copy(alpha = 0.6f)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color.White, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Botón LISTO
                Button(
                    onClick = {
                        if (isPrecioValid) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.agregarCarrera("", destino, precio.toDouble(), metodoPago)
                            navController.popBackStack()
                        } else {
                            scope.launch {
                                isErrorActive = true; showError = true
                                haptic.performHapticFeedback(HapticFeedbackType.Reject)
                                delay(500); isErrorActive = false; delay(1500); showError = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isPrecioValid) Color(0xFF4CAF50) else Color.Gray.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("LISTO", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                
                // Espacio extra al final para scroll
                Spacer(modifier = Modifier.height(32.dp))
            }

            AnimatedVisibility(visible = showError, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)) {
                Surface(color = Color.Red.copy(alpha = 0.9f), shape = RoundedCornerShape(12.dp)) {
                    Text("⚠️ Ingresa un monto válido", color = Color.White, modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
fun PaymentMethodButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (selected) color else Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
        border = if (selected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.Black else Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = if (selected) Color.Black else Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
