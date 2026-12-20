package io.github.aksx73.countrycodepicker.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aksx73.countrycodepicker.core.CountryCodeUtil
import io.github.aksx73.countrycodepicker.core.CountryCodeUtil.CountryCodeOption
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Color tokens used by [CountryCodePickerBottomSheet].
 *
 * Construct instances via [CountryPickerDefaults.colors] to inherit Material 3 Expressive surface
 * and contrast defaults while overriding only the tokens you need.
 */
@Immutable
public data class CountryPickerColors(
    val sheetContainerColor: Color,
    val sheetContentColor: Color,
    val titleColor: Color,
    val countryNameColor: Color,
    val selectedCountryNameColor: Color,
    val dialCodeColor: Color,
    val selectedDialCodeColor: Color,
    val selectedRowContainerColor: Color,
    val unselectedRowContainerColor: Color,
    val dividerColor: Color,
    val emptyStateColor: Color,
    val searchContainerColor: Color = Color.Unspecified,
)

/**
 * Default values, labels, and color factories for [CountryCodePickerBottomSheet].
 */
public object CountryPickerDefaults {
    /** Default modal bottom sheet title. */
    public const val DEFAULT_TITLE: String = "Select country"

    /** Default placeholder shown in the country search field. */
    public const val DEFAULT_SEARCH_HINT: String = "Search by name or code"

    /** Default message displayed when no countries match the active query. */
    public const val DEFAULT_EMPTY_STATE_TEXT: String = "No matching countries found"

    /** Default accessibility description for the search clear button. */
    public const val DEFAULT_CLEAR_SEARCH_CONTENT_DESCRIPTION: String = "Clear search"

    /** Default accessibility description for the sheet close button. */
    public const val DEFAULT_CLOSE_CONTENT_DESCRIPTION: String = "Close"

    /** Default heading shown above the preferred countries group. */
    public const val DEFAULT_PREFERRED_SECTION_TITLE: String = "Popular"

    /** Default heading shown above the full countries group when preferred countries are visible. */
    public const val DEFAULT_ALL_SECTION_TITLE: String = "All countries"

    /** Default divider thickness in dp between the preferred and full country groups. */
    public const val DEFAULT_DIVIDER_THICKNESS: Int = 1

    /** Default height in dp of the vertical fading edge at the top of the scrolled country list. */
    public const val DEFAULT_TOP_FADE_EDGE_HEIGHT: Int = 16

    /** Compose semantics test tag applied to the search input field. */
    public const val TEST_TAG_SEARCH_INPUT: String = "ccp_search_input"

    /** Compose semantics test tag applied to the scrollable country list. */
    public const val TEST_TAG_COUNTRY_LIST: String = "ccp_country_list"

    /** Compose semantics test tag applied to the sheet close button. */
    public const val TEST_TAG_CLOSE_BUTTON: String = "ccp_close_button"

    /**
     * Creates a [CountryPickerColors] instance using Material 3 Expressive tonal surface tokens.
     */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    public fun colors(
        sheetContainerColor: Color = BottomSheetDefaults.ContainerColor,
        sheetContentColor: Color = contentColorFor(sheetContainerColor),
        titleColor: Color = MaterialTheme.colorScheme.onSurface,
        countryNameColor: Color = MaterialTheme.colorScheme.onSurface,
        selectedCountryNameColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
        dialCodeColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedDialCodeColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedRowContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        unselectedRowContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        dividerColor: Color = MaterialTheme.colorScheme.outlineVariant,
        emptyStateColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        searchContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ): CountryPickerColors = CountryPickerColors(
        sheetContainerColor = sheetContainerColor,
        sheetContentColor = sheetContentColor,
        titleColor = titleColor,
        countryNameColor = countryNameColor,
        selectedCountryNameColor = selectedCountryNameColor,
        dialCodeColor = dialCodeColor,
        selectedDialCodeColor = selectedDialCodeColor,
        selectedRowContainerColor = selectedRowContainerColor,
        unselectedRowContainerColor = unselectedRowContainerColor,
        dividerColor = dividerColor,
        emptyStateColor = emptyStateColor,
        searchContainerColor = searchContainerColor,
    )
}

