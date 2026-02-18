package com.apichat_kabbuakhai.myinventory.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import com.apichat_kabbuakhai.myinventory.R

object CustomDialogUtils {

    fun showSuccessDialog(
        context: Context,
        title: String,
        message: String,
        onPositiveClick: (() -> Unit)? = null
    ) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_success)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)

        // Animate content
        val rootView = dialog.findViewById<View>(R.id.textTitle).rootView
        val scaleIn = AnimationUtils.loadAnimation(context, R.anim.dialog_scale_in)
        rootView.startAnimation(scaleIn)

        val textTitle = dialog.findViewById<TextView>(R.id.textTitle)
        val textMessage = dialog.findViewById<TextView>(R.id.textMessage)
        val btnPositive = dialog.findViewById<Button>(R.id.btnPositive)

        textTitle.text = title
        textMessage.text = message

        btnPositive.setOnClickListener {
            dialog.dismiss()
            onPositiveClick?.invoke()
        }

        dialog.show()
    }

    fun showConfirmationDialog(
        context: Context,
        title: String,
        message: String,
        onConfirm: () -> Unit
    ) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_confirmation)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Animate content
        val rootView = dialog.findViewById<View>(R.id.textTitle).rootView
        val scaleIn = AnimationUtils.loadAnimation(context, R.anim.dialog_scale_in)
        rootView.startAnimation(scaleIn)

        val textTitle = dialog.findViewById<TextView>(R.id.textTitle)
        val textMessage = dialog.findViewById<TextView>(R.id.textMessage)
        val btnPositive = dialog.findViewById<Button>(R.id.btnPositive)
        val btnNegative = dialog.findViewById<Button>(R.id.btnNegative)

        textTitle.text = title
        textMessage.text = message

        btnPositive.setOnClickListener {
            dialog.dismiss()
            onConfirm()
        }

        btnNegative.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
