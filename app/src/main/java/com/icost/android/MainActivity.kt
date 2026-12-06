package com.icost.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icost.android.ui.AppRoot
import com.icost.android.ui.theme.IcostTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppVm = viewModel()
            IcostTheme(vm.settings.themeColor, vm.settings.darkMode) {
                AppRoot(vm)
            }
        }
    }
}

@Composable
private fun Root(vm: AppVm) {
    AppRoot(vm)
}
