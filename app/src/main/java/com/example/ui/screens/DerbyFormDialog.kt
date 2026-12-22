package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CommunityDerby
import com.example.data.GameMode
import com.example.data.PlatformType
import com.example.data.RegionCode
import com.example.ui.AiCheckUiState
import com.example.ui.BitmapUtils
import com.example.ui.components.AiCheckStatusCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DerbyFormSheet(
    existingDerby: CommunityDerby?,
    aiState: AiCheckUiState,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onResetAiState: () -> Unit,
    onSave: (
        guildName: String,
        title: String,
        prizeLabel: String,
        prizeValueCents: Long,
        entryFeeLabel: String,
        mode: GameMode,
        region: RegionCode,
        scheduleDate: String,
        scheduleTime: String,
        platform: PlatformType,
        registrationUrl: String,
        description: String,
        proofBitmap: Bitmap?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var guildName by remember(existingDerby) { mutableStateOf(existingDerby?.guildName ?: "") }
    var title by remember(existingDerby) { mutableStateOf(existingDerby?.title ?: "") }
    var prizeLabel by remember(existingDerby) { mutableStateOf(existingDerby?.prizeLabel ?: "") }
    var prizeReaisInput by remember(existingDerby) {
        mutableStateOf(
            if (existingDerby != null && existingDerby.prizeValueCents > 0L) {
                (existingDerby.prizeValueCents / 100L).toString()
            } else ""
        )
    }
    var entryFeeLabel by remember(existingDerby) { mutableStateOf(existingDerby?.entryFeeLabel ?: "Grátis") }
    var mode by remember(existingDerby) { mutableStateOf(existingDerby?.modeEnum() ?: GameMode.DERBY) }
    var region by remember(existingDerby) { mutableStateOf(existingDerby?.regionEnum() ?: RegionCode.BR) }
    var scheduleDate by remember(existingDerby) { mutableStateOf(existingDerby?.scheduleDate ?: "28/12/2026") }
    var scheduleTime by remember(existingDerby) { mutableStateOf(existingDerby?.scheduleTime ?: "20:00") }
    var platform by remember(existingDerby) { mutableStateOf(existingDerby?.platformEnum() ?: PlatformType.DISCORD) }
    var registrationUrl by remember(existingDerby) { mutableStateOf(existingDerby?.registrationUrl ?: "https://") }
    var description by remember(existingDerby) { mutableStateOf(existingDerby?.description ?: "") }
    var proofBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                proofBitmap = BitmapUtils.decodeScaledBitmap(context, uri)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ArenaSurface,
        contentColor = TextPrimary
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (existingDerby == null) "DIVULGAR SEU DERBY" else "EDITAR DERBY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldPrize
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = TextSecondary
                    )
                }
            }

            Text(
                text = "Nossa IA verifica sinais positivos e de golpe antes de publicar. Anexe prints de pagamentos anteriores para reforçar a confiança!",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (aiState !is AiCheckUiState.Idle) {
                AiCheckStatusCard(state = aiState)
            }

            OutlinedTextField(
                value = guildName,
                onValueChange = { guildName = it; validationError = null; onResetAiState() },
                label = { Text("Nome da Guilda") },
                placeholder = { Text("Ex: Tropa do Fogo") },
                singleLine = true,
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("derby_guild_input")
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validationError = null; onResetAiState() },
                label = { Text("Nome do Derby / Torneio") },
                placeholder = { Text("Ex: Derby Semanal 4v4") },
                singleLine = true,
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("derby_title_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = prizeLabel,
                    onValueChange = { prizeLabel = it; validationError = null },
                    label = { Text("Prêmio (texto)") },
                    placeholder = { Text("R$ 300 PIX") },
                    singleLine = true,
                    colors = formFieldColors(),
                    modifier = Modifier.weight(1.2f).testTag("derby_prize_label_input")
                )
                OutlinedTextField(
                    value = prizeReaisInput,
                    onValueChange = { raw ->
                        prizeReaisInput = raw.filter { it.isDigit() }.take(6)
                        validationError = null
                    },
                    label = { Text("Valor (R$)") },
                    placeholder = { Text("300") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = formFieldColors(),
                    modifier = Modifier.weight(0.8f).testTag("derby_prize_value_input")
                )
            }

            OutlinedTextField(
                value = entryFeeLabel,
                onValueChange = { entryFeeLabel = it; validationError = null },
                label = { Text("Inscrição") },
                placeholder = { Text("Grátis ou R$ 5 / Squad") },
                singleLine = true,
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("derby_fee_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = scheduleDate,
                    onValueChange = { scheduleDate = it; validationError = null },
                    label = { Text("Data") },
                    placeholder = { Text("28/12/2026") },
                    singleLine = true,
                    colors = formFieldColors(),
                    modifier = Modifier.weight(1f).testTag("derby_date_input")
                )
                OutlinedTextField(
                    value = scheduleTime,
                    onValueChange = { scheduleTime = it; validationError = null },
                    label = { Text("Horário") },
                    placeholder = { Text("20:00") },
                    singleLine = true,
                    colors = formFieldColors(),
                    modifier = Modifier.weight(1f).testTag("derby_time_input")
                )
            }

            Text("Modalidade", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GameMode.entries) { option ->
                    val selected = mode == option
                    FilterChip(
                        selected = selected,
                        onClick = { mode = option },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FireOrange,
                            selectedLabelColor = TextPrimary,
                            containerColor = ArenaSurfaceHigh,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ArenaBorder,
                            selectedBorderColor = FireOrange
                        )
                    )
                }
            }

            Text("Região", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RegionCode.entries) { option ->
                    val selected = region == option
                    FilterChip(
                        selected = selected,
                        onClick = { region = option },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InfoCyan,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ArenaSurfaceHigh,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ArenaBorder,
                            selectedBorderColor = InfoCyan
                        )
                    )
                }
            }

            Text("Plataforma de inscrição", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PlatformType.entries) { option ->
                    val selected = platform == option
                    FilterChip(
                        selected = selected,
                        onClick = { platform = option },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrize,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ArenaSurfaceHigh,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ArenaBorder,
                            selectedBorderColor = GoldPrize
                        )
                    )
                }
            }

            OutlinedTextField(
                value = registrationUrl,
                onValueChange = { registrationUrl = it; validationError = null },
                label = { Text("Link oficial de inscrição (HTTPS)") },
                placeholder = { Text("https://discord.gg/suaguilda") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("derby_url_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 400) description = it },
                label = { Text("Histórico, regras e prova de pagamento") },
                placeholder = { Text("Ex: 5 edições já pagas via PIX, mobile apenas, nunca pedimos senha.") },
                minLines = 2,
                maxLines = 4,
                colors = formFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("derby_desc_input")
            )

            // Optional proof screenshot via Photo Picker
            val activeBitmap = proofBitmap
            if (activeBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ArenaSurfaceHigh)
                ) {
                    Image(
                        bitmap = activeBitmap.asImageBitmap(),
                        contentDescription = "Print de prova de pagamento anterior",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { proofBitmap = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(ArenaSurface.copy(alpha = 0.8f), RoundedCornerShape(50))
                    ) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.cd_close_dialog), tint = AlertCrimson)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, InfoCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, tint = InfoCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Anexar print de pagamento antigo (opcional)", color = InfoCyan, style = MaterialTheme.typography.labelMedium)
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = AlertCrimson
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    val trimmedUrl = registrationUrl.trim()
                    val cents = (prizeReaisInput.toLongOrNull() ?: 0L) * 100L
                    when {
                        guildName.trim().length < 2 -> validationError = "Informe o nome da guilda (mín. 2 letras)."
                        title.trim().length < 4 -> validationError = "Informe o nome do derby (mín. 4 letras)."
                        prizeLabel.trim().length < 2 -> validationError = "Informe o prêmio (ex: R$ 200 PIX)."
                        scheduleDate.trim().length < 4 -> validationError = "Informe a data do evento."
                        scheduleTime.trim().length < 3 -> validationError = "Informe o horário do evento."
                        !trimmedUrl.startsWith("https://") || trimmedUrl.length < 10 || trimmedUrl.any { it.isWhitespace() } ->
                            validationError = "Informe um link válido começando com https://"
                        else -> onSave(
                            guildName,
                            title,
                            prizeLabel,
                            cents,
                            entryFeeLabel.ifBlank { "Grátis" },
                            mode,
                            region,
                            scheduleDate,
                            scheduleTime,
                            platform,
                            trimmedUrl,
                            description,
                            proofBitmap
                        )
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_derby_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = TextPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (existingDerby == null) "VERIFICAR COM IA E PUBLICAR" else "REAVALIAR E SALVAR",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FireOrange,
    unfocusedBorderColor = ArenaBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = FireOrange,
    unfocusedLabelColor = TextSecondary
)
