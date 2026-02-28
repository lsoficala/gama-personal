package com.gama.field.data.sync

sealed class SyncResult {
    object Success : SyncResult()
    object Empty : SyncResult()
    data class Error(val message: String) : SyncResult()
}
