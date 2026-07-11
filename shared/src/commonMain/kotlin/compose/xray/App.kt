package compose.xray

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.xray.model.*
import compose.xray.viewmodel.AppViewModel
import compose.xray.viewmodel.UiState
import kotlinx.coroutines.delay
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun App(
    viewModel: AppViewModel = remember { AppViewModel() },
    initialUrl: String? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val isAboutVisible by viewModel.isAboutVisible.collectAsState()
    var urlInput by remember { mutableStateOf(initialUrl ?: "") }
    
    // Auto-start scan if initialUrl is provided
    LaunchedEffect(initialUrl) {
        if (!initialUrl.isNullOrBlank()) {
            viewModel.analyze(initialUrl)
        }
    }
    
    val neonCyan = Color(0xFF00FBFF)
    val neonMagenta = Color(0xFFFF00E5)
    val hackerBlack = Color(0xFF020205)
    
    val colorScheme = darkColorScheme(
        primary = neonCyan,
        secondary = neonMagenta,
        background = hackerBlack,
        surface = Color(0xFF0A0A1F)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography().copy(
            headlineLarge = Typography().headlineLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black),
            bodyMedium = Typography().bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            MorphingBackground()
            HackerGridBackground()
            CyberParticles()

            val isSuccess = uiState is UiState.Success
            
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // INTEGRATED TOP BAR & INPUT
                CyberDashboardHeader(
                    isCompact = isSuccess,
                    urlInput = urlInput,
                    onUrlChange = { urlInput = it },
                    onAnalyze = { viewModel.analyze(urlInput) },
                    onStop = { viewModel.stopAnalyze() },
                    isLoading = uiState is UiState.Loading,
                    onShowAbout = { viewModel.toggleAbout(true) }
                )

                Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp)) {
                    AnimatedContent(
                        targetState = uiState,
                        transitionSpec = {
                            (fadeIn(tween(700)) + scaleIn(initialScale = 0.8f))
                                .togetherWith(fadeOut(tween(400)) + scaleOut(targetScale = 1.1f))
                        }
                    ) { state ->
                        when (state) {
                            is UiState.Success -> ModernDashboardView(state.result, state.grouped)
                            is UiState.Loading -> NeuralLoadingView(phase = state.phase, onStop = { viewModel.stopAnalyze() })
                            is UiState.Error -> CoreErrorView(state.message, onRetry = { viewModel.resetState() })
                            is UiState.Idle -> BigCentralScanner(
                                urlInput = urlInput,
                                onUrlChange = { urlInput = it },
                                onAnalyze = { viewModel.analyze(urlInput) }
                            )
                        }
                    }
                }
            }

            if (isAboutVisible) {
                CyberAboutOverlay(onClose = { viewModel.toggleAbout(false) })
            }
        }
    }
}

@Composable
fun CyberDashboardHeader(
    isCompact: Boolean,
    urlInput: String,
    onUrlChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onStop: () -> Unit,
    isLoading: Boolean,
    onShowAbout: () -> Unit
) {
    val height by animateDpAsState(if (isCompact) 80.dp else 60.dp)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onShowAbout) {
            Icon(Icons.Default.Menu, contentDescription = null, tint = Color(0xFF00FBFF))
        }

        if (isCompact) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color(0xFF00FBFF).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = Color(0xFF00FBFF), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(12.dp))
                    TextField(
                        value = urlInput,
                        onValueChange = onUrlChange,
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White.copy(alpha = 0.6f)
                        ),
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    )
                    IconButton(onClick = onAnalyze) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF00FBFF), modifier = Modifier.size(18.dp))
                    }
                }
            }
        } else {
            Text(
                "COMPOSER_XRAY",
                color = Color.White,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                fontSize = 14.sp
            )
        }

        Icon(Icons.Default.Security, contentDescription = null, tint = Color.Cyan.copy(alpha = 0.3f))
    }
}

