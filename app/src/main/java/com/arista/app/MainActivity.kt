package com.arista.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.arista.app.data.local.ScanDocument
import com.arista.app.ui.AristaViewModel
import com.arista.app.ui.home.HomeScreen
import com.arista.app.ui.portal.PortalScreen
import com.arista.app.ui.settings.SettingsScreen
import com.arista.app.ui.theme.AristaTheme
import com.arista.app.ui.viewer.PdfViewerScreen
import com.arista.app.ui.web.BmnWebScreen
import com.arista.app.util.ShareHelper
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: AristaViewModel by viewModels {
        AristaViewModel.Factory((application as AristaApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val scannerOptions = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()
        val scannerClient = GmsDocumentScanning.getClient(scannerOptions)

        setContent {
            AristaTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                val documents by viewModel.documents.collectAsStateWithLifecycle()
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val pendingScan by viewModel.pendingScan.collectAsStateWithLifecycle()
                val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

                val scannerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartIntentSenderForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
                        val pdf = scanResult?.pdf
                        if (pdf != null) {
                            viewModel.onScanCompleted(
                                pdfUri = pdf.uri,
                                pageCount = pdf.pageCount.coerceAtLeast(1)
                            )
                        }
                    } else if (result.resultCode == Activity.RESULT_CANCELED) {
                        scope.launch {
                            snackbarHostState.showSnackbar(getString(R.string.msg_scan_cancelled))
                        }
                    }
                }

                fun launchScanner() {
                    scannerClient.getStartScanIntent(this@MainActivity)
                        .addOnSuccessListener { intentSender ->
                            scannerLauncher.launch(
                                IntentSenderRequest.Builder(intentSender).build()
                            )
                        }
                        .addOnFailureListener { error ->
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    getString(
                                        R.string.msg_scan_failed,
                                        error.localizedMessage ?: ""
                                    )
                                )
                            }
                        }
                }

                fun handleShareWhatsApp(doc: ScanDocument) {
                    val launchedDirectly = ShareHelper.shareToWhatsApp(this@MainActivity, doc)
                    if (!launchedDirectly) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                getString(R.string.msg_whatsapp_not_installed)
                            )
                        }
                    }
                }

                fun handleSaveToDownloads(doc: ScanDocument) {
                    scope.launch {
                        ShareHelper.saveToDownloads(this@MainActivity, doc)
                            .onSuccess {
                                snackbarHostState.showSnackbar(
                                    getString(R.string.msg_saved_downloads)
                                )
                            }
                            .onFailure {
                                snackbarHostState.showSnackbar(
                                    getString(R.string.msg_save_downloads_failed)
                                )
                            }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "portal"
                ) {
                    composable("portal") {
                        PortalScreen(
                            onOpenScannerApp = { navController.navigate("home") },
                            onOpenBmnWeb = { navController.navigate("bmn_web") },
                            onOpenTodoWeb = { navController.navigate("todo_web") },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }

                    composable("bmn_web") {
                        BmnWebScreen(
                            url = "https://ofy424.github.io/aset-bmn/",
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("todo_web") {
                        BmnWebScreen(
                            url = "https://ofy424.github.io/todo-kantor/",
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("home") {
                        HomeScreen(
                            documents = documents,
                            searchQuery = searchQuery,
                            pendingScan = pendingScan,
                            isSaving = isSaving,
                            snackbarHostState = snackbarHostState,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onBack = { navController.popBackStack() },
                            onScanClick = ::launchScanner,
                            onOpenSettings = { navController.navigate("settings") },
                            onOpenDocument = { doc -> navController.navigate("viewer/${doc.id}") },
                            onSavePendingScan = { fileName ->
                                viewModel.savePendingScan(
                                    fileName = fileName,
                                    onSuccess = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                getString(R.string.msg_scan_saved)
                                            )
                                        }
                                    },
                                    onError = { err ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                err.localizedMessage
                                                    ?: getString(R.string.viewer_error_load)
                                            )
                                        }
                                    }
                                )
                            },
                            onDismissPendingScan = viewModel::dismissPendingScan,
                            onRenameDocument = { doc, newName ->
                                viewModel.renameDocument(doc, newName) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(getString(R.string.msg_renamed))
                                    }
                                }
                            },
                            onShareDocument = { doc -> ShareHelper.sharePdf(this@MainActivity, doc) },
                            onShareWhatsApp = ::handleShareWhatsApp,
                            onSaveToDownloads = ::handleSaveToDownloads,
                            onDeleteDocument = { doc ->
                                viewModel.deleteDocument(doc) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(getString(R.string.msg_deleted))
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "viewer/{documentId}",
                        arguments = listOf(navArgument("documentId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val docId = backStackEntry.arguments?.getLong("documentId") ?: -1L
                        var document by remember(docId) { mutableStateOf<ScanDocument?>(null) }
                        var loaded by remember(docId) { mutableStateOf(false) }

                        LaunchedEffect(docId) {
                            document = viewModel.getDocumentById(docId)
                            loaded = true
                        }

                        if (loaded) {
                            PdfViewerScreen(
                                document = document,
                                snackbarHostState = snackbarHostState,
                                onBack = { navController.popBackStack() },
                                onShare = { doc -> ShareHelper.sharePdf(this@MainActivity, doc) },
                                onShareWhatsApp = ::handleShareWhatsApp,
                                onSaveDownloads = ::handleSaveToDownloads
                            )
                        }
                    }

                    composable("settings") {
                        SettingsScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
