package com.amalkphilip.scrollbane.core.data.permissions

import android.content.Context
import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.PermissionsState
import com.amalkphilip.scrollbane.core.domain.repository.PermissionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidPermissionRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val checker: AndroidPermissionChecker,
    ) : PermissionRepository {
        override fun checkAll(): PermissionsState = checker.checkAll()

        override fun openPermissionSettings(permission: AppPermission) {
            val intent = checker.buildSettingsIntent(permission)
            context.startActivity(intent)
        }
    }
