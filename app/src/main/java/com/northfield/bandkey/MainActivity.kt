package com.northfield.bandkey

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.northfield.bandkey.notification.DailyQuizNotificationManager
import com.northfield.bandkey.ui.BandKeyViewModel
import com.northfield.bandkey.ui.screens.BandKeyAppRoot
import com.northfield.bandkey.ui.theme.BandKeyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: BandKeyViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshBillingOnResume()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            val notificationPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted && DailyQuizNotificationManager.postDailyQuiz(this@MainActivity)) {
                    viewModel.showStatus(getString(R.string.log_qotd_posted))
                } else {
                    viewModel.showStatus(getString(R.string.log_qotd_permission_needed))
                }
            }

            val createCsvLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("text/csv"),
            ) { uri ->
                if (uri != null) {
                    scope.launch(Dispatchers.IO) {
                        val csv = viewModel.buildCsvExport()
                        contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }
                }
            }

            val createJsonLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json"),
            ) { uri ->
                if (uri != null) {
                    scope.launch(Dispatchers.IO) {
                        val json = viewModel.buildJsonBackup()
                        contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }
            }

            val importJsonLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument(),
            ) { uri ->
                if (uri != null) {
                    scope.launch {
                        val bytes = withContext(Dispatchers.IO) {
                            contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        }
                        if (bytes != null) {
                            viewModel.importJsonBytes(bytes).fold(
                                onSuccess = { count ->
                                    viewModel.showStatus(getString(R.string.log_import_success, count))
                                },
                                onFailure = {
                                    viewModel.showStatus(getString(R.string.log_import_failed))
                                },
                            )
                        }
                    }
                }
            }

            BandKeyTheme(
                themeMode = uiState.prefs.themeMode,
                dynamicColor = uiState.prefs.dynamicColorEnabled,
            ) {
                BandKeyAppRoot(
                    uiState = uiState,
                    viewModel = viewModel,
                    onTriggerQotdNotification = {
                        if (DailyQuizNotificationManager.hasPostPermission(this@MainActivity)) {
                            DailyQuizNotificationManager.postDailyQuiz(this@MainActivity)
                            viewModel.showStatus(getString(R.string.log_qotd_posted))
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.showStatus(getString(R.string.log_qotd_permission_needed))
                        }
                    },
                    onToggleDailyQotd = { enabled ->
                        viewModel.setDailyQotdEnabled(enabled)
                        if (enabled &&
                            !DailyQuizNotificationManager.hasPostPermission(this@MainActivity) &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {
                            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onSharePlainText = {
                        val text = viewModel.buildPlainTextSummary()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        startActivity(Intent.createChooser(sendIntent, getString(R.string.log_share_summary)))
                    },
                    onExportCsv = {
                        createCsvLauncher.launch("bandkey-study-export.csv")
                    },
                    onExportJson = {
                        createJsonLauncher.launch("bandkey-backup.json")
                    },
                    onImportJson = {
                        importJsonLauncher.launch(arrayOf("application/json", "text/plain"))
                    },
                    onExportPdf = {
                        scope.launch {
                            viewModel.exportDiagnosticPdf().onSuccess { uri ->
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                startActivity(Intent.createChooser(share, getString(R.string.log_export_pdf)))
                            }
                        }
                    },
                    onPurchaseProduct = { productId ->
                        viewModel.launchPurchase(this@MainActivity, productId)
                    },
                    onGoogleSignIn = {
                        viewModel.signInWithGoogle(this@MainActivity)
                    },
                )
            }
        }
    }
}
