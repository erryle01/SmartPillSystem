package com.example.smartpillsystem.ui.data.api

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley

object ApiClient {

    @Volatile
    private var requestQueue: RequestQueue? = null

    /**
     * Returns the singleton RequestQueue instance.
     * Initializes it if it doesn't exist.
     */
    fun getInstance(context: Context): RequestQueue {
        return requestQueue ?: synchronized(this) {
            requestQueue ?: Volley.newRequestQueue(context.applicationContext).also {
                requestQueue = it
            }
        }
    }

    /**
     * Adds a request to the global RequestQueue.
     */
    fun <T> addToRequestQueue(context: Context, request: Request<T>) {
        getInstance(context).add(request)
    }
}
