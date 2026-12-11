package com.amalkphilip.scrollbane.blocker.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Telephony
import android.telecom.TelecomManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EssentialPackagesResolver
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        fun resolveEssentials(): Set<String> {
            val result = mutableSetOf<String>()

            runCatching {
                val telecom = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
                telecom.defaultDialerPackage?.let { result.add(it) }
            }

            runCatching {
                Telephony.Sms.getDefaultSmsPackage(context)?.let { result.add(it) }
            }

            runCatching {
                val homeIntent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
                val resolved = context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
                resolved?.activityInfo?.packageName?.let { result.add(it) }
            }

            return result
        }
    }
