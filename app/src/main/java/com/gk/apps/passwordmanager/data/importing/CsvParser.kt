package com.gk.apps.passwordmanager.data.importing

import com.gk.apps.passwordmanager.data.credential.Credential
import java.io.InputStream
import java.util.UUID

object CsvParser {

    fun parseCsv(inputStream: InputStream): Result<List<Credential>> {
        val text = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        if (text.isBlank()) {
            return Result.failure(IllegalArgumentException("CSV file is empty"))
        }

        val rows = parseCsvRows(text)
        if (rows.isEmpty()) {
            return Result.failure(IllegalArgumentException("CSV file contains no valid rows"))
        }

        val headers = rows.first().map { it.trim().lowercase() }
        val nameIndex = headers.indexOf("name")
        val usernameIndex = headers.indexOf("username")
        val passwordIndex = headers.indexOf("password")

        if (nameIndex == -1 || usernameIndex == -1 || passwordIndex == -1) {
            return Result.failure(IllegalArgumentException("Missing required CSV header columns (name, username, password)"))
        }

        val dataRows = rows.drop(1).filter { row -> row.any { it.isNotBlank() } }
        if (dataRows.isEmpty()) {
            return Result.failure(IllegalArgumentException("CSV file contains no data entries"))
        }

        val parsedCredentials = mutableListOf<Credential>()
        val now = System.currentTimeMillis()

        for ((index, row) in dataRows.withIndex()) {
            val name = row.getOrNull(nameIndex)?.trim() ?: ""
            val username = row.getOrNull(usernameIndex)?.trim() ?: ""
            val password = row.getOrNull(passwordIndex) ?: ""

            if (name.isBlank() || username.isBlank() || password.isEmpty()) {
                return Result.failure(IllegalArgumentException("Row ${index + 2} contains blank required fields"))
            }

            parsedCredentials.add(
                Credential(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    username = username,
                    password = password,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }

        return Result.success(parsedCredentials)
    }

    private fun parseCsvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < text.length) {
            val c = text[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < text.length && text[i + 1] == '"') {
                        currentField.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    currentRow.add(currentField.toString())
                    currentField.clear()
                }
                (c == '\n' || (c == '\r' && i + 1 < text.length && text[i + 1] == '\n')) && !inQuotes -> {
                    if (c == '\r') i++
                    currentRow.add(currentField.toString())
                    currentField.clear()
                    if (currentRow.any { it.isNotBlank() }) {
                        rows.add(ArrayList(currentRow))
                    }
                    currentRow.clear()
                }
                c == '\r' && !inQuotes -> {
                    currentRow.add(currentField.toString())
                    currentField.clear()
                    if (currentRow.any { it.isNotBlank() }) {
                        rows.add(ArrayList(currentRow))
                    }
                    currentRow.clear()
                }
                else -> {
                    currentField.append(c)
                }
            }
            i++
        }

        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow)
            }
        }

        return rows
    }
}