@Composable
fun BigCentralScanner(
    urlInput: String,
    onUrlChange: (String) -> Unit,
    onAnalyze: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            TargetScannerHexagon(isLoading = false)
            Column(
                modifier = Modifier.width(280.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NeonMorphicInput(
                    value = urlInput,
                    onValueChange = onUrlChange,
                    onAnalyze = onAnalyze,
                    onStop = {},
                    isLoading = false
                )
            }
        }
    }
}

@Composable
fun ModernDashboardView(result: ScanResult, grouped: Map<String, List<Technology>>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 30.dp)
    ) {
        item {
            GlassOverviewCard(result)
            Spacer(Modifier.height(20.dp))
        }

        item {
            Text(
                ">> TECHNOLOGY_STACK_INVENTORY",
                color = Color(0xFF00FBFF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Adaptive Grid for Technologies
        val categoryChunks = grouped.keys.toList().chunked(2)
        items(categoryChunks) { pair ->
            Row(modifier = Modifier.fillMaxWidth()) {
                for (category in pair) {
                    Box(modifier = Modifier.weight(1f).padding(4.dp)) {
                        ExpandableGlassCategory(category, grouped[category] ?: emptyList())
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
            Text(
                ">> SECURITY_VULNERABILITY_AUDIT",
                color = Color(0xFFFF0055),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                    .padding(12.dp)
            ) {
                result.securityHeaders.forEach { header ->
                    NeonSecurityRow(header)
                }
            }
        }
    }
}

@Composable
fun CyberParticles() {
    val infiniteTransition = rememberInfiniteTransition()
    val particles = remember { List(15) { Random.nextFloat() to Random.nextFloat() } }
    
    val animValue by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing))
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEachIndexed { index, pos ->
            val x = (pos.first * size.width + animValue * 200 * (if(index % 2 == 0) 1 else -1)) % size.width
            val y = (pos.second * size.height + animValue * 150) % size.height
            
            drawCircle(
                color = if(index % 3 == 0) Color(0xFF00FBFF) else Color(0xFFFF00E5),
                radius = 2f,
                center = Offset(x, y),
                alpha = 0.2f
            )
            
            if (index < particles.size - 1) {
                val nextX = (particles[index+1].first * size.width + animValue * 200) % size.width
                val nextY = (particles[index+1].second * size.height + animValue * 150) % size.height
                if (Offset(x, y).minus(Offset(nextX, nextY)).getDistance() < 300f) {
                    drawLine(
                        color = Color.White,
                        start = Offset(x, y),
                        end = Offset(nextX, nextY),
                        strokeWidth = 0.2f,
                        alpha = 0.05f
                    )
                }
            }
        }
    }
}

@Composable
fun TargetScannerHexagon(isLoading: Boolean) {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if(isLoading) 2000 else 10000, easing = LinearEasing))
    )
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = if(isLoading) 1.1f else 1.02f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse)
    )

    Box(
        modifier = Modifier
            .size(360.dp)
            .graphicsLayer { 
                rotationZ = rotation
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = center
            val radius = size.minDimension / 2.2f
            
            // Draw Hexagon Frame
            val path = androidx.compose.ui.graphics.Path().apply {
                for (i in 0..5) {
                    val angle = (i * 60f) * (3.14159f / 180f)
                    val x = center.x + radius * kotlin.math.cos(angle)
                    val y = center.y + radius * kotlin.math.sin(angle)
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            
            drawPath(
                path = path,
                color = Color(0xFF00FBFF).copy(alpha = if(isLoading) 0.8f else 0.2f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
            
            // Draw Scanning Pulse
            if (isLoading) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF00FBFF).copy(alpha = 0.3f), Color.Transparent)),
                    radius = radius * 0.8f,
                    center = center
                )
            }
        }
    }
}

