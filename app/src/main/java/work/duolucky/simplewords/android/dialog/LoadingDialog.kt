package work.duolucky.simplewords.android.dialog

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import work.duolucky.simplewords.android.R

class LoadingDialog(
    ctx: Context,
    loadingText: String
) : Dialog(ctx) {
    init {
        setContentView(R.layout.dialog_loading)
        setCancelable(false)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        val params = window?.attributes
        params?.width = WindowManager.LayoutParams.WRAP_CONTENT
        params?.height = WindowManager.LayoutParams.WRAP_CONTENT
        params?.gravity = Gravity.CENTER
        window?.attributes = params

        setText(loadingText)
    }

    fun setText(
        loadingText: String
    ) {
        val loadText = findViewById<TextView>(R.id.dialogLoading_displayText)
        loadText.text = loadingText
    }
}