// SPDX-FileCopyrightText: Copyright 2026 Starfall / Sakura Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

package org.yuzu.yuzu_emu.features.framegen

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.yuzu.yuzu_emu.features.settings.model.BooleanSetting
import org.yuzu.yuzu_emu.features.settings.model.StringSetting
import org.yuzu.yuzu_emu.utils.NativeConfig
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/**
 * Validates and manages the user-supplied Lossless.dll outside of the APK and source tree.
 * Users provide their own licensed copy of Lossless.dll via the system file picker; nothing is bundled.
 */
object LosslessDllManager {
    private const val MIN_DLL_SIZE = 128L * 1024L
    private const val MAX_DLL_SIZE = 64L * 1024L * 1024L
    private const val MIN_DXBC_SHADERS = 10

    data class ValidationResult(
        val valid: Boolean,
        val fileName: String,
        val sizeBytes: Long,
        val dxbcCount: Int,
        val hasLsfgMarkers: Boolean,
        val sha256Short: String,
        val summary: String,
        val errorMessage: String = ""
    )

    fun getStorageFile(context: Context): File {
        val dir = File(context.filesDir, "framegen")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return File(dir, "Lossless.dll")
    }

    fun isReady(context: Context): Boolean {
        val target = getStorageFile(context)
        if (!target.isFile || target.length() < MIN_DLL_SIZE) {
            if (BooleanSetting.LOSSLESS_DLL_VERIFIED.getBoolean(true)) {
                BooleanSetting.LOSSLESS_DLL_VERIFIED.setBoolean(false)
                BooleanSetting.FRAME_GENERATION_ENABLED.setBoolean(false)
            }
            return false
        }
        if (BooleanSetting.LOSSLESS_DLL_VERIFIED.getBoolean(true)) {
            return true
        }
        val check = validateBytes(target.readBytes(), target.name)
        if (check.valid) {
            syncSettings(check)
        }
        return check.valid
    }

    fun getStatusSummary(context: Context): String {
        val target = getStorageFile(context)
        if (!target.isFile || target.length() < MIN_DLL_SIZE) {
            return "Required: Select your own Lossless.dll"
        }
        val info = StringSetting.LOSSLESS_DLL_INFO.getString(true)
        if (info.isNotEmpty() && BooleanSetting.LOSSLESS_DLL_VERIFIED.getBoolean(true)) {
            return info
        }
        val check = validateBytes(target.readBytes(), target.name)
        if (check.valid) {
            syncSettings(check)
            return check.summary
        }
        return "Invalid file (${check.errorMessage})"
    }

    fun importFromUri(context: Context, uri: Uri): ValidationResult {
        val displayName = resolveDisplayName(context, uri)
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return ValidationResult(
                valid = false,
                fileName = displayName,
                sizeBytes = 0L,
                dxbcCount = 0,
                hasLsfgMarkers = false,
                sha256Short = "",
                summary = "",
                errorMessage = "Could not open selected file"
            )

        val result = validateBytes(raw, displayName)
        if (!result.valid) {
            return result
        }

        val dest = getStorageFile(context)
        val tmp = File(dest.parentFile, "Lossless.dll.tmp")
        tmp.writeBytes(raw)
        if (!tmp.renameTo(dest)) {
            dest.writeBytes(raw)
            tmp.delete()
        }

        syncSettings(result)
        NativeConfig.saveGlobalConfig()
        return result
    }

    fun clear(context: Context) {
        val target = getStorageFile(context)
        if (target.exists()) {
            target.delete()
        }
        BooleanSetting.LOSSLESS_DLL_VERIFIED.setBoolean(false)
        BooleanSetting.FRAME_GENERATION_ENABLED.setBoolean(false)
        StringSetting.LOSSLESS_DLL_INFO.setString("")
        NativeConfig.saveGlobalConfig()
    }

    private fun syncSettings(result: ValidationResult) {
        BooleanSetting.LOSSLESS_DLL_VERIFIED.setBoolean(result.valid)
        StringSetting.LOSSLESS_DLL_INFO.setString(result.summary)
    }

