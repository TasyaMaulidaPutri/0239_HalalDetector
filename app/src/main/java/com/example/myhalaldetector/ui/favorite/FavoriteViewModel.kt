package com.example.myhalaldetector.ui.favorite

import com.example.myhalaldetector.data.local.ImageStorage
import com.example.myhalaldetector.data.repository.HistoryRepository
import com.example.myhalaldetector.ui.history.ScanListViewModel

/**
 * ViewModel halaman Favorit (F4).
 * Memakai logika yang sama dengan Riwayat, tetapi hanya riwayat dengan is_favorite = true.
 */
class FavoriteViewModel(
    repository: HistoryRepository,
    imageStorage: ImageStorage,
) : ScanListViewModel(repository, imageStorage, favoritesOnly = true)