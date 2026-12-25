package com.khangtm.pokepoke.feature.favourite.impl.di

import javax.inject.Singleton
import org.junit.Assert.assertTrue
import org.junit.Test

class FavouriteDataModuleTest {

    @Test
    fun `every injection gets the same favourite repository, so logout waits for a change on its way`() {
        val binding = FavouriteDataModule::class.java.declaredMethods.single { it.name == "bindFavouriteRepository" }

        assertTrue(binding.isAnnotationPresent(Singleton::class.java))
    }
}
