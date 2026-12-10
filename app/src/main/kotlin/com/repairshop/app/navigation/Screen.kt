package com.repairshop.app.navigation

sealed class Screen(val route: String) {
    data object ServiceRecordList : Screen("service_record_list")
    data object ServiceRecordDetail : Screen("service_record_detail/{recordId}") {
        fun createRoute(recordId: Long) = "service_record_detail/$recordId"
    }
    data object ServiceRecordForm : Screen("service_record_form?recordId={recordId}") {
        fun createRoute(recordId: Long? = null): String {
            return if (recordId != null) {
                "service_record_form?recordId=$recordId"
            } else {
                "service_record_form"
            }
        }
    }
    data object Expenses : Screen("expenses")
}
