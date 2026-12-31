package com.aumomobile.app.coa

import androidx.compose.runtime.Composable

/** Dialog Tambah Akun. */
@Composable
fun AddAccountDialog(
    onDismiss: () -> Unit,
    onSubmit: (AccountRequest) -> Unit,
) {
    AccountFormDialog(
        title = "Add Account",
        existing = null,
        onDismiss = onDismiss,
        onSave = { refNumber, name, type, _ ->
            onSubmit(AccountRequest(referenceNumber = refNumber, accountName = name, type = type))
        },
        onDelete = null,
    )
}

/** Dialog Edit Akun (dengan opsi Delete). */
@Composable
fun EditAccountDialog(
    account: Account,
    onDismiss: () -> Unit,
    onSubmit: (UpdateAccountRequest) -> Unit,
    onDelete: () -> Unit,
) {
    AccountFormDialog(
        title = "Edit Account",
        existing = account,
        onDismiss = onDismiss,
        onSave = { refNumber, name, type, isActive ->
            onSubmit(
                UpdateAccountRequest(
                    referenceNumber = refNumber,
                    accountName = name,
                    type = type,
                    isActive = isActive ?: true,
                ),
            )
        },
        onDelete = onDelete,
    )
}
