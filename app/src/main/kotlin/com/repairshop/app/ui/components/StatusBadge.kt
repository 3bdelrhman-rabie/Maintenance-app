package com.repairshop.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.repairshop.app.ui.theme.StatusCancelled
import com.repairshop.app.ui.theme.StatusCompleted
import com.repairshop.app.ui.theme.StatusDelivered
import com.repairshop.app.ui.theme.StatusInProgress
import com.repairshop.app.ui.theme.StatusPending
import com.repairshop.core.domain.model.ServiceStatus

@Composable
fun StatusBadge(
    status: ServiceStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, label) = when (status) {
        ServiceStatus.PENDING -> StatusPending to "قيد الانتظار"
        ServiceStatus.IN_PROGRESS -> StatusInProgress to "جاري العمل"
        ServiceStatus.COMPLETED -> StatusCompleted to "مكتمل"
        ServiceStatus.DELIVERED -> StatusDelivered to "تم التسليم"
        ServiceStatus.CANCELLED -> StatusCancelled to "ملغي"
    }

    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
