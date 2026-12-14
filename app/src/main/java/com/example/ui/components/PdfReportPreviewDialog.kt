package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.GeneratedPdfResult
import com.example.data.model.UgandaReportCardPdfGenerator
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.BorderLight
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PdfReportPreviewDialog(
  pdfResult: GeneratedPdfResult,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  var pageBitmaps by remember(pdfResult.file.absolutePath) { mutableStateOf<List<Bitmap>>(emptyList()) }

  LaunchedEffect(pdfResult.file.absolutePath) {
    pageBitmaps = withContext(Dispatchers.IO) {
      UgandaReportCardPdfGenerator.renderPdfPagesPreview(pdfResult.file, maxWidthPx = 880)
    }
  }

  val saveDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf")
  ) { destUri ->
    if (destUri != null) {
      val ok = UgandaReportCardPdfGenerator.copyPdfToUri(context, pdfResult.file, destUri)
      Toast.makeText(
        context,
        if (ok) "PDF Report Card saved: ${pdfResult.fileName}" else "Unable to save PDF file.",
        Toast.LENGTH_LONG
      ).show()
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .heightIn(max = 680.dp)
        .testTag("pdf_report_preview_dialog"),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Dialog Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(UgandaGreenDark)
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(UgandaGold.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = pdfResult.title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = pdfResult.summaryLine,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("button_close_pdf_preview")) {
            Icon(Icons.Default.Close, contentDescription = "Close Preview", tint = Color.White)
          }
        }

        // File Metadata Pill Bar
        val sizeKb = (pdfResult.file.length() / 1024L).coerceAtLeast(1L)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(UgandaGreenPrimary.copy(alpha = 0.08f))
            .padding(horizontal = 14.dp, vertical = 7.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = pdfResult.fileName,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = UgandaGreenDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${pdfResult.pageCount} pg • $sizeKb KB",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGoldDark
          )
        }

        HorizontalDivider(color = BorderLight)

        // Rendered PDF Pages Scroll Area
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(Color(0xFFE2E8F0))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          if (pageBitmaps.isEmpty()) {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = UgandaGreenPrimary, modifier = Modifier.size(44.dp))
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "Official Ugandan PDF Report Generated",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGreenDark
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "${pdfResult.studentCount} report card(s) ready in ${pdfResult.fileName}. Use Save, Print, Open, or Share below.",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                  )
                }
              }
            }
          } else {
            itemsIndexed(pageBitmaps) { index, bitmap ->
              Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderLight, RoundedCornerShape(8.dp)),
                  shape = RoundedCornerShape(8.dp),
                  colors = CardDefaults.cardColors(containerColor = Color.White),
                  elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                  Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "PDF Page ${index + 1}",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                      .fillMaxWidth()
                      .aspectRatio(595f / 842f)
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Page ${index + 1} of ${pdfResult.pageCount}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF475569),
                  modifier = Modifier.align(Alignment.CenterHorizontally)
                )
              }
            }
            if (pdfResult.pageCount > pageBitmaps.size) {
              item {
                Text(
                  text = "Showing first ${pageBitmaps.size} pages in preview (${pdfResult.pageCount} total pages in PDF file).",
                  fontSize = 10.sp,
                  color = Color(0xFF475569),
                  modifier = Modifier.padding(vertical = 4.dp)
                )
              }
            }
          }
        }

        HorizontalDivider(color = BorderLight)

        // Zero-Permission Export Action Footer
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { saveDocumentLauncher.launch(pdfResult.fileName) },
              modifier = Modifier
                .weight(1f)
                .testTag("button_save_pdf_file"),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Save PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = {
                UgandaReportCardPdfGenerator.printPdfDocument(context, pdfResult.file, pdfResult.fileName)
              },
              modifier = Modifier
                .weight(1f)
                .testTag("button_print_pdf_file"),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Print", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = {
                try {
                  val uri = UgandaReportCardPdfGenerator.getShareableUri(context, pdfResult.file)
                  val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                  }
                  context.startActivity(Intent.createChooser(viewIntent, "Open Official Report Card PDF"))
                } catch (_: Exception) {
                  Toast.makeText(context, "No external PDF viewer app found. Use Print or Save PDF.", Toast.LENGTH_LONG).show()
                }
              },
              modifier = Modifier
                .weight(1f)
                .testTag("button_open_pdf_file"),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.OpenInNew, contentDescription = null, tint = AcademicNavy, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Open PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AcademicNavy)
            }

            Button(
              onClick = {
                try {
                  val uri = UgandaReportCardPdfGenerator.getShareableUri(context, pdfResult.file)
                  val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, pdfResult.title)
                    putExtra(Intent.EXTRA_TEXT, "${pdfResult.title} (${pdfResult.summaryLine})")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                  }
                  context.startActivity(Intent.createChooser(shareIntent, "Share Official Report Card PDF"))
                } catch (_: Exception) {
                  Toast.makeText(context, "Unable to open share chooser.", Toast.LENGTH_SHORT).show()
                }
              },
              modifier = Modifier
                .weight(1f)
                .testTag("button_share_pdf_file"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Share PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
