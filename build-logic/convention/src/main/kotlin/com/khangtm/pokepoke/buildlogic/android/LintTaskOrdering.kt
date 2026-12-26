package com.khangtm.pokepoke.buildlogic.android

import org.gradle.api.Project

/**
 * Lint phân tích test (unit test / androidTest / testFixtures) không bao giờ chạy trong lúc module đang sinh
 * code (docs/design/build.md §9a).
 *
 * Lý do: model lint của các phân tích này không có source set main nào; lint 32.5.2 (AGP 9.5.2) khi đó lấy
 * **cả thư mục module** làm source root Java (`UastEnvironment.Module`), nên đọc mọi file `.java` dưới `build/`,
 * kể cả code KSP / Hilt của variant khác đang bị xóa và ghi lại → lint crash lúc được lúc không.
 * Không có DSL để giới hạn source root, nên chỉ còn cách xếp thứ tự. `mustRunAfter` không kéo thêm task nào.
 */
internal fun Project.orderTestLintAfterSourceGeneration() {
    val generators = tasks.named { writesJavaSources(it) }
    tasks.named { readsModuleDirectory(it) }.configureEach { mustRunAfter(generators) }
}

/** `lintAnalyze<Variant>{UnitTest,AndroidTest,TestFixtures}`. Phân tích main có source root riêng, không cần. */
internal fun readsModuleDirectory(taskName: String): Boolean =
    taskName.startsWith("lintAnalyze") && TEST_ANALYSIS_SUFFIXES.any { taskName.endsWith(it) }

/** Task ghi file `.java` vào `build/generated/`: KSP, Hilt, javac (annotation processor), BuildConfig. */
internal fun writesJavaSources(taskName: String): Boolean =
    SOURCE_GENERATOR_NAMES.any { it.matches(taskName) }

private val TEST_ANALYSIS_SUFFIXES = listOf("UnitTest", "AndroidTest", "TestFixtures")

private val SOURCE_GENERATOR_NAMES = listOf(
    Regex("ksp.*Kotlin"),
    Regex("hiltAggregateDeps.+"),
    Regex("hiltJavaCompile.+"),
    Regex("compile.*JavaWithJavac"),
    Regex("generate.*BuildConfig"),
)
