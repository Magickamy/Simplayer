package com.magickamy.simplayer

import com.eygraber.uri.Uri
import com.magickamy.simplayer.domain.data.model.intent.GenericIntent
import com.magickamy.simplayer.viewModel.SharedViewModel
import org.koin.mp.KoinPlatform.getKoin

fun handleIosUrl(url: String) {
    getKoin().get<SharedViewModel>().setIntent(GenericIntent(data = Uri.parse(url)))
}
