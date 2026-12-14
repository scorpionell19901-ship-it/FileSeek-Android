package com.fileseek.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import com.fileseek.app.search.FileIndexer
import com.fileseek.app.settings.AppSettings
import com.fileseek.app.util.StoragePermission
import com.fileseek.app.watch.LiveFileWatcher
import com.fileseek.app.worker.IndexWorker
import com.fileseek.app.worker.OcrWorker
import com.fileseek.app.search.TextExtractor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * نقطة دخول التطبيق:
 *  - @HiltAndroidApp يولّد مكوّن Hilt الجذري.
 *  - Configuration.Provider يهيّئ WorkManager مع HiltWorkerFactory.
 *  - مراقب الملفات الحي يعمل فقط والتطبيق في المقدمة (ProcessLifecycleOwner).
 */
@HiltAndroidApp
class FileSeekApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var indexer: FileIndexer
    @Inject lateinit var watcher: LiveFileWatcher
    @Inject lateinit var settings: AppSettings

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(base)
        com.fileseek.app.i18n.AppLocale.init(base)
    }

    override fun onCreate() {
        super.onCreate() // Hilt يحقن الحقول هنا
        TextExtractor.attach(this) // تهيئة PdfBox مؤجلة لأول استخدام (بطيئة، ولا يجوز أن تعمل على الخيط الرئيسي)
        ProcessLifecycleOwner.get().lifecycle.addObserver(watcher)
        // كل ما يلمس القرص أو WorkManager يعمل في الخلفية حتى يظهر أول إطار فوراً
        CoroutineScope(Dispatchers.Default).launch {
            IndexWorker.schedule(this@FileSeekApp)
            OcrWorker.schedulePeriodic(this@FileSeekApp, requireCharging = settings.ocrOnlyWhileCharging)
            if (StoragePermission.hasAllFilesAccess(this@FileSeekApp)) indexer.warmUp()
        }
    }
}
