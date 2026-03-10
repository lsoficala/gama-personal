package com.gama.field.utils

/**
 * AppConfig contains centralized configuration variables for the Gama application.
 * 
 * To update the Google Apps Script endpoint in the future, just change the GOOGLE_APPS_SCRIPT_URL value here.
 */
object AppConfig {
    // Current Apps Script Web App URL (Legacy)
    const val GOOGLE_APPS_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbxhNVrXqw_1K7rfdm4NL7IBoDr2laLx3bzns5V4GtynuSOnwXSMNAciqCgOlvUU2Tic/exec"

    // New API URLs
    const val UPLOAD_TOKEN_URL = "https://api.gama.syneritgroup.com/token"
    const val UPLOAD_FILE_URL = "https://api.gama.syneritgroup.com/uploadFile"
}
