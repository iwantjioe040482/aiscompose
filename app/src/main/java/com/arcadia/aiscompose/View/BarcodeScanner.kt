package com.arcadia.aiscompose.View

import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun BarcodeScanner(
    onBarcodeDetected: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

//    var scanned by remember { mutableStateOf(false) }
    val scanned = remember { AtomicBoolean(false) }

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Scan Barcode Part Number",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
        ) {
        AndroidView(

            modifier = Modifier.fillMaxSize(),

            factory = { ctx ->

                val previewView = PreviewView(ctx)

                val cameraProviderFuture =
                    ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({

                    val cameraProvider =
                        cameraProviderFuture.get()

                    val preview = Preview.Builder()
                        .build()
                        .also {
                            it.surfaceProvider =
                                previewView.surfaceProvider
                        }

                    val options =
                        BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(
                                Barcode.FORMAT_EAN_13,
                                Barcode.FORMAT_QR_CODE
                            )
                            .build()

                    val scanner = BarcodeScanning.getClient(options)

                    val imageAnalysis =
                        ImageAnalysis.Builder()
                            .setBackpressureStrategy(
                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                            )
                            .build()

                    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->

                        if (scanned.get()) {
                            imageProxy.close()
                            return@setAnalyzer
                        }

                        val mediaImage =
                            imageProxy.image


                        if (mediaImage != null) {

                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )

                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->

//                                    val barcode =
//                                        barcodes.firstOrNull()?.rawValue
//
//                                    if (!barcode.isNullOrBlank() && !scanned) {
//                                        scanned = true
//                                        onBarcodeDetected(barcode)
//                                    }

                                    val barcode = barcodes.firstOrNull {
                                        !it.rawValue.isNullOrBlank()
                                    }

                                    barcode?.rawValue?.let { value ->

                                        if (scanned.compareAndSet(
                                                false, true
                                            )
                                        ) {
                                            onBarcodeDetected(value)
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    Log.e(
                                        "BarcodeScanner",
                                        "Scan failed",
                                        it
                                    )
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }

                        } else {
                            imageProxy.close()
                            return@setAnalyzer
                        }
                    }

                    try {
                        cameraProvider.unbindAll()

                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalysis
                        )

                    } catch (e: Exception) {
                        Log.e("CameraX", "Camera error", e)
                    }

                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )
            BarcodeScannerOverlay(Modifier.fillMaxSize())
        }
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tutup Scanner")
        }
    }
}