    fun validateBytes(bytes: ByteArray, fileName: String): ValidationResult {
        val size = bytes.size.toLong()
        if (size < MIN_DLL_SIZE || size > MAX_DLL_SIZE) {
            return ValidationResult(
                valid = false,
                fileName = fileName,
                sizeBytes = size,
                dxbcCount = 0,
                hasLsfgMarkers = false,
                sha256Short = "",
                summary = "",
                errorMessage = "Expected a Lossless.dll binary between 128 KB and 64 MB"
            )
        }

        // Verify DOS 'MZ' + PE\0\0 header + x64/ARM64 machine + .rsrc section
        if (bytes[0] != 'M'.code.toByte() || bytes[1] != 'Z'.code.toByte()) {
            return invalid(fileName, size, "Not a valid PE DLL (missing MZ header)")
        }

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val peOffset = buf.getInt(0x3C)
        if (peOffset < 0x40 || peOffset + 24 >= bytes.size) {
            return invalid(fileName, size, "Corrupt PE header offset")
        }
        if (bytes[peOffset] != 'P'.code.toByte() ||
            bytes[peOffset + 1] != 'E'.code.toByte() ||
            bytes[peOffset + 2] != 0.toByte() ||
            bytes[peOffset + 3] != 0.toByte()
        ) {
            return invalid(fileName, size, "Not a valid PE DLL (missing PE signature)")
        }

        val machine = buf.getShort(peOffset + 4).toInt() and 0xFFFF
        if (machine != 0x8664 && machine != 0xAA64) {
            return invalid(fileName, size, "Unsupported PE architecture (0x${machine.toString(16)})")
        }

        val numSections = buf.getShort(peOffset + 6).toInt() and 0xFFFF
        val optSize = buf.getShort(peOffset + 20).toInt() and 0xFFFF
        val secStart = peOffset + 24 + optSize
        var hasRsrc = false
        for (i in 0 until numSections) {
            val off = secStart + i * 40
            if (off + 40 > bytes.size) break
            val name = String(bytes, off, 8, Charsets.US_ASCII).trimEnd('\u0000')
            if (name == ".rsrc") {
                hasRsrc = true
                break
            }
        }
        if (!hasRsrc) {
            return invalid(fileName, size, "DLL lacks shader resource (.rsrc) section")
        }

        val dxbcCount = countPattern(bytes, byteArrayOf('D'.code.toByte(), 'X'.code.toByte(), 'B'.code.toByte(), 'C'.code.toByte()))
        val hasLsfg = containsAscii(bytes, "OutputFlow") &&
            (containsAscii(bytes, "InputFrame") || containsAscii(bytes, "flow_scale"))

        if (dxbcCount < MIN_DXBC_SHADERS || !hasLsfg) {
            return invalid(
                fileName,
                size,
                "Missing LSFG frame-gen shaders (DXBC=$dxbcCount, markers=$hasLsfg)"
            )
        }

        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val shaShort = digest.take(4).joinToString("") { "%02x".format(it) }
        val sizeMb = "%.2f MB".format(size / (1024.0 * 1024.0))
        val summary = "Verified · $sizeMb · $dxbcCount DXBC shaders ($shaShort)"
        return ValidationResult(
            valid = true,
            fileName = fileName,
            sizeBytes = size,
            dxbcCount = dxbcCount,
            hasLsfgMarkers = true,
            sha256Short = shaShort,
            summary = summary
        )
    }

    private fun invalid(fileName: String, size: Long, err: String) = ValidationResult(
        valid = false,
        fileName = fileName,
        sizeBytes = size,
        dxbcCount = 0,
        hasLsfgMarkers = false,
        sha256Short = "",
        summary = "",
        errorMessage = err
    )

    private fun countPattern(haystack: ByteArray, needle: ByteArray): Int {
        var count = 0
        var i = 0
        val limit = haystack.size - needle.size
        while (i <= limit) {
            var match = true
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) {
                    match = false
                    break
                }
            }
            if (match) {
                count++
                i += needle.size
            } else {
                i++
            }
        }
        return count
    }

    private fun containsAscii(haystack: ByteArray, ascii: String): Boolean {
        val needle = ascii.toByteArray(Charsets.US_ASCII)
        val limit = haystack.size - needle.size
        for (i in 0..limit) {
            var match = true
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) {
                    match = false
                    break
                }
            }
            if (match) return true
        }
        return false
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx) ?: "Lossless.dll"
                }
            }
        return uri.lastPathSegment ?: "Lossless.dll"
    }
}