@Composable
fun MorphingBackground() {
    val infiniteTransition = rememberInfiniteTransition()
    
    val anim1X by infiniteTransition.animateFloat(
        initialValue = -200f, targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(25000, easing = LinearEasing), RepeatMode.Reverse)
    )
    val anim1Y by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Reverse)
    )
    
    val anim2X by infiniteTransition.animateFloat(
        initialValue = 800f, targetValue = -100f,
        animationSpec = infiniteRepeatable(tween(30000, easing = LinearEasing), RepeatMode.Reverse)
    )
    val anim2Y by infiniteTransition.animateFloat(
        initialValue = 1000f, targetValue = -200f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Reverse)
    )

    Canvas(modifier = Modifier.fillMaxSize().blur(100.dp)) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF00FBFF).copy(alpha = 0.35f), Color.Transparent)),
            radius = 600f,
            center = Offset(anim1X, anim1Y)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFF00E5).copy(alpha = 0.3f), Color.Transparent)),
            radius = 800f,
            center = Offset(anim2X, anim2Y)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF0044FF).copy(alpha = 0.25f), Color.Transparent)),
            radius = 500f,
            center = Offset(size.width / 2 + anim1X * 0.2f, size.height / 2 + anim2Y * 0.3f)
        )
    }
}

@Composable
fun HackerGridBackground() {
    Canvas(modifier = Modifier.fillMaxSize().alpha(0.12f)) {
        val gridSize = 32.dp.toPx()
        val color = Color(0xFF00FBFF)
        
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = color,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 0.5f
            )
            x += gridSize
        }
        
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = color,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.5f
            )
            y += gridSize
        }
    }
}

@Composable
fun NeonMorphicInput(
    value: String,
    onValueChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onStop: () -> Unit,
    isLoading: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition()
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFF00FBFF).copy(alpha = glowAlpha),
                        Color(0xFFFF00E5).copy(alpha = glowAlpha)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Dns, contentDescription = null, tint = Color(0xFF00FBFF).copy(alpha = 0.8f))
            Spacer(Modifier.width(16.dp))
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("INITIATE_TARGET_SCAN...", color = Color.White.copy(alpha = 0.2f), fontSize = 12.sp, letterSpacing = 2.sp) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF00FBFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White.copy(alpha = 0.7f)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onAnalyze() })
            )
            
            if (isLoading) {
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.clip(CircleShape).background(Color.Red.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Color.Red)
                }
            } else {
                IconButton(
                    onClick = onAnalyze,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF00FBFF).copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = "Scan", tint = Color(0xFF00FBFF))
                }
            }
        }
    }
}

@Composable
fun DeepScanResultView(result: ScanResult, grouped: Map<String, List<Technology>>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            GlassOverviewCard(result)
            Spacer(Modifier.height(24.dp))
        }
        
        grouped.forEach { (category, techs) ->
            item {
                ExpandableGlassCategory(category, techs)
                Spacer(Modifier.height(16.dp))
            }
        }
        
        item {
            Spacer(Modifier.height(24.dp))
            Text(
                ">> SECURITY_VULNERABILITY_AUDIT", 
                color = Color(0xFFFF0055), 
                fontSize = 10.sp, 
                fontWeight = FontWeight.Black, 
                letterSpacing = 2.sp,
                modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                result.securityHeaders.forEach { header ->
                    NeonSecurityRow(header)
                }
            }
        }
    }
}

