package com.khangtm.pokepoke.core.securestorage.impl

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.khangtm.pokepoke.core.securestorage.api.SecureStorage
import com.khangtm.pokepoke.core.securestorage.api.SecureStorageFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private const val SECURE_PREFIX = "secure_"
private const val STORE_FILE_EXTENSION = ".preferences_pb"
private val VALID_NAME = Regex("[A-Za-z0-9_.-]+")

/**
 * The encrypted storages of the app, encrypted with a key of the Android Keystore. Keep one per app (a file allows a single
 * active instance); [context] is the application context.
 */
fun SecureStorageFactory(context: Context, dispatcher: CoroutineDispatcher): SecureStorageFactory =
    SecureStorageFactoryImpl(
        File(context.filesDir, "datastore"),
        CoroutineScope(SupervisorJob() + dispatcher),
        TinkAeadProvider(context),
    )

/**
 * One DataStore file `secure_<name>.preferences_pb` per name, in the same directory as `:core:storage` (which
 * skips the `secure_` files). DataStore allows a single active instance per file, so instances are cached by name.
 */
internal class SecureStorageFactoryImpl(
    private val directory: File,
    private val scope: CoroutineScope,
    private val aeadProvider: AeadProvider,
) : SecureStorageFactory {

    private val storages = ConcurrentHashMap<String, SecureStorageImpl>()

    override fun create(name: String): SecureStorage {
        require(VALID_NAME.matches(name)) { "Invalid store name '$name'" }
        return storages.computeIfAbsent(name) {
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) {
                File(directory, "$SECURE_PREFIX$name$STORE_FILE_EXTENSION")
            }
            SecureStorageImpl(name, dataStore, aeadProvider)
        }
    }

    override fun storeNames(): List<String> =
        directory.listFiles().orEmpty()
            .map { it.name }
            .filter { it.startsWith(SECURE_PREFIX) && it.endsWith(STORE_FILE_EXTENSION) }
            .map { it.removePrefix(SECURE_PREFIX).removeSuffix(STORE_FILE_EXTENSION) }
            .sorted()
}
