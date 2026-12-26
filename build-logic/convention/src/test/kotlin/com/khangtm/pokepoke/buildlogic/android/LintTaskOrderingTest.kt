package com.khangtm.pokepoke.buildlogic.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LintTaskOrderingTest {

    @Test
    fun `test analyses read the module directory`() {
        listOf("lintAnalyzeDevDebugUnitTest", "lintAnalyzeDevDebugAndroidTest", "lintAnalyzeDebugTestFixtures")
            .forEach { assertTrue(it, readsModuleDirectory(it)) }
    }

    @Test
    fun `main analyses and other tasks are not ordered`() {
        listOf("lintAnalyzeDevDebug", "lintVitalAnalyzeQaRelease", "lintReportDevDebug", "testDevDebugUnitTest")
            .forEach { assertFalse(it, readsModuleDirectory(it)) }
    }

    @Test
    fun `tasks that write generated java are recognised`() {
        listOf(
            "kspProdDebugUnitTestKotlin",
            "kspDebugKotlin",
            "hiltAggregateDepsQaRelease",
            "hiltJavaCompileStgDebugUnitTest",
            "compileProdDebugJavaWithJavac",
            "generateDevDebugAndroidTestBuildConfig",
        ).forEach { assertTrue(it, writesJavaSources(it)) }
    }

    @Test
    fun `tasks that write no java are left alone`() {
        listOf("compileDevDebugKotlin", "generateDevDebugResources", "hiltSyncDevDebug", "lintAnalyzeDevDebugUnitTest")
            .forEach { assertFalse(it, writesJavaSources(it)) }
    }
}
