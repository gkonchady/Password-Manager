package com.gk.apps.passwordmanager.data.importing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class CsvParserTest {

    @Test
    fun `valid UTF-8 CSV parses name, username, and password`() {
        val csvText = """
            name,username,password
            Example Account,user@example.com,ExamplePassword
            Demo Account,demo@example.com,DemoPassword
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csvText.toByteArray(Charsets.UTF_8))
        val result = CsvParser.parseCsv(inputStream)

        assertTrue(result.isSuccess)
        val credentials = result.getOrThrow()
        assertEquals(2, credentials.size)

        assertEquals("Example Account", credentials[0].name)
        assertEquals("user@example.com", credentials[0].username)
        assertEquals("ExamplePassword", credentials[0].password)

        assertEquals("Demo Account", credentials[1].name)
        assertEquals("demo@example.com", credentials[1].username)
        assertEquals("DemoPassword", credentials[1].password)
    }

    @Test
    fun `quoted fields with escaped quotes and commas are preserved`() {
        val csvText = """
            name,username,password
            "Account, Inc.",user@test.com,"Pass""123!"
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csvText.toByteArray(Charsets.UTF_8))
        val result = CsvParser.parseCsv(inputStream)

        assertTrue(result.isSuccess)
        val credentials = result.getOrThrow()
        assertEquals(1, credentials.size)

        assertEquals("Account, Inc.", credentials[0].name)
        assertEquals("user@test.com", credentials[0].username)
        assertEquals("Pass\"123!", credentials[0].password)
    }

    @Test
    fun `extra columns are ignored`() {
        val csvText = """
            name,username,password,url,notes
            Google,user@google.com,pass123,https://google.com,some notes
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csvText.toByteArray(Charsets.UTF_8))
        val result = CsvParser.parseCsv(inputStream)

        assertTrue(result.isSuccess)
        val credentials = result.getOrThrow()
        assertEquals(1, credentials.size)
        assertEquals("Google", credentials[0].name)
    }

    @Test
    fun `missing required header column fails import`() {
        val csvText = """
            title,login,password
            App,user,pass
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csvText.toByteArray(Charsets.UTF_8))
        val result = CsvParser.parseCsv(inputStream)

        assertTrue(result.isFailure)
    }

    @Test
    fun `blank required field in row fails entire import`() {
        val csvText = """
            name,username,password
            Valid Account,user@valid.com,Pass123!
            ,user@invalid.com,Pass123!
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csvText.toByteArray(Charsets.UTF_8))
        val result = CsvParser.parseCsv(inputStream)

        assertTrue(result.isFailure)
    }
}
