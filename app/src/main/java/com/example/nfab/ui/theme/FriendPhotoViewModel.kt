package com.example.nfab.ui.theme

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nfab.api.FriendResponse
import com.example.nfab.api.FriendsApi
import com.example.nfab.utils.uriToPhotoPart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

data class FriendPhotoUiState(
    val friend: FriendResponse? = null,
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
    val photoVersion: Long = 0L
)

class FriendPhotoViewModel(
    private val friendsApi: FriendsApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendPhotoUiState())
    val uiState: StateFlow<FriendPhotoUiState> = _uiState.asStateFlow()

    fun setFriend(friend: FriendResponse) {
        _uiState.update { it.copy(friend = friend, errorMessage = null) }
    }

    fun uploadPhoto(context: Context, friendId: Int, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, errorMessage = null) }

            val partResult = withContext(Dispatchers.IO) {
                uriToPhotoPart(context, uri, friendId)
            }

            val part = partResult.getOrElse { err ->
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        errorMessage = err.message ?: "Impossible de préparer la photo"
                    )
                }
                return@launch
            }

            try {
                val updatedFriend = withContext(Dispatchers.IO) {
                    friendsApi.uploadFriendPhoto(friendId, part)
                }
                _uiState.update {
                    it.copy(
                        friend = updatedFriend,
                        isUploading = false,
                        errorMessage = null,
                        photoVersion = System.currentTimeMillis()
                    )
                }
            } catch (e: HttpException) {
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        errorMessage = "Erreur serveur (${e.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        errorMessage = e.message ?: "Erreur réseau lors de l'envoi"
                    )
                }
            }
        }
    }
}