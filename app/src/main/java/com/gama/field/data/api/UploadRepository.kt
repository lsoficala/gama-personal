package com.gama.field.data.api

import java.io.File

class UploadRepository(
    private val uploadApi: UploadApi
) {
    suspend fun getUploadToken(deviceId: String): String? {
        return uploadApi.getUploadToken(deviceId)
    }

    suspend fun uploadFile(file: File, deviceId: String, token: String): UploadApiResult {
        return uploadApi.uploadFile(file, deviceId, token)
    }
}
