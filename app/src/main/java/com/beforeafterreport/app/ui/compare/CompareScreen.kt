package com.beforeafterreport.app.ui.compare

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.R as DsR
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.compose.AsyncImage
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CompareLayout { SLIDER, SIDE_BY_SIDE, STACKED }

@HiltViewModel
class CompareViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val pairId: Long = savedStateHandle.get<Long>("pairId")
        ?: savedStateHandle.get<String>("pairId")?.toLongOrNull() ?: 0L

    fun load(onLoaded: (PhotoPairEntity?) -> Unit) {
        viewModelScope.launch(io) { onLoaded(repository.getPair(pairId)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareRoute(
    onBack: () -> Unit,
    viewModel: CompareViewModel = hiltViewModel(),
) {
    var pair by remember { mutableStateOf<PhotoPairEntity?>(null) }
    var layout by remember { mutableStateOf(CompareLayout.SLIDER) }
    LaunchedEffect(Unit) { viewModel.load { pair = it } }
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(pair?.areaLabel?.ifBlank { stringResource(DsR.string.compare) } ?: stringResource(DsR.string.compare)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(DsR.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = layout == CompareLayout.SLIDER, onClick = { layout = CompareLayout.SLIDER }, label = { Text(stringResource(DsR.string.slider)) })
                FilterChip(selected = layout == CompareLayout.SIDE_BY_SIDE, onClick = { layout = CompareLayout.SIDE_BY_SIDE }, label = { Text(stringResource(DsR.string.side_by_side)) })
                FilterChip(selected = layout == CompareLayout.STACKED, onClick = { layout = CompareLayout.STACKED }, label = { Text(stringResource(DsR.string.stacked)) })
            }
            when (layout) {
                CompareLayout.SLIDER -> BeforeAfterDivider(
                    beforeModel = pair?.beforePhotoPath,
                    afterModel = pair?.afterPhotoPath,
                    modifier = Modifier.fillMaxWidth().height(420.dp),
                    initialSplit = 0.5f,
                )
                CompareLayout.SIDE_BY_SIDE -> Row(Modifier.fillMaxWidth().height(420.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(pair?.beforePhotoPath, "Before", Modifier.weight(1f).fillMaxSize(), contentScale = ContentScale.Crop)
                    AsyncImage(pair?.afterPhotoPath, "After", Modifier.weight(1f).fillMaxSize(), contentScale = ContentScale.Crop)
                }
                CompareLayout.STACKED -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(pair?.beforePhotoPath, "Before", Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Crop)
                    AsyncImage(pair?.afterPhotoPath, "After", Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Crop)
                }
            }
        }
    }
}
