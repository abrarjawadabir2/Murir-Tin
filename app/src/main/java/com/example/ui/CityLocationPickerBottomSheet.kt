package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AppViewModel
import com.example.data.AppLocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityLocationPickerBottomSheet(
    viewModel: AppViewModel,
    onDismiss: () -> Unit,
    onLocationSelected: (AppLocation) -> Unit
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val searchQuery by viewModel.locationSearchQuery.collectAsState()
    val searchResults by viewModel.locationSearchResults.collectAsState()
    val recentLocations by viewModel.recentLocations.collectAsState()
    val popularDhaka by viewModel.popularDhakaLocations.collectAsState()
    val popularChattogram by viewModel.popularChattogramLocations.collectAsState()
    val isGoogleSearching by viewModel.isGoogleSearching.collectAsState()
    val errorMessage by viewModel.locationErrorMessage.collectAsState()

    val surfaceColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF121212)
    val textSecondaryColor = if (isDarkMode) Color.LightGray else Color(0xFF555555)

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = surfaceColor,
        contentColor = textColor,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = t("অবস্থান নির্বাচন করুন ($selectedCity)", "Select Location in $selectedCity"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Indoor input field inside sheet
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchLocalCityLocations(it) },
                placeholder = { Text(t("কাউন্টার, টার্মিনাল, জনপ্রিয় স্থান খুঁজুন...", "Search areas, stops, terminals, landmarks..."), color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearLocationSearch() }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_location_search_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    focusedBorderColor = Color(0xFF006A4E),
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp)
            ) {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    if (searchQuery.isNotEmpty()) {
                        item {
                            Text(
                                text = t("অনুসন্ধানের ফলাফল", "Search Results"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF26522),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        if (searchResults.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = t("$selectedCity তে কোনো স্থান খুঁজে পাওয়া যায়নি।", "No matching place found in $selectedCity."),
                                        color = textSecondaryColor,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        } else {
                            items(searchResults) { loc ->
                                LocationResultItemRow(loc, textColor, textSecondaryColor) {
                                    onLocationSelected(loc)
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            if (isGoogleSearching) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color(0xFF006A4E),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(t("গুগল ম্যাপস দিয়ে খোঁজা হচ্ছে...", "Searching via Google backend proxy..."), fontSize = 13.sp, color = textSecondaryColor)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.searchGoogleCityLocations(searchQuery) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .testTag("search_with_google_maps_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A))
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(t("গুগল ম্যাপস ব্যবহার করে খুঁজুন", "Search with Google Maps"), color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        // Display popular and recent searches
                        val populars = if (selectedCity.equals("Chattogram", ignoreCase = true)) popularChattogram else popularDhaka
                        if (populars.isNotEmpty()) {
                            item {
                                Text(
                                    text = t("জনপ্রিয় স্থানসমূহ ($selectedCity)", "Popular Locations in $selectedCity"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF006A4E),
                                    modifier = Modifier.padding(bottom = 8.dp, top = 4.dp)
                                )
                            }
                            items(populars) { loc ->
                                LocationResultItemRow(loc, textColor, textSecondaryColor) {
                                    onLocationSelected(loc)
                                }
                            }
                        }

                        if (recentLocations.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = t("সাম্প্রতিক অনুসন্ধান", "Recent Searches"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondaryColor,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            items(recentLocations) { loc ->
                                LocationResultItemRow(loc, textColor, textSecondaryColor) {
                                    onLocationSelected(loc)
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
fun LocationResultItemRow(
    loc: AppLocation,
    textColor: Color,
    textSecondaryColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = loc.type,
            tint = Color(0xFFF26522),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = loc.name,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = loc.address,
                color = textSecondaryColor,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E).copy(alpha = 0.1f)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier.height(28.dp)
        ) {
            Text(t("নির্বাচন", "Select"), color = Color(0xFF006A4E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
