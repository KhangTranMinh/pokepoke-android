package com.khangtm.pokepoke.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Automated rule 14 of docs/design/layers.md §5: in `:feature:*:impl`, `:business:domain` and `:business:data` every
 * production file is in the folder of its kind (layers.md §1.3), and `:business:*` holds only the models of
 * [BUSINESS_MODELS] (layers.md §1.1).
 */
class PackageStructureRulesTest {

    private val files: List<SourceFile> by lazy {
        Konsist.scopeFromProduction().files
            .filter { "/src/main/" in it.path }
            .filter { MODULE.containsMatchIn(it.projectPath) }
            .map { it.toSourceFile() }
    }

    @Test
    fun `scope finds every kind of file of the repo`() {
        // Guards against a rule that passes only because Konsist read nothing.
        val declarations = files.flatMap { it.declarations }
        listOf("UseCase", "Repository", "RepositoryImpl", "Api", "Dto", "Dao", "Database", "ViewModel", "UiState").forEach { suffix ->
            assertTrue("Konsist found no *$suffix", declarations.any { it.name.endsWith(suffix) })
        }
        assertTrue("Konsist found no domain model", declarations.any { it.isModel })
        assertTrue("Konsist found no @Entity", declarations.any { "Entity" in it.annotations })
        assertTrue("Konsist found no file of business/domain", files.any { it.path.startsWith("/business/domain/") })
        assertTrue("Konsist found no file of business/data", files.any { it.path.startsWith("/business/data/") })
    }

    @Test
    fun `rule 14 - every file is in the folder of its kind`() {
        val violations = files.flatMap { file -> violations(file).map { "${file.path}: $it" } } +
            files.groupBy { it.path.substringBefore("/src/") }
                .flatMap { (module, files) -> screenFolderViolations(files).map { "$module: $it" } }
        if (violations.isNotEmpty()) {
            fail("layers.md §5 rule 14: package structure\n" + violations.joinToString("\n") { "  - $it" })
        }
    }

    @Test
    fun `rule 14 accepts the files of the structure`() {
        listOf(
            feature("domain/usecase", "LoginUseCase", Kind.INTERFACE),
            feature("domain/repository", "AuthRepository", Kind.INTERFACE),
            feature("data/repository", "AuthRepositoryImpl"),
            feature("data/remote", "AuthApi", Kind.INTERFACE),
            feature("data/remote", "UserDto", Kind.MODEL),
            feature("data/local", "QueuedEventDao", Kind.INTERFACE),
            feature("data/local", "Row", annotations = listOf("Entity")),
            feature("domain/model", "Quiz", Kind.MODEL),
            feature("domain", "UsageRecorder"),
            feature("presentation", "LoginViewModel"),
            feature("presentation", "LoginScreen", Kind.NONE),
            feature("presentation/components", "Logo", Kind.NONE),
            feature("presentation/login", "LoginViewModel"),
            feature("presentation/login/components", "Logo", Kind.NONE),
            feature("navigation", "AuthInterceptor"),
            business("domain", "pokemon/usecase", "SearchPokemonUseCase", Kind.INTERFACE),
            business("domain", "pokemon", "PokemonFormat"),
            business("data", "pokemon/local", "PokemonDao", Kind.INTERFACE),
        ).forEach { assertEquals(it.path, emptyList<String>(), violations(it)) }
    }

    @Test
    fun `rule 14 reports a class in the wrong folder`() {
        listOf(
            feature("domain", "LoginUseCase", Kind.INTERFACE),
            feature("data/repository", "LoginUseCaseImpl"),
            feature("domain", "AuthRepository", Kind.INTERFACE),
            feature("data", "AuthRepositoryImpl"),
            feature("data/local", "AuthApi", Kind.INTERFACE),
            feature("data/repository", "UserDto", Kind.MODEL),
            feature("data/remote", "QueuedEventDao", Kind.INTERFACE),
            feature("data/remote", "Row", annotations = listOf("Entity")),
            feature("data", "SessionCache"),
            feature("domain", "Quiz", Kind.MODEL),
            feature("domain/repository", "Refresh", Kind.MODEL),
            feature("domain/helpers", "Helper"),
            feature("presentation/components", "LoginUiState", Kind.MODEL),
            feature("presentation/login/components", "LoginUiState", Kind.MODEL),
            feature("navigation", "LoginScreen", Kind.NONE),
            feature("presentation/login/widgets", "Logo", Kind.NONE),
            feature("misc", "Helper"),
            business("domain", "usecase", "SearchPokemonUseCase", Kind.INTERFACE),
            business("data", "pokemon", "PokemonMappers", Kind.NONE),
            business("data", "pokemon/db", "PokemonDatabase"),
        ).forEach { assertTrue("not reported: ${it.path}", violations(it).isNotEmpty()) }
    }

