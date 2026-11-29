package ai.accesspower.mobile
import java.util.concurrent.TimeUnit
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.RejectedExecutionException
class BackendCoordinator : AutoCloseable {
 private val executor = ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,ArrayBlockingQueue<Runnable>(8))
 fun submit(task: () -> Unit): Boolean = try { executor.execute { try { task() } catch(e: InterruptedException) { Thread.currentThread().interrupt() } }; true } catch(e: RejectedExecutionException) { false }
 override fun close() { executor.shutdownNow() }
}
