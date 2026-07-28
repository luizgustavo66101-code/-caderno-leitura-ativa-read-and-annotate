package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.BookEntity
import com.example.data.util.PdfUtils
import com.example.ui.ReaderTool
import com.example.ui.ReaderViewMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PdfReaderScreen(
    book: BookEntity,
    currentPage: Int,
    zoomScale: Float,
    viewMode: ReaderViewMode,
    activeTool: ReaderTool,
    onPageChange: (Int) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onToggleViewMode: () -> Unit,
    onSelectTool: (ReaderTool) -> Unit,
    onExtractQuote: () -> Unit,
    onCloseReader: () -> Unit,
    // Annotation Form parameters
    chapter: String,
    onChapterChange: (String) -> Unit,
    directQuote: String,
    onDirectQuoteChange: (String) -> Unit,
    summary: String,
    onSummaryChange: (String) -> Unit,
    practicalApplication: String,
    onPracticalApplicationChange: (String) -> Unit,
    isApplied: Boolean,
    onToggleIsApplied: () -> Unit,
    selectedTags: Set<String>,
    onToggleTag: (String) -> Unit,
    onAddCustomTag: (String) -> Unit,
    onSaveNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pdfBitmap by remember(book.filePath, currentPage, zoomScale) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(book.filePath, currentPage, zoomScale) {
        pdfBitmap = PdfUtils.renderPage(book.filePath, currentPage - 1, zoomScale)
    }

    // Toggle between side-by-side or tabbed view on mobile
    var activeSubPanelTab by remember { mutableStateOf(0) } // 0 = Leitor PDF, 1 = Form Fichamento

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Top Toolbar Controls Header
        ReaderTopControlBar(
            bookTitle = book.title,
            currentPage = currentPage,
            totalPages = book.pageCount,
            zoomScale = zoomScale,
            viewMode = viewMode,
            activeTool = activeTool,
            onClose = onCloseReader,
            onToggleViewMode = onToggleViewMode,
            onZoomIn = onZoomIn,
            onZoomOut = onZoomOut,
            onResetZoom = onResetZoom,
            onPreviousPage = { if (currentPage > 1) onPageChange(currentPage - 1) },
            onNextPage = { if (currentPage < book.pageCount) onPageChange(currentPage + 1) },
            onSelectTool = onSelectTool
        )

        // Sub-navigation bar on phones to switch view or show both
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabRow(
                    selectedTabIndex = activeSubPanelTab,
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent
                ) {
                    Tab(
                        selected = activeSubPanelTab == 0,
                        onClick = { activeSubPanelTab = 0 },
                        modifier = Modifier.testTag("tab_reader_pdf")
                    ) {
                        Text(
                            text = "📄 Visualizador PDF (Pág $currentPage/$book.pageCount)",
                            modifier = Modifier.padding(vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Tab(
                        selected = activeSubPanelTab == 1,
                        onClick = { activeSubPanelTab = 1 },
                        modifier = Modifier.testTag("tab_reader_form")
                    ) {
                        Text(
                            text = "📝 Leitura Ativa / Fichamento",
                            modifier = Modifier.padding(vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Main Reader Content Container
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (activeSubPanelTab == 0) {
                // PDF Document View Canvas / Native Rendering Mode
                PdfCanvasViewer(
                    bitmap = pdfBitmap,
                    bookTitle = book.title,
                    currentPage = currentPage,
                    totalPages = book.pageCount,
                    viewMode = viewMode,
                    activeTool = activeTool,
                    zoomScale = zoomScale,
                    onExtractQuote = {
                        onExtractQuote()
                        activeSubPanelTab = 1 // Switch to form so user sees quote!
                    },
                    onPreviousPage = { if (currentPage > 1) onPageChange(currentPage - 1) },
                    onNextPage = { if (currentPage < book.pageCount) onPageChange(currentPage + 1) }
                )
            } else {
                // Annotation Panel / Form "Fichamento e Leitura Ativa"
                ActiveReadingFormPanel(
                    bookTitle = book.title,
                    chapter = chapter,
                    onChapterChange = onChapterChange,
                    pageNumber = currentPage,
                    directQuote = directQuote,
                    onDirectQuoteChange = onDirectQuoteChange,
                    summary = summary,
                    onSummaryChange = onSummaryChange,
                    practicalApplication = practicalApplication,
                    onPracticalApplicationChange = onPracticalApplicationChange,
                    isApplied = isApplied,
                    onToggleIsApplied = onToggleIsApplied,
                    selectedTags = selectedTags,
                    onToggleTag = onToggleTag,
                    onAddCustomTag = onAddCustomTag,
                    onExtractQuoteFromPage = onExtractQuote,
                    onSaveNote = onSaveNote
                )
            }
        }
    }
}

@Composable
private fun ReaderTopControlBar(
    bookTitle: String,
    currentPage: Int,
    totalPages: Int,
    zoomScale: Float,
    viewMode: ReaderViewMode,
    activeTool: ReaderTool,
    onClose: () -> Unit,
    onToggleViewMode: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onSelectTool: (ReaderTool) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            // Row 1: Back + Title + View Mode Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("reader_back_button")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                }

                Text(
                    text = bookTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // View Mode Toggle (Canvas / Nativo)
                Surface(
                    onClick = onToggleViewMode,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(end = 4.dp).testTag("toggle_view_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (viewMode == ReaderViewMode.CANVAS) "Modo Canvas" else "Modo Nativo",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Row 2: Zoom Controls + Page Navigator + Annotation Tools
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Zoom Controls Group
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onZoomOut,
                            modifier = Modifier.size(32.dp).testTag("zoom_out_button")
                        ) {
                            Icon(imageVector = Icons.Default.ZoomOut, contentDescription = "Diminuir Zoom", modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "${(zoomScale * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = onZoomIn,
                            modifier = Modifier.size(32.dp).testTag("zoom_in_button")
                        ) {
                            Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Aumentar Zoom", modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = onResetZoom,
                            modifier = Modifier.size(32.dp).testTag("zoom_reset_button")
                        ) {
                            Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset Zoom", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Page Navigation Group
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPreviousPage,
                            enabled = currentPage > 1,
                            modifier = Modifier.size(32.dp).testTag("prev_page_button")
                        ) {
                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Anterior", modifier = Modifier.size(18.dp))
                        }

                        Text(
                            text = "Pág $currentPage de $totalPages",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        IconButton(
                            onClick = onNextPage,
                            enabled = currentPage < totalPages,
                            modifier = Modifier.size(32.dp).testTag("next_page_button")
                        ) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Próxima", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Active Tools: Highlight & Extract Quote
                FilterChip(
                    selected = activeTool == ReaderTool.HIGHLIGHT,
                    onClick = { onSelectTool(ReaderTool.HIGHLIGHT) },
                    label = { Text("Destaque", fontSize = 11.sp) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Highlight, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier.testTag("tool_highlight")
                )

                FilterChip(
                    selected = activeTool == ReaderTool.EXTRACT_QUOTE,
                    onClick = { onSelectTool(ReaderTool.EXTRACT_QUOTE) },
                    label = { Text("Copiar Citação", fontSize = 11.sp) },
                    leadingIcon = { Icon(imageVector = Icons.Default.FormatQuote, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier.testTag("tool_extract_quote")
                )
            }
        }
    }
}

@Composable
private fun PdfCanvasViewer(
    bitmap: Bitmap?,
    bookTitle: String,
    currentPage: Int,
    totalPages: Int,
    viewMode: ReaderViewMode,
    activeTool: ReaderTool,
    zoomScale: Float,
    onExtractQuote: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Dark PDF reading canvas background
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.8f, 3.0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Rendered PDF Page Card
                Card(
                    modifier = Modifier
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale
                        )
                        .testTag("pdf_rendered_page"),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Página $currentPage de $bookTitle",
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Fit
                        )

                        // If Highlight or Extract Quote active, overlay visual prompt
                        if (activeTool == ReaderTool.HIGHLIGHT) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .align(Alignment.Center)
                                    .background(Color(0x66FDE047)) // Yellow highlight overlay
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Page Navigation Bar Floating Overlay
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    tonalElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(onClick = onPreviousPage, enabled = currentPage > 1) {
                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Página Anterior")
                        }

                        Text(
                            text = "Página $currentPage de $totalPages",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(onClick = onNextPage, enabled = currentPage < totalPages) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Próxima Página")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onExtractQuote,
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("extract_quote_button_overlay")
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar Citação", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Render Loading or Fallback
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Carregando página $currentPage...",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveReadingFormPanel(
    bookTitle: String,
    chapter: String,
    onChapterChange: (String) -> Unit,
    pageNumber: Int,
    directQuote: String,
    onDirectQuoteChange: (String) -> Unit,
    summary: String,
    onSummaryChange: (String) -> Unit,
    practicalApplication: String,
    onPracticalApplicationChange: (String) -> Unit,
    isApplied: Boolean,
    onToggleIsApplied: () -> Unit,
    selectedTags: Set<String>,
    onToggleTag: (String) -> Unit,
    onAddCustomTag: (String) -> Unit,
    onExtractQuoteFromPage: () -> Unit,
    onSaveNote: () -> Unit
) {
    var customTagInput by remember { mutableStateOf("") }

    val popularTags = listOf(
        "#filosofia", "#produtividade", "#habitos",
        "#foco", "#gestao", "#lideranca",
        "#desenvolvimento", "#leitura_ativa"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Title Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.NoteAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Fichamento / Leitura Ativa",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Anote citações, ideias principais e aplicações práticas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 1. FIELD: Livro / Capítulo / Página
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📚 Livro / Capítulo / Página",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Livro: $bookTitle",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = chapter,
                        onValueChange = onChapterChange,
                        label = { Text("Capítulo / Seção") },
                        modifier = Modifier.weight(1f).testTag("input_chapter"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(
                            text = "Pág. $pageNumber",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 2. FIELD: Citação Direta (Com extração automática)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💬 Citação Direta (Trecho do PDF)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Button(
                        onClick = onExtractQuoteFromPage,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("extract_quote_form_button")
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copiar da Pág $pageNumber", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = directQuote,
                    onValueChange = onDirectQuoteChange,
                    placeholder = { Text("Cole ou selecione uma citação direta importante do texto...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("input_direct_quote"),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // 3. FIELD: Resumo ("O que entendi")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "💡 Resumo ('O que entendi')",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = summary,
                    onValueChange = onSummaryChange,
                    placeholder = { Text("Explique com suas próprias palavras qual é a ideia central do autor...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("input_summary"),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // 4. FIELD: Aplicação Prática na Vida Real (com Checkbox)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "⚡ Aplicação Prática na Vida Real",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = practicalApplication,
                    onValueChange = onPracticalApplicationChange,
                    placeholder = { Text("Como você vai aplicar isso no seu dia a dia profissional ou pessoal?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .testTag("input_practical_application"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleIsApplied)
                        .padding(4.dp)
                ) {
                    Checkbox(
                        checked = isApplied,
                        onCheckedChange = { onToggleIsApplied() },
                        modifier = Modifier.testTag("checkbox_applied")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isApplied) "✓ Já coloquei em prática!" else "⏳ Ação pendente de aplicação",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isApplied) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isApplied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 5. FIELD: Tags
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🏷️ Tags (#)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Popular Tags Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    popularTags.forEach { tag ->
                        val isSelected = selectedTags.contains(tag)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onToggleTag(tag) },
                            label = { Text(tag, fontSize = 11.sp) },
                            leadingIcon = if (isSelected) {
                                { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                            } else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom Tag Input Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customTagInput,
                        onValueChange = { customTagInput = it },
                        placeholder = { Text("Nova tag (ex: #meta)") },
                        modifier = Modifier.weight(1f).testTag("input_custom_tag"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (customTagInput.isNotBlank()) {
                                onAddCustomTag(customTagInput)
                                customTagInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_custom_tag_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Adicionar Tag")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Save Note Button
        Button(
            onClick = onSaveNote,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_note_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "💾 Salvar Nota de Leitura no Caderno",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
