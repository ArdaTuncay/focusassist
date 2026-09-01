package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.DistractorAppDao
import com.ardatuncay.focusassist.data.local.entity.DistractorAppEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Room'a bağımlı olmayan, bellekte tutan sahte DAO — saf JVM unit testi için. */
private class FakeDistractorAppDao : DistractorAppDao {
    private val state = MutableStateFlow<List<DistractorAppEntity>>(emptyList())

    override fun observeAll(): Flow<List<DistractorAppEntity>> = state.asStateFlow()

    override suspend fun getPackageNames(): List<String> = state.value.map { it.packageName }

    override suspend fun getLabel(packageName: String): String? =
        state.value.firstOrNull { it.packageName == packageName }?.label

    override suspend fun insert(app: DistractorAppEntity) {
        state.value = state.value.filterNot { it.packageName == app.packageName } + app
    }

    override suspend fun deleteByPackageName(packageName: String) {
        state.value = state.value.filterNot { it.packageName == packageName }
    }
}

class DistractorAppRepositoryTest {

    @Test
    fun `selecting an app persists it and it is returned by getPackageNames`() = runTest {
        val repository = DistractorAppRepository(FakeDistractorAppDao())

        repository.setSelected("com.instagram.android", "Instagram", selected = true)

        assertEquals(setOf("com.instagram.android"), repository.getPackageNames())
        assertEquals("Instagram", repository.getLabel("com.instagram.android"))
    }

    @Test
    fun `deselecting an app removes it`() = runTest {
        val repository = DistractorAppRepository(FakeDistractorAppDao())
        repository.setSelected("com.instagram.android", "Instagram", selected = true)

        repository.setSelected("com.instagram.android", "Instagram", selected = false)

        assertTrue(repository.getPackageNames().isEmpty())
        assertNull(repository.getLabel("com.instagram.android"))
    }

    @Test
    fun `multiple apps can be selected independently`() = runTest {
        val repository = DistractorAppRepository(FakeDistractorAppDao())

        repository.setSelected("com.instagram.android", "Instagram", selected = true)
        repository.setSelected("com.google.android.youtube", "YouTube", selected = true)

        assertEquals(
            setOf("com.instagram.android", "com.google.android.youtube"),
            repository.getPackageNames()
        )
    }
}
