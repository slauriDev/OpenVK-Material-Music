package org.slauridev.openvkmaterialmusic.data

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * Rejects HTTP requests while offline mode is enabled.
 */
class OfflineNetworkInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (OfflineModeManager.isEnabled()) {
            throw IOException("Сетевые запросы отключены: включён офлайн-режим")
        }

        return chain.proceed(chain.request())
    }
}
