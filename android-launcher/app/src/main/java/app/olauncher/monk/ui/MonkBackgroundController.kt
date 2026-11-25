package app.olauncher.monk.ui

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import app.olauncher.monk.model.MonkBackgroundOption

object MonkBackgroundController {
    fun apply(root: ViewGroup, option: MonkBackgroundOption) {
        var matrix = root.findViewWithTag<MatrixRainView>(MATRIX_TAG)
        if (option == MonkBackgroundOption.MATRIX) {
            if (matrix == null) {
                matrix = MatrixRainView(root.context).apply {
                    tag = MATRIX_TAG
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }
                root.addView(matrix, 0, ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                ))
            }
            matrix.visibility = View.VISIBLE
            root.setBackgroundColor(Color.TRANSPARENT)
        } else {
            matrix?.let { root.removeView(it) }
            root.setBackgroundColor(
                if (option == MonkBackgroundOption.PURE_BLACK) Color.BLACK else Color.TRANSPARENT,
            )
        }
    }

    private const val MATRIX_TAG = "monk_matrix_background"
}
