package com.khangtm.pokepoke.buildlogic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** Mỗi việc một package con; package khai báo trong file trùng với thư mục (Kotlin không tự kiểm tra). */
class PackageLayoutTest {

    private val root = File("src/main/kotlin")
    private val base = File(root, "com/khangtm/pokepoke/buildlogic")

    @Test
    fun `no source file sits directly in the root or plugin package`() {
        assertEquals(emptyList<String>(), listOf(base, File(base, "plugin")).flatMap { it.listFiles().orEmpty().toList() }.filter { it.isFile }.map { it.name })
    }

    @Test
    fun `the declared package matches the folder`() {
        val files = root.walkTopDown().filter { it.extension == "kt" }.toList()
        assertEquals(true, files.isNotEmpty())
        val wrong = files.filter { file ->
            val expected = file.parentFile.relativeTo(root).path.replace(File.separatorChar, '.')
            file.useLines { lines -> lines.first { it.startsWith("package ") } } != "package $expected"
        }
        assertEquals(emptyList<String>(), wrong.map { it.path })
    }
}