/**
 * Material 3 Expressive modal bottom-sheet country code picker powered by [CountryCodeUtil].
 *
 * Uses native Material 3 1.5.0 [SegmentedListItem] containers for grouped popular and full
 * country lists, pill-shaped search input, tonal surface hierarchy, and inline vector icons with
 * zero dependency on Android XML `R.*` resources or `material-icons-core`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CountryCodePickerBottomSheet(
    onSelect: (CountryCodeOption) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    selectedCountryCode: String? = null,
    countries: List<CountryCodeOption> = CountryCodeUtil.allCountries,
    allowedCountryCodes: Collection<String>? = null,
    excludedCountryCodes: Collection<String> = emptySet(),
    preferredCountryCodes: List<String> = CountryCodeUtil.DEFAULT_PREFERRED_COUNTRY_CODES,
    title: String = CountryPickerDefaults.DEFAULT_TITLE,
    searchHint: String = CountryPickerDefaults.DEFAULT_SEARCH_HINT,
    emptyStateText: String = CountryPickerDefaults.DEFAULT_EMPTY_STATE_TEXT,
    clearSearchContentDescription: String = CountryPickerDefaults.DEFAULT_CLEAR_SEARCH_CONTENT_DESCRIPTION,
    closeButtonContentDescription: String = CountryPickerDefaults.DEFAULT_CLOSE_CONTENT_DESCRIPTION,
    preferredSectionTitle: String = CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE,
    allCountriesSectionTitle: String = CountryPickerDefaults.DEFAULT_ALL_SECTION_TITLE,
    showSectionTitles: Boolean = true,
    showCloseButton: Boolean = true,
    showFlag: Boolean = true,
    showDialCode: Boolean = true,
    showIsoCode: Boolean = true,
    showSearchBar: Boolean = true,
    showDragHandle: Boolean = true,
    showPreferredDivider: Boolean = true,
    skipPartiallyExpanded: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
    matchByName: Boolean = true,
    matchByIsoCode: Boolean = true,
    matchByDialCode: Boolean = true,
    colors: CountryPickerColors = CountryPickerDefaults.colors(),
    dividerThickness: Dp = CountryPickerDefaults.DEFAULT_DIVIDER_THICKNESS.dp,
    topFadeEdgeHeight: Dp = CountryPickerDefaults.DEFAULT_TOP_FADE_EDGE_HEIGHT.dp,
    horizontalPadding: Dp = 16.dp,
    sheetShape: Shape = BottomSheetDefaults.ExpandedShape,
    searchFieldShape: Shape = CircleShape,
    rowShape: Shape = RoundedCornerShape(16.dp),
    flagFontSize: TextUnit = 20.sp,
    titleTextStyle: TextStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    countryTextStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    dialCodeTextStyle: TextStyle = MaterialTheme.typography.labelLarge,
    rowContentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    searchLeadingIcon: (@Composable () -> Unit)? = null,
    searchTrailingClearIcon: (@Composable () -> Unit)? = null,
    rowTrailingContent: (@Composable (CountryCodeOption, Boolean) -> Unit)? = null,
    itemContent: (@Composable (option: CountryCodeOption, isSelected: Boolean, onClick: () -> Unit) -> Unit)? = null,
) {
    val enabledSheetValues = remember(skipPartiallyExpanded) {
        if (skipPartiallyExpanded) {
            setOf(SheetValue.Hidden, SheetValue.Expanded)
        } else {
            setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
        }
    }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = enabledSheetValues,
    )
    val coroutineScope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }
    val normalizedSelected = selectedCountryCode?.trim()?.uppercase(Locale.ROOT)

    val availableCountries = remember(countries, allowedCountryCodes, excludedCountryCodes) {
        CountryCodeUtil.filterCountries(
            countries = countries,
            allowedIsoCodes = allowedCountryCodes,
            excludedIsoCodes = excludedCountryCodes,
        )
    }

    val preferredList = remember(availableCountries, preferredCountryCodes) {
        CountryCodeUtil.preferredCountries(
            isoCodes = preferredCountryCodes,
            countries = availableCountries,
        )
    }

    val filteredCountries = remember(
        query,
        availableCountries,
        matchByName,
        matchByIsoCode,
        matchByDialCode,
    ) {
        CountryCodeUtil.searchCountries(
            query = query,
            countries = availableCountries,
            matchByName = matchByName,
            matchByIsoCode = matchByIsoCode,
            matchByDialCode = matchByDialCode,
        )
    }

    val showPreferredSection = (!showSearchBar || query.isBlank()) && preferredList.isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = colors.sheetContainerColor,
        contentColor = colors.sheetContentColor,
        dragHandle = if (showDragHandle) {
            { BottomSheetDefaults.DragHandle() }
        } else {
            null
        },
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Top) },
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = dismissOnBackPress,
            shouldDismissOnClickOutside = dismissOnClickOutside,
        ),
    ) {
        CountryCodePickerSheetContent(
            query = query,
            onQueryChange = { query = it },
            preferredList = preferredList,
            filteredCountries = filteredCountries,
            showPreferredSection = showPreferredSection,
            normalizedSelected = normalizedSelected,
            title = title,
            searchHint = searchHint,
            emptyStateText = emptyStateText,
            clearSearchContentDescription = clearSearchContentDescription,
            closeButtonContentDescription = closeButtonContentDescription,
            preferredSectionTitle = preferredSectionTitle,
            allCountriesSectionTitle = allCountriesSectionTitle,
            showSectionTitles = showSectionTitles,
            showCloseButton = showCloseButton,
            showFlag = showFlag,
            showDialCode = showDialCode,
            showIsoCode = showIsoCode,
            showSearchBar = showSearchBar,
            showDragHandle = showDragHandle,
            showPreferredDivider = showPreferredDivider,
            colors = colors,
            dividerThickness = dividerThickness,
            topFadeEdgeHeight = topFadeEdgeHeight,
            horizontalPadding = horizontalPadding,
            searchFieldShape = searchFieldShape,
            rowShape = rowShape,
            flagFontSize = flagFontSize,
            titleTextStyle = titleTextStyle,
            countryTextStyle = countryTextStyle,
            dialCodeTextStyle = dialCodeTextStyle,
            rowContentPadding = rowContentPadding,
            searchLeadingIcon = searchLeadingIcon,
            searchTrailingClearIcon = searchTrailingClearIcon,
            rowTrailingContent = rowTrailingContent,
            itemContent = itemContent,
            onClose = {
                coroutineScope.launch {
                    sheetState.hide()
                }.invokeOnCompletion {
                    if (!sheetState.isVisible) {
                        onDismiss()
                    }
                }
            },
            onSelect = onSelect,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CountryCodePickerSheetContent(
    query: String,
    onQueryChange: (String) -> Unit,
    preferredList: List<CountryCodeOption>,
    filteredCountries: List<CountryCodeOption>,
    showPreferredSection: Boolean,
    normalizedSelected: String?,
    title: String,
    searchHint: String,
    emptyStateText: String,
    clearSearchContentDescription: String,
    closeButtonContentDescription: String,
    preferredSectionTitle: String,
    allCountriesSectionTitle: String,
    showSectionTitles: Boolean,
    showCloseButton: Boolean,
    showFlag: Boolean,
    showDialCode: Boolean,
    showIsoCode: Boolean,
    showSearchBar: Boolean,
    showDragHandle: Boolean,
    showPreferredDivider: Boolean,
    colors: CountryPickerColors,
    dividerThickness: Dp,
    topFadeEdgeHeight: Dp,
    horizontalPadding: Dp,
    searchFieldShape: Shape,
    rowShape: Shape,
    flagFontSize: TextUnit,
    titleTextStyle: TextStyle,
    countryTextStyle: TextStyle,
    dialCodeTextStyle: TextStyle,
    rowContentPadding: PaddingValues,
    searchLeadingIcon: (@Composable () -> Unit)?,
    searchTrailingClearIcon: (@Composable () -> Unit)?,
    rowTrailingContent: (@Composable (CountryCodeOption, Boolean) -> Unit)?,
    itemContent: (@Composable (option: CountryCodeOption, isSelected: Boolean, onClick: () -> Unit) -> Unit)?,
    onClose: () -> Unit,
    onSelect: (CountryCodeOption) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (showDragHandle) 0.dp else 20.dp),
    ) {
        if (showCloseButton || title.isNotBlank()) {
            SheetHeader(
                title = title,
                showCloseButton = showCloseButton,
                closeButtonContentDescription = closeButtonContentDescription,
                titleTextStyle = titleTextStyle,
                titleColor = colors.titleColor,
                horizontalPadding = horizontalPadding,
                onClose = onClose,
            )
        }

        if (showSearchBar) {
            val resolvedSearchContainerColor = if (colors.searchContainerColor != Color.Unspecified) {
                colors.searchContainerColor
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            }
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = searchHint,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
                singleLine = true,
                leadingIcon = searchLeadingIcon ?: {
                    Icon(
                        imageVector = DefaultSearchIcon,
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = query.isNotEmpty(),
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                    ) {
                        IconButton(onClick = { onQueryChange("") }) {
                            if (searchTrailingClearIcon != null) {
                                searchTrailingClearIcon()
                            } else {
                                Icon(
                                    imageVector = DefaultCloseIcon,
                                    contentDescription = clearSearchContentDescription,
                                )
                            }
                        }
                    }
                },
                shape = searchFieldShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = resolvedSearchContainerColor,
                    unfocusedContainerColor = resolvedSearchContainerColor,
                    disabledContainerColor = resolvedSearchContainerColor,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
                    .testTag(CountryPickerDefaults.TEST_TAG_SEARCH_INPUT),
            )
        }

        if (filteredCountries.isEmpty()) {
            ExpressiveEmptyState(
                text = emptyStateText,
                color = colors.emptyStateColor,
                horizontalPadding = horizontalPadding,
            )
        } else {
            val listState = rememberLazyListState()
            val bottomInsets = WindowInsets.safeDrawing
                .only(WindowInsetsSides.Bottom)
                .asPaddingValues()
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .topScrollFade(
                        canScrollBackward = listState.canScrollBackward,
                        fadeHeight = topFadeEdgeHeight,
                    )
                    .testTag(CountryPickerDefaults.TEST_TAG_COUNTRY_LIST),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    top = if (showSearchBar) 12.dp else 0.dp,
                    end = horizontalPadding,
                    bottom = bottomInsets.calculateBottomPadding() + 16.dp,
                ),
            ) {
                if (showPreferredSection) {
                    if (showSectionTitles && preferredSectionTitle.isNotBlank()) {
                        item(key = "header_popular") {
                            SectionHeader(
                                title = preferredSectionTitle,
                                color = colors.dialCodeColor,
                            )
                        }
                    }
                    itemsIndexed(
                        items = preferredList,
                        key = { _, option -> "pref_${option.nameCode}" },
                    ) { index, option ->
                        val isSelected = normalizedSelected == option.nameCode.uppercase(Locale.ROOT)
                        val clickAction = { onSelect(option) }
                        if (itemContent != null) {
                            itemContent(option, isSelected, clickAction)
                        } else {
                            ExpressiveCountryPickerRow(
                                option = option,
                                index = index,
                                count = preferredList.size,
                                isSelected = isSelected,
                                showFlag = showFlag,
                                showDialCode = showDialCode,
                                showIsoCode = showIsoCode,
                                colors = colors,
                                rowShape = rowShape,
                                flagFontSize = flagFontSize,
                                countryTextStyle = countryTextStyle,
                                dialCodeTextStyle = dialCodeTextStyle,
                                rowContentPadding = rowContentPadding,
                                rowTrailingContent = rowTrailingContent,
                                onClick = clickAction,
                            )
                        }
                    }
                    if (showPreferredDivider) {
                        item(key = "divider_popular") {
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                thickness = dividerThickness,
                                color = colors.dividerColor,
                            )
                        }
                    }
                    if (showSectionTitles && allCountriesSectionTitle.isNotBlank()) {
                        item(key = "header_all") {
                            SectionHeader(
                                title = allCountriesSectionTitle,
                                color = colors.dialCodeColor,
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = filteredCountries,
                    key = { _, option -> option.nameCode },
                ) { index, option ->
                    val isSelected = normalizedSelected == option.nameCode.uppercase(Locale.ROOT)
                    val clickAction = { onSelect(option) }
                    if (itemContent != null) {
                        itemContent(option, isSelected, clickAction)
                    } else {
                        ExpressiveCountryPickerRow(
                            option = option,
                            index = index,
                            count = filteredCountries.size,
                            isSelected = isSelected,
                            showFlag = showFlag,
                            showDialCode = showDialCode,
                            showIsoCode = showIsoCode,
                            colors = colors,
                            rowShape = rowShape,
                            flagFontSize = flagFontSize,
                            countryTextStyle = countryTextStyle,
                            dialCodeTextStyle = dialCodeTextStyle,
                            rowContentPadding = rowContentPadding,
                            rowTrailingContent = rowTrailingContent,
                            onClick = clickAction,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SheetHeader(
    title: String,
    showCloseButton: Boolean,
    closeButtonContentDescription: String,
    titleTextStyle: TextStyle,
    titleColor: Color,
    horizontalPadding: Dp,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showCloseButton) {
            FilledTonalIconButton(
                onClick = onClose,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.testTag(CountryPickerDefaults.TEST_TAG_CLOSE_BUTTON),
            ) {
                Icon(
                    imageVector = DefaultCloseIcon,
                    contentDescription = closeButtonContentDescription,
                )
            }
        }
        if (title.isNotBlank()) {
            Text(
                text = title,
                style = titleTextStyle,
                color = titleColor,
            )
        }
    }
}

@Composable
private fun Modifier.topScrollFade(canScrollBackward: Boolean, fadeHeight: Dp): Modifier {
    if (fadeHeight <= 0.dp) return this
    val topFadeFraction by animateFloatAsState(
        targetValue = if (canScrollBackward) 1f else 0f,
        label = "countryListTopFade",
    )
    val topFadePx = with(LocalDensity.current) { fadeHeight.toPx() }
    return this
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            if (topFadeFraction > 0f && size.height > 0f) {
                val fadeStop = (topFadePx / size.height).coerceIn(0f, 1f)
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 1f - topFadeFraction),
                        fadeStop to Color.Black,
                        1f to Color.Black,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
}

@Composable
private fun SectionHeader(title: String, color: Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
    )
}

@Composable
private fun ExpressiveEmptyState(text: String, color: Color, horizontalPadding: Dp) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 40.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DefaultSearchIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            textAlign = TextAlign.Center,
        )
    }
}

private fun resolveGroupItemShape(index: Int, count: Int, rowShape: Shape): Shape {
    if (count <= 1) return rowShape
    val rounded = rowShape as? RoundedCornerShape
    val zero = CornerSize(0.dp)
    return when {
        index == 0 && rounded != null -> rounded.copy(bottomStart = zero, bottomEnd = zero)
        index == count - 1 && rounded != null -> rounded.copy(topStart = zero, topEnd = zero)
        index == 0 -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
        index == count - 1 -> RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        else -> RectangleShape
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveCountryPickerRow(
    option: CountryCodeOption,
    index: Int,
    count: Int,
    isSelected: Boolean,
    showFlag: Boolean,
    showDialCode: Boolean,
    showIsoCode: Boolean,
    colors: CountryPickerColors,
    rowShape: Shape,
    flagFontSize: TextUnit,
    countryTextStyle: TextStyle,
    dialCodeTextStyle: TextStyle,
    rowContentPadding: PaddingValues,
    rowTrailingContent: (@Composable (CountryCodeOption, Boolean) -> Unit)?,
    onClick: () -> Unit,
) {
    val itemShape = resolveGroupItemShape(
        index = index,
        count = count,
        rowShape = rowShape,
    )
    val itemShapes = ListItemDefaults.shapes(
        shape = itemShape,
        selectedShape = itemShape,
        pressedShape = itemShape,
    )
    val segmentedColors = ListItemDefaults.segmentedColors(
        containerColor = colors.unselectedRowContainerColor,
        contentColor = colors.countryNameColor,
        leadingContentColor = colors.countryNameColor,
        trailingContentColor = colors.dialCodeColor,
        selectedContainerColor = colors.selectedRowContainerColor,
        selectedContentColor = colors.selectedCountryNameColor,
        selectedLeadingContentColor = colors.selectedCountryNameColor,
        selectedTrailingContentColor = colors.selectedDialCodeColor,
    )

    SegmentedListItem(
        selected = isSelected,
        onClick = onClick,
        shapes = itemShapes,
        colors = segmentedColors,
        contentPadding = rowContentPadding,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { selected = isSelected },
        leadingContent = if (showFlag) {
            {
                Text(
                    text = option.flagEmoji,
                    fontSize = flagFontSize,
                )
            }
        } else {
            null
        },
        trailingContent = if (showDialCode || rowTrailingContent != null) {
            {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showDialCode) {
                        Text(
                            text = "+${option.phoneCode}",
                            style = dialCodeTextStyle,
                            color = if (isSelected) colors.selectedDialCodeColor else colors.dialCodeColor,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    rowTrailingContent?.invoke(option, isSelected)
                }
            }
        } else {
            null
        },
    ) {
        Text(
            text = option.formattedName(showIsoCode = showIsoCode),
            style = countryTextStyle,
            color = if (isSelected) colors.selectedCountryNameColor else colors.countryNameColor,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

private val DefaultSearchIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "CountryPickerSearch",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineToRelative(0.27f, 0.28f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineToRelative(-4.99f, -5f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
    }.build()
}

private val DefaultCloseIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "CountryPickerClose",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 6.41f)
            lineTo(17.59f, 5f)
            lineTo(12f, 10.59f)
            lineTo(6.41f, 5f)
            lineTo(5f, 6.41f)
            lineTo(10.59f, 12f)
            lineTo(5f, 17.59f)
            lineTo(6.41f, 19f)
            lineTo(12f, 13.41f)
            lineTo(17.59f, 19f)
            lineTo(19f, 17.59f)
            lineTo(13.41f, 12f)
            close()
        }
    }.build()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CountryCodePickerPreviewContainer(showDragHandle: Boolean, darkTheme: Boolean = false) {
    val colorScheme = if (darkTheme) darkColorScheme() else MaterialTheme.colorScheme
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
    ) {
        val colors = CountryPickerDefaults.colors()
        val preferred = remember { CountryCodeUtil.preferredCountries() }
        val all = remember { CountryCodeUtil.allCountries }
        Surface(
            shape = BottomSheetDefaults.ExpandedShape,
            color = colors.sheetContainerColor,
            contentColor = colors.sheetContentColor,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showDragHandle) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        BottomSheetDefaults.DragHandle()
                    }
                }
                CountryCodePickerSheetContent(
                    query = "",
                    onQueryChange = {},
                    preferredList = preferred,
                    filteredCountries = all,
                    showPreferredSection = true,
                    normalizedSelected = "IN",
                    title = CountryPickerDefaults.DEFAULT_TITLE,
                    searchHint = CountryPickerDefaults.DEFAULT_SEARCH_HINT,
                    emptyStateText = CountryPickerDefaults.DEFAULT_EMPTY_STATE_TEXT,
                    clearSearchContentDescription = CountryPickerDefaults.DEFAULT_CLEAR_SEARCH_CONTENT_DESCRIPTION,
                    closeButtonContentDescription = CountryPickerDefaults.DEFAULT_CLOSE_CONTENT_DESCRIPTION,
                    preferredSectionTitle = CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE,
                    allCountriesSectionTitle = CountryPickerDefaults.DEFAULT_ALL_SECTION_TITLE,
                    showSectionTitles = true,
                    showCloseButton = true,
                    showFlag = true,
                    showDialCode = true,
                    showIsoCode = true,
                    showSearchBar = true,
                    showDragHandle = showDragHandle,
                    showPreferredDivider = true,
                    colors = colors,
                    dividerThickness = 1.dp,
                    topFadeEdgeHeight = CountryPickerDefaults.DEFAULT_TOP_FADE_EDGE_HEIGHT.dp,
                    horizontalPadding = 16.dp,
                    searchFieldShape = CircleShape,
                    rowShape = RoundedCornerShape(16.dp),
                    flagFontSize = 20.sp,
                    titleTextStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    countryTextStyle = MaterialTheme.typography.bodyLarge,
                    dialCodeTextStyle = MaterialTheme.typography.labelLarge,
                    rowContentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    searchLeadingIcon = null,
                    searchTrailingClearIcon = null,
                    rowTrailingContent = null,
                    itemContent = null,
                    onClose = {},
                    onSelect = {},
                )
            }
        }
    }
}

@Preview(name = "Expressive Light (Drag Handle)", showBackground = true)
@Composable
private fun CountryCodePickerWithDragHandlePreview() {
    CountryCodePickerPreviewContainer(showDragHandle = true, darkTheme = false)
}

@Preview(name = "Expressive Dark (No Drag Handle)", showBackground = true)
@Composable
private fun CountryCodePickerWithoutDragHandlePreview() {
    CountryCodePickerPreviewContainer(showDragHandle = false, darkTheme = true)
}