    @Test
    fun `rule 14 reports a model in business that belongs to a feature`() {
        listOf(
            business("domain", "favourite/usecase", "RemoveFavouriteUseCase", Kind.INTERFACE),
            business("domain", "favourite/model", "FavouriteEntry", Kind.MODEL),
            business("data", "favourite/local", "FavouriteDao", Kind.INTERFACE),
            business("data", "credit/repository", "CreditRepositoryImpl"),
            business("data", "network", "BackendErrorCodeParser"),
        ).forEach { file ->
            assertTrue("not reported: ${file.path}", violations(file).any { it.startsWith(":business:* holds only") })
        }
    }

    @Test
    fun `rule 14 reports a folder that does not match the package`() {
        val file = feature("domain/model", "Quiz", Kind.MODEL)
        val moved = file.copy(path = file.path.replace("/domain/model/", "/domain/"))
        assertEquals(listOf("folder does not match package ${file.packageName}"), violations(moved))
    }

    @Test
    fun `rule 14 - screen folders only in a feature with several screens`() {
        val root = feature("presentation", "LoginScreen", Kind.NONE)
        val rootComponent = feature("presentation/components", "Logo", Kind.NONE)
        val login = feature("presentation/login", "LoginScreen", Kind.NONE)
        val loginComponent = feature("presentation/login/components", "Logo", Kind.NONE)
        val signUp = feature("presentation/signup", "SignUpScreen", Kind.NONE)

        assertEquals(emptyList<String>(), screenFolderViolations(listOf(root, rootComponent)))
        assertEquals(emptyList<String>(), screenFolderViolations(listOf(login, loginComponent, signUp, rootComponent)))
        assertEquals(1, screenFolderViolations(listOf(login, loginComponent)).size)
        assertEquals(1, screenFolderViolations(listOf(root, login, signUp)).size)
    }

    private enum class Kind { CLASS, INTERFACE, MODEL, NONE }

    private data class Declaration(val name: String, val isInterface: Boolean, val isModel: Boolean, val annotations: List<String>)

    /** [path] is relative to the repo, [name] has no `.kt`. */
    private data class SourceFile(val path: String, val name: String, val packageName: String, val declarations: List<Declaration>)

    /** One screen: its files are directly in `presentation/`. Several: one folder each, only shared `components/` beside them. */
    private fun screenFolderViolations(module: List<SourceFile>): List<String> {
        val folders = module.mapNotNull { file ->
            val rest = PACKAGE.matchEntire(file.packageName)?.groups?.get("rest")?.value.orEmpty().split('.')
            if (rest.first() == "presentation") rest.getOrNull(1).orEmpty() else null
        }.toSet()
        val screens = folders - setOf("", COMPONENTS)
        return when {
            screens.size == 1 -> listOf("only one screen: put presentation/${screens.single()} directly in presentation")
            screens.isNotEmpty() && "" in folders -> listOf("several screens: files directly in presentation belong in a screen folder")
            else -> emptyList()
        }
    }

    private fun violations(file: SourceFile): List<String> = buildList {
        if (!file.path.endsWith("/" + file.packageName.replace('.', '/') + "/" + file.name + ".kt")) {
            add("folder does not match package ${file.packageName}")
        }
        val match = PACKAGE.matchEntire(file.packageName)
        if (match == null) {
            add("unknown package ${file.packageName}")
            return@buildList
        }
        val businessModule = match.groups["business"]?.value
        val rest = match.groups["rest"]?.value.orEmpty().split('.').filter { it.isNotEmpty() }
        // `<layer>/<folders>`; in :business:* the module is the layer and the first folder is the model.
        val (layer, folders) = when {
            businessModule == null -> rest.firstOrNull().orEmpty() to rest.drop(1)
            rest.firstOrNull() in BUSINESS_PLATFORM -> rest.first() to rest.drop(1)
            else -> businessModule to rest.drop(1).also { if (rest.isEmpty()) add("a file of :business:* belongs to a model folder") }
        }
        if (businessModule != null && rest.isNotEmpty() && rest.first() !in BUSINESS_PLATFORM + BUSINESS_MODELS) {
            add(":business:* holds only ${BUSINESS_MODELS.joinToString()}: ${rest.first()} belongs to its feature")
        }
        val folder = folders.joinToString("/")
        val location = if (folder.isEmpty()) layer else "$layer/$folder"
        when (layer) {
            "domain" -> if (folder !in DOMAIN_FOLDERS) add("unknown folder $location")
            "data" -> if (folder !in DATA_FOLDERS) add("must be in data/remote, data/local or data/repository, not $location")
            "presentation" -> if (!SCREEN_FOLDER.matches(folder)) add("must be in presentation[/<screen>][/components], not $location")
            else -> if (layer !in PLATFORM) add("unknown folder $location")
        }
        fun require(expected: String, what: String) {
            if (location != expected) add("$what belongs in $expected, not $location")
        }
        fun requireScreen(what: String) {
            if (layer != "presentation" || folders.size > 1 || folder == COMPONENTS) {
                add("$what belongs in presentation[/<screen>], not $location")
            }
        }
        file.declarations.forEach { declaration ->
            val name = declaration.name
            when {
                name.endsWith("UseCase") || name.endsWith("UseCaseImpl") -> require("domain/usecase", name)
                name.endsWith("RepositoryImpl") -> require("data/repository", name)
                name.endsWith("Repository") && declaration.isInterface -> require("domain/repository", name)
                name.endsWith("Api") && declaration.isInterface -> require("data/remote", name)
                name.endsWith("Dto") || name.endsWith("Dtos") -> require("data/remote", name)
                declaration.annotations.any { it in ROOM_ANNOTATIONS } ||
                    ROOM_SUFFIXES.any { name.endsWith(it) } -> require("data/local", name)
                VIEW_SUFFIXES.any { name.endsWith(it) } -> requireScreen(name)
                declaration.isModel && layer == "domain" && folder !in MODEL_FOLDERS ->
                    add("model $name belongs in domain/model (or in the file of its use case), not $location")
            }
        }
        if (SCREEN_FILE_SUFFIXES.any { file.name.endsWith(it) }) requireScreen("${file.name}.kt")
    }

