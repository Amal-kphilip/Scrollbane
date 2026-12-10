package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.PermissionsState

interface PermissionRepository {
    fun checkAll(): PermissionsState

    fun openPermissionSettings(permission: AppPermission)
}
