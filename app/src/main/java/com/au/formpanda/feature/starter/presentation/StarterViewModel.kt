package com.au.formpanda.feature.starter.presentation

/*
 * Copyright (c) 2024 Qasim Abbasi
 */
import androidx.lifecycle.viewModelScope
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.login.presentation.model.UserLogin
import com.au.formpanda.feature.main.data.LocalDBDelegate
import com.au.formpanda.feature.starter.data.StarterDelegate
import com.au.formpanda.feature.starter.data.StarterRepository
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.network.response.SuccessResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StarterViewModel @Inject constructor(
    private val starterRepository: StarterRepository,
    private val localDBDelegate: LocalDBDelegate,
    private val starterDelegate: StarterDelegate
) : BaseViewModel(), LocalDBDelegate by localDBDelegate, StarterDelegate by starterDelegate {

    val loginUserResponseState = SingleLiveEvent<FetchState>()
    val getIdentifierResponseState = SingleLiveEvent<FetchState>()

    fun getLoginUserDetails(email: String, isRefresh: Boolean) {
        ioJob {
            if (isRefresh) {
                starterRepository.deleteLocalLoginUser()
            }

            val localLoginUserResponse = starterRepository.getLocalLoginUser(email = email)
            if (localLoginUserResponse != null) {
                loginUserResponseState.postValue(
                    FetchState.Success(
                        SuccessResponse(
                            data = localLoginUserResponse,
                            errors = null,
                            isSucceeded = true,
                            message = " ",
                            statusCode = 200
                        )
                    )
                )
                return@ioJob
            }
            doNetworkCallAsync {
                starterRepository.getLoginUserDetails()
            }.awaitForResult().onSuccessResult { loginUserResponse ->
                viewModelScope.launch {
                    loginUserResponse.data?.let {
                        starterRepository.saveUser(it)
                    }
                    loginUserResponseState.postValue(FetchState.Success(loginUserResponse))
                }
            }.onFailureResult { errorResponse ->
                loginUserResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }

    }

    fun getIdentifierList() {
        ioJob {
            doNetworkCallAsync {
                starterRepository.getIdentifier()
            }.awaitForResult().onSuccessResult { successResponse ->
                if (successResponse.isSucceeded && successResponse.statusCode == 200) {
                    val identifierList =
                        successResponse.data.safeCast<ArrayList<GetIdentifierResponse>>()
                    if (identifierList!!.isNotEmpty()) {
                        getIdentifierResponseState.postValue(FetchState.Success(identifierList))
                    }

                }
            }
        }
    }


    fun setLoginUser(login: UserLogin) {
        viewModelScope.launch {
            preferences.setLoginUser(userLogin = login)
        }

    }
}