    private fun KoFileDeclaration.toSourceFile(): SourceFile {
        val classes = classes().filter { it.isTopLevel }.map { declaration ->
            Declaration(
                name = declaration.name,
                isInterface = false,
                isModel = declaration.hasDataModifier || declaration.hasEnumModifier || declaration.hasSealedModifier,
                annotations = declaration.annotations.map { it.name },
            )
        }
        val interfaces = interfaces().filter { it.isTopLevel }.map { declaration ->
            Declaration(
                name = declaration.name,
                isInterface = true,
                isModel = declaration.hasSealedModifier,
                annotations = declaration.annotations.map { it.name },
            )
        }
        val objects = objects().filter { it.isTopLevel }.map { declaration ->
            Declaration(declaration.name, isInterface = false, isModel = false, annotations = declaration.annotations.map { it.name })
        }
        return SourceFile(
            path = projectPath,
            name = name,
            packageName = packagee?.name.orEmpty(),
            declarations = classes + interfaces + objects,
        )
    }

    private fun feature(folder: String, name: String, kind: Kind = Kind.CLASS, annotations: List<String> = emptyList()) =
        sample("feature/auth/impl", "com.khangtm.pokepoke.feature.auth.impl", folder, name, kind, annotations)

    private fun business(module: String, folder: String, name: String, kind: Kind = Kind.CLASS) =
        sample("business/$module", "com.khangtm.pokepoke.business.$module", folder, name, kind, emptyList())

    private fun sample(
        module: String,
        basePackage: String,
        folder: String,
        name: String,
        kind: Kind,
        annotations: List<String>,
    ): SourceFile {
        val packageName = "$basePackage.${folder.replace('/', '.')}"
        val declarations = if (kind == Kind.NONE) {
            emptyList()
        } else {
            listOf(Declaration(name, kind == Kind.INTERFACE, kind == Kind.MODEL, annotations))
        }
        return SourceFile("/$module/src/main/kotlin/${packageName.replace('.', '/')}/$name.kt", name, packageName, declarations)
    }

    private companion object {
        val MODULE = Regex("""^/(feature/[^/]+/impl|business/(domain|data))/""")
        val PACKAGE = Regex(
            """com\.khangtm\.pokepoke\.(?:feature\.[a-z]+\.impl|business\.(?<business>domain|data))(?:\.(?<rest>.+))?""",
        )
        val DOMAIN_FOLDERS = setOf("", "model", "usecase", "repository")
        val MODEL_FOLDERS = setOf("model", "usecase")
        val DATA_FOLDERS = setOf("remote", "local", "repository")
        const val COMPONENTS = "components"
        val SCREEN_FOLDER = Regex("""([a-z]+(/components)?)?""")

        /** Folders of a feature that are not a layer. A new one is added here and to layers.md §1.3. */
        val PLATFORM = setOf(
            "di", "navigation", "google", "network", "trigger", "message", "notification", "topic", "platform", "locale",
        )
        val BUSINESS_PLATFORM = setOf("di")
        /** Models many features use (layers.md §1.1). Anything else lives in the feature that owns it. */
        val BUSINESS_MODELS = setOf("pokemon")
        val ROOM_ANNOTATIONS = setOf("Dao", "Database", "Entity")
        val ROOM_SUFFIXES = listOf("Dao", "Database", "Entity")
        val VIEW_SUFFIXES = listOf("ViewModel", "UiState", "UiAction")
        val SCREEN_FILE_SUFFIXES = listOf("Screen", "Route", "Previews")
    }
}