@Composable
fun GlassOverviewCard(result: ScanResult) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.02f))
                )
            )
            .border(
                1.dp, 
                Brush.linearGradient(listOf(Color(0xFF00FBFF).copy(alpha = 0.4f), Color.Transparent)), 
                RoundedCornerShape(28.dp)
            )
            .padding(24.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Hub, contentDescription = null, tint = Color(0xFF00FBFF), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text("CORE_MANIFEST", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 3.sp)
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Green.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("ENCRYPTED", color = Color.Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp).alpha(0.1f), color = Color.White)
            
            InfoRow("IDENTITY", result.domain.uppercase(), Icons.Default.Language)
            val ipDisplay = if (result.ip != null && result.ip != result.domain) result.ip else "TRACE_FAILED"
            InfoRow("NODE_IP", ipDisplay, Icons.Default.Router)
            result.serverLocation?.let { InfoRow("GEO_ORIGIN", it.uppercase(), Icons.Default.Place) }
            
            if (result.dnsRecords.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text("NETWORK_QUERY_LOGS", color = Color(0xFF00FBFF).copy(alpha = 0.6f), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.2f))
                        .padding(8.dp)
                ) {
                    result.dnsRecords.forEach { (type, values) ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(
                                "$type".padEnd(4), 
                                color = Color(0xFF00FBFF).copy(alpha = 0.4f), 
                                fontSize = 9.sp, 
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                values.take(3).forEach { valStr ->
                                    val displayValue = if (valStr.length > 60) valStr.take(57) + "..." else valStr
                                    Text(
                                        displayValue, 
                                        color = Color.White.copy(alpha = 0.5f), 
                                        fontSize = 9.sp, 
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1
                                    )
                                }
                                if (values.size > 3) {
                                    Text("+ ${values.size - 3} MORE_ENTRIES", color = Color.White.copy(alpha = 0.2f), fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(12.dp))
        Text("$label:", color = Color.Cyan.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
        Text(value, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun ExpandableGlassCategory(category: String, techs: List<Technology>) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(
                1.dp, 
                if (expanded) Color(0xFF00FBFF).copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f), 
                RoundedCornerShape(24.dp)
            )
            .clickable { expanded = !expanded }
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ExpandMore, 
                    contentDescription = null, 
                    tint = Color(0xFF00FBFF),
                    modifier = Modifier.graphicsLayer { rotationZ = rotation }
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(category.uppercase(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Spacer(Modifier.weight(1f))
            Text("${techs.size}", color = Color.White.copy(alpha = 0.3f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 20.dp)) {
                techs.forEach { tech ->
                    TechDeepItem(tech)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun TechDeepItem(tech: Technology) {
    val statusColor = when(tech.riskLevel) {
        RiskLevel.CRITICAL -> Color(0xFFFF0000)
        RiskLevel.DANGEROUS -> Color(0xFFFF0055)
        RiskLevel.CAUTION -> Color.Yellow
        RiskLevel.LEGACY -> Color.Gray
        else -> Color(0xFF00FBFF)
    }
    
    var isHovered by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isHovered) 1.05f else 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(12.dp))
            .background(statusColor.copy(alpha = if(isHovered) 0.08f else 0.03f))
            .border(0.5.dp, statusColor.copy(alpha = if(isHovered) 0.4f else 0.15f), RoundedCornerShape(12.dp))
            .clickable { isHovered = !isHovered }
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(statusColor, CircleShape)
                    .then(if(isHovered) Modifier.border(2.dp, statusColor.copy(alpha = 0.5f), CircleShape) else Modifier)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tech.name.uppercase(), color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                if (isHovered && tech.description != null) {
                    Text(tech.description.uppercase(), color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, lineHeight = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
                if (tech.cveId != null) {
                    Text("EXPLOIT_ID: ${tech.cveId}", color = Color(0xFFFF0055).copy(alpha = 0.8f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                }
            }
            Text(tech.riskLevel.name, color = statusColor.copy(alpha = 0.5f), fontSize = 8.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun NeonSecurityRow(header: SecurityHeader) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(header.name, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(header.description, color = Color.White.copy(alpha = 0.2f), fontSize = 8.sp, lineHeight = 12.sp)
        }
        Spacer(Modifier.width(16.dp))
        Text(
            header.status.name, 
            color = when(header.status) {
                HeaderStatus.SECURE -> Color.Green
                HeaderStatus.WARNING -> Color.Yellow
                else -> Color(0xFFFF0055)
            },
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun NeuralLoadingView(phase: String, onStop: () -> Unit) {
    var progress by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while(progress < 99) {
            val increment = when {
                progress < 30 -> Random.nextInt(4, 12)
                progress < 70 -> Random.nextInt(1, 4)
                else -> Random.nextInt(1, 2)
            }
            progress = (progress + increment).coerceAtMost(99)
            delay(if (progress > 70) 500.milliseconds else 150.milliseconds)
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress / 100f },
                color = Color(0xFF00FBFF),
                strokeWidth = 2.dp,
                modifier = Modifier.size(120.dp),
                trackColor = Color.White.copy(alpha = 0.05f)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$progress%", color = Color(0xFF00FBFF), fontSize = 20.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                Text("BIT_SCAN", color = Color(0xFF00FBFF).copy(alpha = 0.4f), fontSize = 8.sp, letterSpacing = 2.sp)
            }
        }
        
        Spacer(Modifier.height(48.dp))
        Text(phase.uppercase(), color = Color.White, fontSize = 11.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        
        LinearProgressIndicator(
            modifier = Modifier.width(200.dp).height(2.dp).clip(CircleShape),
            color = Color(0xFFFF00E5),
            trackColor = Color.White.copy(alpha = 0.05f)
        )

        Spacer(Modifier.height(64.dp))
        Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier.border(1.dp, Color.Red.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text("ABORT_SEQUENCE", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        }
    }
}

@Composable
fun CoreErrorView(msg: String, onRetry: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(
            modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFFFF0055).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.GppBad, contentDescription = null, tint = Color(0xFFFF0055), modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(32.dp))
        Text("SYSTEM_ERROR_CODE_404", color = Color(0xFFFF0055), fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(12.dp))
        Text(msg.uppercase(), color = Color.White.copy(alpha = 0.4f), textAlign = TextAlign.Center, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 48.dp), fontFamily = FontFamily.Monospace)
        
        Spacer(Modifier.height(48.dp))
        
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier
                .border(1.dp, Color(0xFF00FBFF).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .height(50.dp)
                .padding(horizontal = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF00FBFF), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(12.dp))
                Text("REBOOT_SCANNER", color = Color(0xFF00FBFF), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
fun IdleSystemView() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.05f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse)
    )
    
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Radar, 
                contentDescription = null, 
                tint = Color(0xFF00FBFF).copy(alpha = alpha), 
                modifier = Modifier.size(100.dp)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "AWAITING_QUANTUM_LINK", 
                color = Color.White.copy(alpha = alpha), 
                fontWeight = FontWeight.Black, 
                fontSize = 14.sp, 
                letterSpacing = 8.sp
            )
        }
    }
}

@Composable
fun CyberAboutOverlay(onClose: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    val glow by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse)
    )

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        // Holographic Box Effect
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.7f)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A0A1F), Color(0xFF050510))
                    )
                )
                .border(
                    2.dp, 
                    Brush.verticalGradient(listOf(Color(0xFF00FBFF).copy(alpha = glow), Color.Transparent)), 
                    RoundedCornerShape(32.dp)
                )
                .padding(2.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF00FBFF), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("SYSTEM_MANIFEST_DECRYPTED", color = Color(0xFF00FBFF), fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red.copy(alpha = 0.5f))
                    }
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp).alpha(0.1f))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    item {
                        AboutSection("CORE_SPECIFICATIONS", "VERSION: 7.2.4-GOLD_EDITION\nKERNEL: COMPOSE_MULTI_XRAY_V9\nDECODING: NEURAL_RECOGNITION_ACTIVE")
                        AboutSection("OPERATIONAL_DETAILS", "Sourcing intelligence from decentralized proxy nodes. This forensic suite is designed for high-precision architecture mapping and vulnerability fingerprinting.")
                        AboutSection("SECURITY_NOTICE", "Authorized use only. All scans are routed through encrypted tunnels. Connection integrity is verified at every hop.")
                    }
                }

                Spacer(Modifier.height(24.dp))
                
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FBFF)),
                    modifier = Modifier.fillMaxWidth().height(56.dp).graphicsLayer { shadowElevation = 20f },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("EXIT_MANIFEST", color = Color.Black, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
            }
        }
    }
}

@Composable
fun AboutSection(title: String, content: String) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(title, color = Color(0xFFFF00E5).copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Text(content, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 18.sp)
        }
    }
}

@Composable
fun CyberTopBar(viewModel: AppViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { viewModel.toggleAbout(true) },
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color(0xFF00FBFF).copy(alpha = 0.2f), CircleShape)
        ) {
            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF00FBFF))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "COMPOSER_XRAY",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                letterSpacing = 4.sp
            )
            Text(
                "ULTIMATE_EDITION",
                color = Color(0xFF00FBFF),
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.alpha(0.6f)
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = Color.Cyan.copy(alpha = 0.4f))
        }
    }
}
