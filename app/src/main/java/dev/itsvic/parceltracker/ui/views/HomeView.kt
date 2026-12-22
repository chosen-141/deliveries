// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.ui.views

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.itsvic.parceltracker.R
import dev.itsvic.parceltracker.api.Service
import dev.itsvic.parceltracker.api.Status
import dev.itsvic.parceltracker.db.Parcel
import dev.itsvic.parceltracker.db.ParcelStatus
import dev.itsvic.parceltracker.db.ParcelWithStatus
import dev.itsvic.parceltracker.ui.components.AboutDialog
import dev.itsvic.parceltracker.ui.components.ParcelRow
import dev.itsvic.parceltracker.ui.theme.MenuItemContentPadding
import dev.itsvic.parceltracker.ui.theme.ParcelTrackerTheme
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(
    parcels: List<ParcelWithStatus>,
    onNavigateToAddParcel: () -> Unit,
    onNavigateToParcel: (Parcel) -> Unit,
    onNavigateToSettings: () -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  var expanded by remember { mutableStateOf(false) }
  var aboutDialogOpen by remember { mutableStateOf(false) }

  var search by rememberSaveable { mutableStateOf<String?>(null) }
  val visible = remember(parcels, search) { filterParcels(parcels, search.orEmpty()) }
  BackHandler(enabled = search != null) { search = null }

  Scaffold(
      topBar = {
        if (search != null) {
          val focus = remember { FocusRequester() }
          TopAppBar(
              navigationIcon = {
                IconButton(onClick = { search = null }) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.go_back))
                }
              },
              title = {
                TextField(
                    value = search.orEmpty(),
                    onValueChange = { search = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.search_parcels), maxLines = 1) },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    trailingIcon = {
                      if (!search.isNullOrEmpty())
                          IconButton(onClick = { search = "" }) {
                            Icon(Icons.Default.Clear, stringResource(R.string.clear_search))
                          }
                    })
              })
          LaunchedEffect(Unit) { focus.requestFocus() }
        } else
            LargeTopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                scrollBehavior = scrollBehavior,
                actions = {
                  if (parcels.isNotEmpty())
                      IconButton(onClick = { search = "" }) {
                        Icon(Icons.Default.Search, stringResource(R.string.search_parcels))
                      }
                  IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Filled.MoreVert, stringResource(R.string.more_options))
                  }
                  DropdownMenu(
                      expanded = expanded,
                      onDismissRequest = { expanded = false },
                  ) {
                    DropdownMenuItem(
                        leadingIcon = {
                          Icon(Icons.Filled.Settings, stringResource(R.string.settings))
                        },
                        text = { Text(stringResource(R.string.settings)) },
                        onClick = {
                          expanded = false
                          onNavigateToSettings()
                        },
                        contentPadding = MenuItemContentPadding,
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                          Icon(Icons.Filled.Info, stringResource(R.string.about_app))
                        },
                        text = { Text(stringResource(R.string.about_app)) },
                        onClick = {
                          expanded = false
                          aboutDialogOpen = true
                        },
                        contentPadding = MenuItemContentPadding,
                    )
                  }
                },
            )
      },
      floatingActionButton = {
        FloatingActionButton(onClick = onNavigateToAddParcel) {
          Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_a_parcel))
        }
      },
      modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
          if (visible.isEmpty())
              item {
                Text(
                    stringResource(
                        if (parcels.isEmpty()) R.string.no_parcels_flavor
                        else R.string.no_matching_parcels),
                    modifier = Modifier.padding(horizontal = 16.dp))
              }

          items(visible.asReversed(), key = { it.parcel.id }) { parcel ->
            ParcelRow(parcel.parcel, parcel.status?.status) { onNavigateToParcel(parcel.parcel) }
          }
        }

        if (aboutDialogOpen) {
          AboutDialog { aboutDialogOpen = false }
        }
      }
}

internal fun filterParcels(parcels: List<ParcelWithStatus>, query: String): List<ParcelWithStatus> {
  val term = query.trim()
  if (term.isEmpty()) return parcels
  return parcels.filter {
    it.parcel.humanName.contains(term, ignoreCase = true) ||
        it.parcel.parcelId.contains(term, ignoreCase = true)
  }
}

@Composable
@PreviewLightDark
fun HomeViewPreview() {
  ParcelTrackerTheme {
    HomeView(
        parcels =
            listOf(
                ParcelWithStatus(
                    Parcel(0, "My precious package", "EXMPL0001", null, Service.EXAMPLE),
                    ParcelStatus(0, Status.InTransit, Instant.now()))),
        onNavigateToAddParcel = {},
        onNavigateToParcel = {},
        onNavigateToSettings = {},
    )
  }
}
