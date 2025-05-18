package com.example.rk_buildwithgrit.ui.home

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.rk_buildwithgrit.data.ActionItemDao // Or ActionItemRepository

class HomeViewModelFactory(
    private val application: Application,
    private val actionItemDao: ActionItemDao // Or ActionItemRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // Pass ActionItemRepository if HomeViewModel expects that
            return HomeViewModel(application /*, ActionItemRepository(actionItemDao) */) as T
            // If HomeViewModel directly takes actionItemDao (as in current HomeViewModel code):
            // return HomeViewModel(application, actionItemDao) as T
            // ---> My provided HomeViewModel code above assumes it creates its own repository.
            // For consistency with Tracker/Profile, better to pass repository.
            // Let's assume for now HomeViewModel still creates its own repo like current code.
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}