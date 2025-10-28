//package com.example.smartpillsystem.ui.utils
//
//import android.Manifest
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.net.ConnectivityManager
//import androidx.annotation.RequiresPermission
//import com.example.smartpillsystem.ui.data.repository.ReminderRepository
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//
//class NetworkReceiver : BroadcastReceiver() {
//    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
//    override fun onReceive(context: Context, intent: Intent?) {
//        if (isNetworkAvailable(context)) {
//            val db = AppDatabase.getDatabase(context)
//            val repo = ReminderRepository(db.reminderDao())
//
//            val session = SessionManager(context)
//            val patientId = session.getPatientId()
//
//            if (patientId != -1) {
//                CoroutineScope(Dispatchers.IO).launch {
//                    repo.fetchReminders(patientId = patientId, context = context)
//                }
//            }
//        }
//    }
//
//    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
//    private fun isNetworkAvailable(context: Context): Boolean {
//        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
//        return cm.activeNetworkInfo?.isConnectedOrConnecting == true
//    }
//}
