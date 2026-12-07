package com.example.liftingapp.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.text.InputType
import android.util.TypedValue
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import com.example.liftingapp.data.JoinCode
import com.example.liftingapp.data.Pack
import com.example.liftingapp.data.PackMember
import com.example.liftingapp.data.Packs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/*
 * Pack dialogs (0.16, data/Packs.kt): make or join a Pack, and a Pack's code and members.
 * The iPhone app has the same screens (PackSheets in Views/PacksView.swift).
 */

/** "+ Pack": make one or join one with a code. */
fun showAddPackDialog(context: Context, onMake: () -> Unit, onJoin: () -> Unit) {
    MaterialAlertDialogBuilder(context)
        .setTitle("Packs")
        .setMessage("A Pack is your own group for competing with friends and family. Make one and share its code, or join one with a code. Packs rank everyone by their General use lifts.")
        .setPositiveButton("Make a Pack") { _, _ -> onMake() }
        .setNeutralButton("Join with a code") { _, _ -> onJoin() }
        .setNegativeButton("Cancel", null)
        .show()
}

/**
 * One text field in a dialog. [onSubmit] gets the text and a callback: call it with null when it
 * worked (the dialog closes) or an error to show under the field.
 */
fun showPackTextDialog(
    context: Context,
    title: String,
    hint: String,
    action: String,
    code: Boolean,
    onSubmit: (text: String, done: (error: String?) -> Unit) -> Unit
) {
    fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), context.resources.displayMetrics).toInt()
    val layout = TextInputLayout(context).apply { this.hint = hint }
    val input = TextInputEditText(layout.context).apply {
        inputType = if (code) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        maxLines = 1
    }
    layout.addView(input)
    val frame = FrameLayout(context).apply {
        setPadding(dp(24), dp(8), dp(24), 0)
        addView(layout)
    }
    val dialog = MaterialAlertDialogBuilder(context)
        .setTitle(title)
        .setView(frame)
        .setPositiveButton(action, null)
        .setNegativeButton("Cancel", null)
        .show()
    val button = dialog.getButton(DialogInterface.BUTTON_POSITIVE)
    fun text() = input.text?.toString()?.trim().orEmpty()
    fun refresh() {
        layout.error = null
        button.isEnabled = if (code) JoinCode.normalize(text()) != null else text().isNotEmpty() && text().length <= Packs.MAX_NAME
    }
    input.doAfterTextChanged { refresh() }
    button.setOnClickListener {
        button.isEnabled = false
        onSubmit(text()) { error ->
            if (error == null) dialog.dismiss() else {
                layout.error = error
                button.isEnabled = true
            }
        }
    }
    refresh()
}

/** Copy or share a Pack's code. */
fun sharePackCode(context: Context, pack: Pack, copy: Boolean) {
    val code = JoinCode.display(pack.code)
    if (copy) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pack code", code))
        Toast.makeText(context, "Code copied", Toast.LENGTH_SHORT).show()
    } else {
        val text = "Join my Pack \"${pack.name}\" on CatPack: open the Leaderboard, tap + Pack, then Join with a code and enter $code"
        val share = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(Intent.createChooser(share, "Share Pack code"))
    }
}

/**
 * A Pack's code and members. The owner can share the code, remove someone (tap their name) or
 * delete the Pack; everyone else can share the code or leave.
 */
fun showPackDetailsDialog(
    context: Context,
    pack: Pack,
    members: List<PackMember>,
    myUid: String,
    onRemove: (PackMember) -> Unit,
    onLeave: () -> Unit,
    onDelete: () -> Unit
) {
    val isOwner = pack.ownerUid == myUid
    val names = members.map { m ->
        when {
            m.uid == pack.ownerUid && m.uid == myUid -> "${m.name} (you, made this Pack)"
            m.uid == pack.ownerUid -> "${m.name} (made this Pack)"
            m.uid == myUid -> "${m.name} (you)"
            else -> m.name
        }
    }
    MaterialAlertDialogBuilder(context)
        .setTitle("${pack.name} · code ${JoinCode.display(pack.code)}")
        .setItems(names.toTypedArray()) { _, which ->
            val member = members[which]
            if (isOwner && member.uid != myUid) {
                MaterialAlertDialogBuilder(context)
                    .setTitle("Remove ${member.name}?")
                    .setMessage("They'll leave ${pack.name}. They can join again with the code.")
                    .setPositiveButton("Remove") { _, _ -> onRemove(member) }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
        .setPositiveButton("Share code") { _, _ -> sharePackCode(context, pack, copy = false) }
        .setNeutralButton(if (isOwner) "Delete Pack" else "Leave") { _, _ ->
            MaterialAlertDialogBuilder(context)
                .setTitle(if (isOwner) "Delete ${pack.name}?" else "Leave ${pack.name}?")
                .setMessage(
                    if (isOwner) "Everyone is taken out of it and the code stops working. Lifts aren't affected. This can't be undone."
                    else "You can join again with the code."
                )
                .setPositiveButton(if (isOwner) "Delete" else "Leave") { _, _ -> if (isOwner) onDelete() else onLeave() }
                .setNegativeButton("Cancel", null)
                .show()
        }
        .setNegativeButton("Close", null)
        .show()
}

/** Right after making a Pack: its code, to share. */
fun showNewPackDialog(context: Context, pack: Pack) {
    MaterialAlertDialogBuilder(context)
        .setTitle("${pack.name} is ready")
        .setMessage("Share this code so friends and family can join:\n\n${JoinCode.display(pack.code)}\n\nYou can find it again by tapping the Pack's details on the Leaderboard.")
        .setPositiveButton("Share") { _, _ -> sharePackCode(context, pack, copy = false) }
        .setNeutralButton("Copy") { _, _ -> sharePackCode(context, pack, copy = true) }
        .setNegativeButton("Done", null)
        .show()
}
