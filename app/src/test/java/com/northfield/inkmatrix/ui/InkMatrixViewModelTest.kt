package com.northfield.inkmatrix.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.northfield.inkmatrix.domain.DecorationProcess
import com.northfield.inkmatrix.domain.GarmentSize
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InkMatrixViewModelTest {
    @Test
    fun setProPreviewUpdatesUiStateImmediately() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = InkMatrixViewModel(app)

        assertThat(viewModel.uiState.value.billing.isProActive).isFalse()
        viewModel.setProPreview(true)
        assertThat(viewModel.uiState.value.billing.isProPreview).isTrue()
        assertThat(viewModel.uiState.value.billing.isProActive).isTrue()
    }

    @Test
    fun switchingProcessAndAdjustingSizeUpdatesBreakdown() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = InkMatrixViewModel(app)

        val before = viewModel.uiState.value.breakdown.totalPieces
        viewModel.adjustSizeQuantity(GarmentSize.XXL, 6)
        viewModel.setDecorationProcess(DecorationProcess.EMBROIDERY)

        val after = viewModel.uiState.value
        assertThat(after.quoteInput.decorationProcess).isEqualTo(DecorationProcess.EMBROIDERY)
        assertThat(after.breakdown.totalPieces).isEqualTo(before + 6)
        assertThat(after.breakdown.digitizingTotalCents).isGreaterThan(0L)
    }
}
