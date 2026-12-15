package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.TaskBreakdownCacheDao
import com.ardatuncay.focusassist.data.local.entity.TaskBreakdownCacheEntity
import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import com.ardatuncay.focusassist.domain.breakdown.MicroStep
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.util.Locale

/** Room'a bağımlı olmayan, bellekte tutan sahte DAO — saf JVM unit testi için. */
private class FakeCacheDao : TaskBreakdownCacheDao {
    private val store = mutableMapOf<String, TaskBreakdownCacheEntity>()

    override suspend fun find(key: String): TaskBreakdownCacheEntity? = store[key]

    override suspend fun upsert(entity: TaskBreakdownCacheEntity) {
        store[entity.normalizedTaskTitle] = entity
    }
}

private class CountingProvider(
    private val result: TaskBreakdownResult? = null,
    private val failure: Throwable? = null
) : TaskBreakdownProvider {
    var callCount = 0
        private set

    override suspend fun breakDown(taskTitle: String): TaskBreakdownResult {
        callCount++
        failure?.let { throw it }
        return result!!
    }
}

class TaskBreakdownRepositoryTest {

    private val cloudResult = TaskBreakdownResult(
        steps = listOf(MicroStep(1, "adım 1"), MicroStep(2, "adım 2")),
        source = BreakdownSource.CLOUD
    )

    @Test
    fun `second call for same task title does not call cloud provider again`() = runTest {
        val cloudProvider = CountingProvider(result = cloudResult)
        val repository = TaskBreakdownRepository(cacheDao = FakeCacheDao(), cloudProvider = cloudProvider)

        repository.getBreakdown("Bulaşıkları yıka")
        repository.getBreakdown("  bulaşıkları YIKA  ") // trim + lowercase sonrası aynı anahtar

        assertEquals(1, cloudProvider.callCount)
    }

    @Test
    fun `cached Turkish titles are readable after a device language change`() = runTest {
        val original = Locale.getDefault()
        val repository = TaskBreakdownRepository(FakeCacheDao(), CountingProvider(result = cloudResult))
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"))
            repository.getBreakdown("İş planı")
            Locale.setDefault(Locale.US)
            assertEquals(cloudResult, repository.findCached("  İŞ PLANI  "))
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun `cached result is returned unchanged on second call`() = runTest {
        val cloudProvider = CountingProvider(result = cloudResult)
        val repository = TaskBreakdownRepository(cacheDao = FakeCacheDao(), cloudProvider = cloudProvider)

        val first = repository.getBreakdown("Bulaşıkları yıka")
        val second = repository.getBreakdown("Bulaşıkları yıka")

        assertEquals(first, second)
    }

    @Test
    fun `cloud failure falls back to local provider silently`() = runTest {
        val cloudProvider = CountingProvider(failure = IOException("ağ hatası"))
        val repository = TaskBreakdownRepository(cacheDao = FakeCacheDao(), cloudProvider = cloudProvider)

        val result = repository.getBreakdown("Mutfağı temizle")

        assertEquals(BreakdownSource.LOCAL, result.source)
        assertEquals(1, cloudProvider.callCount)
    }

    @Test
    fun `no cloud provider configured goes straight to local`() = runTest {
        val repository = TaskBreakdownRepository(cacheDao = FakeCacheDao(), cloudProvider = null)

        val result = repository.getBreakdown("Market alışverişi yap")

        assertEquals(BreakdownSource.LOCAL, result.source)
    }

    @Test
    fun `allowCloud=false skips cloud provider even when configured (free tier gating, Faz 5)`() = runTest {
        val cloudProvider = CountingProvider(result = cloudResult)
        val repository = TaskBreakdownRepository(cacheDao = FakeCacheDao(), cloudProvider = cloudProvider)

        val result = repository.getBreakdown("Evrak işleri", allowCloud = false)

        assertEquals(BreakdownSource.LOCAL, result.source)
        assertEquals(0, cloudProvider.callCount)
    }

    @Test
    fun `allowCloud defaults to true for backward compatibility`() = runTest {
        val cloudProvider = CountingProvider(result = cloudResult)
        val repository = TaskBreakdownRepository(cacheDao = FakeCacheDao(), cloudProvider = cloudProvider)

        val result = repository.getBreakdown("Fatura öde")

        assertEquals(BreakdownSource.CLOUD, result.source)
        assertEquals(1, cloudProvider.callCount)
    }
}
