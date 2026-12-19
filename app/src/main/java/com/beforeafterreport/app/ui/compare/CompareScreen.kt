package com.beforeafterreport.app.ui.compare

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import javax.inject.Inject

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
    LaunchedEffect(Unit) { viewModel.load { pair = it } }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pair?.areaLabel?.ifBlank { "Compare" } ?: "Compare") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            BeforeAfterDivider(
                beforeModel = pair?.beforePhotoPath,
                afterModel = pair?.afterPhotoPath,
                modifier = Modifier.fillMaxWidth().height(420.dp),
            )
        }
    }
}
