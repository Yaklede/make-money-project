package reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class RemindWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
  override suspend fun doWork(): Result {
    // TODO show a minimal notification; kept empty to fit skeleton
    return Result.success()
  }
}

