package utils

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Duration
import java.util.Arrays
import java.util.concurrent.Executors

fun interface Task {
    suspend fun run(vararg args: Any): Any
}

fun interface WorkerStrategy {
    fun desiredWorkers(step: Int): Int
}

class FixedWorkerStrategy(
    val workers: Int
): WorkerStrategy {
    override fun desiredWorkers(step: Int): Int {
        return workers
    }
}
class RampUpStrategy(
    private val maxWorkers: Int,
    private val warmupSteps: Int
) : WorkerStrategy {
    override fun desiredWorkers(step: Int): Int {
        if (maxWorkers <= 0) return 0
        if (warmupSteps <= 0) return maxWorkers
        val s = (step + 1).coerceAtMost(warmupSteps)
        return ((s.toDouble() / warmupSteps) * maxWorkers)
            .coerceIn(1.0, maxWorkers.toDouble()).toInt()
    }
}

class TaskRunner(
    private val scope: CoroutineScope,
    private val strategy: WorkerStrategy,
    private val stepInterval: Duration = Duration.ofMillis(500),
    channelCapacity: Int = 64 // backpressure buffer
) {
    private val tasks = Channel<Task>(capacity = channelCapacity)
    private val jobsMutex = Mutex()
    private val workerJobs = mutableListOf<Job>()
    private var controller: Job? = null

    // Submit API
    suspend fun submit(task: Task) {
        tasks.send(task) // suspends when buffer full; no loss, no dupes
    }

    suspend fun submitAll(items: Iterable<Task>) {
        for (t in items) tasks.send(t)
    }

    fun trySubmit(task: Task): Boolean = tasks.trySend(task).isSuccess

    fun start() {
        if (controller?.isActive == true) return
        // Immediately align workers to initial desired count
        scaleTo(strategy.desiredWorkers(0))
        controller = scope.launch(CoroutineName("controller")) {
            var step = 1
            while (isActive) {
                scaleTo(strategy.desiredWorkers(step))
                step++
                delay(stepInterval.toMillis())
            }
        }
    }

    suspend fun stop() {
        // Stop controller
        controller?.cancelAndJoin()
        controller = null

        // Close channel to signal completion to workers
        tasks.close()

        // Join all workers
        val snapshot = jobsMutex.withLock { workerJobs.toList() }
        snapshot.joinAll()

        jobsMutex.withLock { workerJobs.clear() }
    }

    private fun scaleTo(target: Int) {
        scope.launch {
            jobsMutex.withLock {
                val current = workerJobs.size
                when {
                    target > current -> repeat(target - current) { spawnWorkerLocked() }
                    target < current -> {
                        val n = current - target
                        val toCancel = workerJobs.takeLast(n)
                        toCancel.forEach { it.cancel() }
                        // Remove them from the list
                        workerJobs.removeAll(toCancel.toSet())
                    }
                }
            }
        }
    }

    private suspend fun spawnWorkerLocked() {
        val id = workerJobs.size + 1
        val job = scope.launch(CoroutineName("worker-$id")) {
            try {
                for (task in tasks) {
                    try {
                        task.run("worker-$id")
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Throwable) {
                        // log if needed
                    }
                }
            } catch (_: ClosedReceiveChannelException) {
                // channel closed; exit
            }
        }
        workerJobs.add(job)
    }
}
fun main() = runBlocking {
    val runnerScope = CoroutineScope(SupervisorJob() + Executors.newFixedThreadPool(2).asCoroutineDispatcher())
    val runner = TaskRunner(
        scope = runnerScope,
        strategy = FixedWorkerStrategy(2),
        stepInterval = Duration.ofMillis(250),
        channelCapacity = 64
    )

    runner.start()

    // Produce tasks
    val producer = launch {
        (1..20).map { i ->
            Task { args ->
                delay((50L..200L).random())
                println("Task $i done on ${Thread.currentThread().name} (${args.contentToString()})")
            }
        }.forEach { t -> runner.submit(t) }
    }

    producer.join()

    // Allow in-flight tasks to finish, then stop
    runner.stop()
}