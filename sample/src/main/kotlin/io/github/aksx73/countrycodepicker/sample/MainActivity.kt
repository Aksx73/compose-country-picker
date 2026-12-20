package io.github.aksx73.countrycodepicker.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aksx73.countrycodepicker.compose.CountryCodePickerBottomSheet
import io.github.aksx73.countrycodepicker.compose.CountryPickerDefaults
import io.github.aksx73.countrycodepicker.core.CountryCodeUtil
import io.github.aksx73.countrycodepicker.sample.ui.theme.SampleTheme
import io.github.aksx73.countrycodepicker.sample.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
            var dynamicColor by rememberSaveable { mutableStateOf(true) }

            SampleTheme(
                themeMode = themeMode,
                dynamicColor = dynamicColor,
            ) {
                CountryPickerDemoScreen(
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = { dynamicColor = it },
                )
            }
        }
    }
}

private enum class PickerStyle(val label: String) {
    EXPRESSIVE("Expressive"),
    CUSTOM("Custom Slot"),
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun CountryPickerDemoScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val initialCountry = remember(context) {
        CountryCodeUtil.detectDeviceCountry(context)
    }

    var selectedIso by rememberSaveable { mutableStateOf(initialCountry.nameCode) }
    var phoneInput by rememberSaveable { mutableStateOf("") }
    var stripLeadingZero by rememberSaveable { mutableStateOf(true) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    var pickerStyle by rememberSaveable { mutableStateOf(PickerStyle.EXPRESSIVE) }

    val selectedCountry = remember(selectedIso) {
        CountryCodeUtil.findCountryByIso(selectedIso) ?: initialCountry
    }
    val allowedRange = remember(selectedCountry) {
        CountryCodeUtil.getAllowedLengthRange(
            phoneCode = selectedCountry.phoneCode,
            countryIso = selectedCountry.nameCode,
        )
    }
    val e164Output = remember(selectedCountry, phoneInput, stripLeadingZero) {
        CountryCodeUtil.formatFullPhoneWithPlus(
            phoneCode = selectedCountry.phoneCode,
            nationalNumber = phoneInput,
            stripLeadingZero = stripLeadingZero,
        )
    }
    val isValid = remember(selectedCountry, phoneInput, stripLeadingZero) {
        CountryCodeUtil.isValidPhoneNumber(
            phoneCode = selectedCountry.phoneCode,
            nationalNumber = phoneInput,
            countryIso = selectedCountry.nameCode,
            stripLeadingZero = stripLeadingZero,
        )
    }
    val statusContainerColor by animateColorAsState(
        targetValue = when {
            phoneInput.isBlank() -> MaterialTheme.colorScheme.surfaceContainerHigh
            isValid -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.errorContainer
        },
        label = "statusColor",
    )
    val statusContentColor by animateColorAsState(
        targetValue = when {
            phoneInput.isBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
            isValid -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onErrorContainer
        },
        label = "statusContentColor",
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Country Code Picker",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Expressive Phone Input Card
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Phone number",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = "Auto-detected: ${initialCountry.displayBadge} ${initialCountry.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { showSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(text = selectedCountry.flagEmoji, fontSize = 18.sp)
                                Text(
                                    text = "+${selectedCountry.phoneCode}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                )
                                Text(
                                    text = "▾",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            placeholder = { Text("Enter number") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Live validation pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusContainerColor,
                        contentColor = statusContentColor,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val lengthLabel = if (allowedRange.first == allowedRange.last) {
                                "${allowedRange.first} digits"
                            } else {
                                "${allowedRange.first}–${allowedRange.last} digits"
                            }
                            Text(
                                text = when {
                                    phoneInput.isBlank() -> "Expected length for ${selectedCountry.name}: $lengthLabel"
                                    isValid -> "Valid ${selectedCountry.name} number"
                                    else -> "Invalid number (expected $lengthLabel)"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                            Text(
                                text = if (e164Output.isBlank()) "E.164: —" else "E.164: $e164Output",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            )
                        }
                    }

                    Button(
                        onClick = { showSheet = true },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Open Country Picker")
                    }
                }
            }

            // Quick E.164 Parsing Samples Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Try E.164 samples",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    val samples = remember {
                        listOf(
                            "+919876543210",
                            "+14155552671",
                            "+447911123456",
                            "+971501234567",
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        samples.forEach { sample ->
                            AssistChip(
                                onClick = {
                                    val parsed = CountryCodeUtil.parsePhoneComponents(sample)
                                    selectedIso = parsed.nameCode
                                    phoneInput = parsed.nationalNumber
                                },
                                label = { Text(sample) },
                                shape = CircleShape,
                            )
                        }
                    }
                }
            }

            // Expressive Controls Card (Picker Style & Theme)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Appearance & behavior",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )

                    // Expressive Connected ToggleButton Group for Picker Style
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    ) {
                        val styles = PickerStyle.entries
                        styles.forEachIndexed { index, style ->
                            ToggleButton(
                                checked = pickerStyle == style,
                                onCheckedChange = { pickerStyle = style },
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    styles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { role = Role.RadioButton },
                            ) {
                                Text(style.label)
                            }
                        }
                    }

                    // Expressive Connected ToggleButton Group for Theme Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    ) {
                        val modes = ThemeMode.entries
                        modes.forEachIndexed { index, mode ->
                            ToggleButton(
                                checked = themeMode == mode,
                                onCheckedChange = { onThemeModeChange(mode) },
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { role = Role.RadioButton },
                            ) {
                                Text(mode.label)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = dynamicColor,
                            onClick = { onDynamicColorChange(!dynamicColor) },
                            label = { Text("Dynamic color") },
                            shape = CircleShape,
                        )
                        FilterChip(
                            selected = stripLeadingZero,
                            onClick = { stripLeadingZero = !stripLeadingZero },
                            label = { Text("Strip leading 0") },
                            shape = CircleShape,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSheet) {
        if (pickerStyle == PickerStyle.EXPRESSIVE) {
            CountryCodePickerBottomSheet(
                selectedCountryCode = selectedIso,
                onSelect = { option ->
                    selectedIso = option.nameCode
                    showSheet = false
                },
                onDismiss = { showSheet = false },
            )
        } else {
            val customColors = CountryPickerDefaults.colors(
                sheetContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                selectedRowContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                selectedCountryNameColor = MaterialTheme.colorScheme.onTertiaryContainer,
                selectedDialCodeColor = MaterialTheme.colorScheme.onTertiaryContainer,
                unselectedRowContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            )
            CountryCodePickerBottomSheet(
                selectedCountryCode = selectedIso,
                title = "Choose dialing code",
                colors = customColors,
                preferredCountryCodes = listOf("US", "GB", "IN", "DE", "JP"),
                onSelect = { option ->
                    selectedIso = option.nameCode
                    showSheet = false
                },
                onDismiss = { showSheet = false },
                itemContent = { option, isSelected, onClick ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSelected) {
                                    customColors.selectedRowContainerColor
                                } else {
                                    customColors.unselectedRowContainerColor
                                },
                            )
                            .clickable(onClick = onClick)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = option.flagEmoji, fontSize = 18.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) {
                                    customColors.selectedCountryNameColor
                                } else {
                                    customColors.countryNameColor
                                },
                            )
                            Text(
                                text = "ISO: ${option.nameCode} • ${option.minLength}–${option.maxLength} digits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                        ) {
                            Text(
                                text = "+${option.phoneCode}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onTertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CountryPickerDemoPreview() {
    SampleTheme {
        CountryPickerDemoScreen(
            themeMode = ThemeMode.LIGHT,
            onThemeModeChange = {},
            dynamicColor = false,
            onDynamicColorChange = {},
        )
    }
}
