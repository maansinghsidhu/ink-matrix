package com.northfield.inkmatrix

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.inkmatrix.ui.InkMatrixApp
import com.northfield.inkmatrix.ui.InkMatrixViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: InkMatrixViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            viewModel.handleIntentAction(intent?.action)
        }
        setContent {
            InkMatrixApp(
                viewModel = viewModel,
                onSharePlainText = ::sharePlainText,
                onShareFileUri = ::shareFileUri,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIntentAction(intent.action)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBillingOnResume()
    }

    private fun sharePlainText(
        subject: String,
        body: String,
    ) {
        val sendIntent =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
        startActivity(Intent.createChooser(sendIntent, subject))
    }

    private fun shareFileUri(
        uri: Uri,
        mimeType: String,
        title: String,
    ) {
        val sendIntent =
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        startActivity(Intent.createChooser(sendIntent, title))
    }
}
