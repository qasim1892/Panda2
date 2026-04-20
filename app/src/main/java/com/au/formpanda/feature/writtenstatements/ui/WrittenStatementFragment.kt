package com.au.formpanda.feature.writtenstatements.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.au.formpanda.BuildConfig
import com.au.formpanda.R
import com.au.formpanda.common.FetchState
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.showDialogFragment
import com.au.formpanda.extensions.showToast
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.presentation.model.StatementModel
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.ui.OtpDialogFragment
import com.au.formpanda.feature.writtenstatements.presentaion.WrittenStatementsViewmodel
import com.au.formpanda.feature.writtenstatements.presentaion.model.JobFieldKeys
import com.au.formpanda.feature.writtenstatements.presentaion.model.JobFieldModel
import com.au.formpanda.feature.writtenstatements.ui.widgets.ClickableAnnotatedText
import com.au.formpanda.feature.writtenstatements.ui.widgets.buildLinkAnnotatedString
import com.au.formpanda.interfaces.OtpDialogClickListener
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.OTP_AUTHORIZED
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.JobOwnerType
import com.au.formpanda.utils.enums.OtpRequestType
import com.au.formpanda.utils.enums.SignatureTypeKeys
import com.au.formpanda.utils.enums.SmsOtpType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

@AndroidEntryPoint
class WrittenStatementFragment : Fragment(), OtpDialogClickListener {

    private val args: WrittenStatementFragmentArgs by navArgs()
    private val writtenStatementsViewmodel: WrittenStatementsViewmodel by viewModels()
    private val statementListState = mutableStateOf<List<StatementModel?>>(emptyList())
    private val jobState = mutableStateOf<JobsListResponse?>(null)
    private val ownerNameState = mutableStateOf<String?>(null)
    val selectedOptions = mutableStateOf<Map<String, String>>(emptyMap())
    private var isSignatureDetails: Boolean = false
    private var signatureTypeId: Int = 0
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var jobTypeId = 0
    private var signatureTypeUserID = 0
    private var classTypeId = 0
    private var mobileNum = ""
    private var gridConnectionTypeId = 0
    private var label: String? = null
    private var isOtpVerified: Boolean? = false
    private lateinit var smsOtpType: SmsOtpType
    private var email: String? = null

    // Define handleOptionSelected here
    private fun handleOptionSelected(tagName: String, value: String) {
        // Handle the option selection logic here
        selectedOptions.value = selectedOptions.value.toMutableMap().apply {
            put(tagName, value)
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        statementListState.value = emptyList()
        jobState.value = null
        ownerNameState.value = null
        selectedOptions.value = emptyMap()
        lifecycleScope.launch(context = writtenStatementsViewmodel.coroutineContextProvider.main) {
            email = writtenStatementsViewmodel.email.first().safeUnwrap()
        }
        getArgument()
        setupObservers()

        if (signatureTypeId != 0 && jobTypeId != 0) {
            fetchData(writtenStatementId = signatureTypeId, jobTypeId = jobTypeId)
        }

        return ComposeView(requireContext()).apply {
            setContent {
                val listState by remember { statementListState }
                val jobState by remember { jobState }
                val ownerName by remember { ownerNameState }
                val selectedOptions = remember { selectedOptions }

                DynamicSignatureScreen(
                    signatureTypeId = signatureTypeId,
                    statementList = listState,
                    jobResponse = jobState,
                    ownerName = ownerName,
                    label = label,
                    gridConnectionTypeId = gridConnectionTypeId,
                    onBackPress = { backPressNavigator() },
                    onNavigateToWebView = { url ->
                        navigate(
                            WrittenStatementFragmentDirections.actionWrittenStatementFragmentToWebviewDialogFragment(
                                url = url
                            )
                        )
                    },
                    onNavigateToSignature = {

                        if (isConnectionOn(context = requireContext()) && isOtpVerified == false) {

                            when (signatureTypeId) {
                                SignatureTypeKeys.CLIENT_SIGNATURE.value -> {
                                    smsOtpType = SmsOtpType.CLIENT_SIGNATURE
                                }

                                SignatureTypeKeys.INSTALLER_SIGNATURE.value -> {
                                    smsOtpType = SmsOtpType.INSTALLER_SIGNATURE

                                }

                                SignatureTypeKeys.DESIGNER_SIGNATURE.value -> {
                                    smsOtpType = SmsOtpType.DESIGNER_SIGNATURE

                                }

                                SignatureTypeKeys.ELECTRICIAN_SIGNATURE.value -> {
                                    smsOtpType = SmsOtpType.ELECTRICIAN_SIGNATURE
                                }
                                SignatureTypeKeys.WITNESS_SIGNATURE.value -> {
                                    smsOtpType = SmsOtpType.WITNESS_SIGNATURE
                                }
                            }
                            showOtpDialog(smsOtpType = smsOtpType)
                        } else if (!isConnectionOn(context = requireContext()) && isOtpVerified == false) {
                            val isGridConnected =
                                selectedOptions.value["is_Grid_Connected"]?.toIntOrNull() == 1
                            val isDesignModified =
                                selectedOptions.value["is_Design_Modified"]?.toIntOrNull() == 1
                            val isThirdGroup =
                                selectedOptions.value["is_Third_Group"]?.toIntOrNull() == 1

                            navigationToSignatureFragment(
                                isOtpVerified = false,
                                gridConnectionTypeId = gridConnectionTypeId,
                                isGridConnected = isGridConnected,
                                isDesignModified = isDesignModified,
                                isThirdGroup = isThirdGroup
                            )
                        } else {
                            val isGridConnected =
                                selectedOptions.value["is_Grid_Connected"]?.toIntOrNull() == 1
                            val isDesignModified =
                                selectedOptions.value["is_Design_Modified"]?.toIntOrNull() == 1
                            val isThirdGroup =
                                selectedOptions.value["is_Third_Group"]?.toIntOrNull() == 1

                            navigationToSignatureFragment(
                                isOtpVerified = true,
                                gridConnectionTypeId = gridConnectionTypeId,
                                isGridConnected = isGridConnected,
                                isDesignModified = isDesignModified,
                                isThirdGroup = isThirdGroup
                            )
                        }
                    },
                    selectedOptions = selectedOptions,
                    onOptionSelected = ::handleOptionSelected
                )
            }
        }
    }

    private fun navigationToSignatureFragment(
        isOtpVerified: Boolean?,
        gridConnectionTypeId: Int,
        isGridConnected: Boolean,
        isDesignModified: Boolean,
        isThirdGroup: Boolean,
    ) {
        navigate(
            WrittenStatementFragmentDirections.actionWrittenStatementFragmentToSignatureFragment(
                jobId = jobId,
                isProfile = false,
                isOtpVerified = isOtpVerified.safeUnwrap(),
                signatureTypeId = signatureTypeId,
                signatureTypeUserID = signatureTypeUserID,
                isSignatureDetails = isSignatureDetails,
                templateId = jobChecklistTemplateItemID,
                ClassTypeId = classTypeId,
                mobileNumber = mobileNum.safeUnwrap(),
                isEmployee = false,
                gridConnectionTypeId = gridConnectionTypeId,
                isGridConnected = isGridConnected,
                isDesignModified = isDesignModified,
                isThirdGroup = isThirdGroup
            )
        )
    }

    private fun getArgument() {
        isSignatureDetails = args.isSignatureDetails
        signatureTypeUserID = args.signatureTypeUserID
        signatureTypeId = args.signatureTypeId
        jobId = args.jobId
        jobTypeId = args.jobTypeId
        classTypeId = args.ClassTypeId
        jobChecklistTemplateItemID = args.templateId
        mobileNum = args.mobileNum.safeUnwrap()
        label = args.label.safeUnwrap()
        isOtpVerified = args.isOtpVerified
    }

    fun setupObservers() {
        observe(
            writtenStatementsViewmodel.localWrittenStatementResponseState,
            ::localWrittenStatementResponse
        )
        observe(writtenStatementsViewmodel.jobByIdResponseState, ::jobByIdResponse)
    }

    private fun fetchData(writtenStatementId: Int, jobTypeId: Int) {
        getJobData()
        getWrittenStatementLocally(writtenStatementId = writtenStatementId, jobTypeId = jobTypeId)
    }

    private fun getJobData() {
        writtenStatementsViewmodel.getJobByJobId(
            jobId = jobId, viewModelScope = writtenStatementsViewmodel.viewModelScope
        )
    }

    private fun getWrittenStatementLocally(writtenStatementId: Int, jobTypeId: Int) {
        writtenStatementsViewmodel.getWrittenStatementLocally(
            writtenStatementId = writtenStatementId, jobTypeId = jobTypeId
        )
    }

    private fun localWrittenStatementResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                fetchState.data?.cast<List<StatementModel>> { response ->
                    statementListState.value = response.distinctBy { it.id }
                }
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun jobByIdResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val jobResponse = fetchState.data.safeCast<JobsListResponse>()
                val ownerName = if (jobResponse?.jobOwnerTypeId == JobOwnerType.INDIVIDUAL.value) {
                    jobResponse.fullName.safeUnwrap()
                } else {
                    jobResponse?.organizationName.safeUnwrap()
                }
                gridConnectionTypeId = jobResponse?.gridConnectionTypeId.safeUnwrap()
                jobState.value = jobResponse
                ownerNameState.value = ownerName
            }

            is FetchState.Failure -> Unit

            is FetchState.Loading -> Unit
        }
    }

    private fun showOtpDialog(smsOtpType: SmsOtpType) {
        sendSmsOtpApiCall(smsOtpType = smsOtpType, recipientNumber = mobileNum.safeUnwrap())
        val otpDialog = OtpDialogFragment()
        val bundle = Bundle()
        bundle.putString(Keys.OTP_TAG, Keys.OTP_SMS_TAG)
        bundle.putString(Keys.OTP_NUMBER, mobileNum)
        bundle.putBoolean(OTP_AUTHORIZED, true)
        childFragmentManager.showDialogFragment(
            dialogFragment = otpDialog,
            tag = getString(R.string.sign_otp),
            bundle = bundle,
            configureDialog = {
                otpDialog.setClickListener(this)
                otpDialog.setEmailOtpType(emailOtpType = null)
                otpDialog.setSmsOtpType(smsOtpType = smsOtpType)
            })
    }

    private fun sendSmsOtpApiCall(smsOtpType: SmsOtpType, recipientNumber: String) {
        writtenStatementsViewmodel.requestOtpAuthorized(
            viewModelScope = writtenStatementsViewmodel.viewModelScope,
            apiCallJobs = writtenStatementsViewmodel.apiCallJobs,
            requestOtpModel = RequestOtpModel(
                smsOtpType = smsOtpType.intValue,
                emailOtpType = null,
                email = email,
                mobileNo = recipientNumber,
                otpRequestType = OtpRequestType.MOBILE.intValue,
                connectingDeviceInfo = ConnectingDeviceInfo(
                    deviceID = requireContext().getAndroidId(),
                    deviceName = requireContext().getDeviceName()
                )
            ),
        )
    }


    private fun backPressNavigator() {
        val controller = findNavController()
        if (controller.currentBackStackEntry?.destination?.id == R.id.writtenStatementFragment) {
            controller.popBackStack()
        } else {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onOtpDialogClick(tag: String) {
        // Extract values from selectedOptions map
        val isGridConnected = selectedOptions.value["is_Grid_Connected"]?.toIntOrNull() == 1
        val isDesignModified = selectedOptions.value["is_Design_Modified"]?.toIntOrNull() == 1
        val isThirdGroup = selectedOptions.value["is_Third_Group"]?.toIntOrNull() == 1


        // Pass extracted values to navigation function
        navigationToSignatureFragment(
            isOtpVerified = true,
            gridConnectionTypeId = gridConnectionTypeId,
            isGridConnected = isGridConnected,
            isDesignModified = isDesignModified,
            isThirdGroup = isThirdGroup
        )
    }
}

@Composable
fun DynamicSignatureForm(
    elements: List<StatementModel?>,
    variables: Map<String, String>,
    values: MutableMap<String, Any>,
    selectedOptions: MutableState<Map<String, String>>, // Store all selected radio button values
    onOptionSelected: (String, String) -> Unit,
    isGridConnectionSet: MutableState<Boolean>
) {
    Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen._3sdp))) {
        elements.sortedBy { it?.order }.forEach { element ->
            RenderElement(
                element = element,
                variables = variables,
                values = values,
                selectedOptions = selectedOptions,
                onOptionSelected = onOptionSelected,
                isGridConnectionSet = isGridConnectionSet

            )
        }
    }
}

@Composable
fun CustomHeader(onBackPress: () -> Unit, label: String?) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = dimensionResource(R.dimen._100sdp))
    ) {
        BackHandler { onBackPress() }

        Image(
            painter = painterResource(id = R.drawable.main_toolbar_bg),
            contentDescription = stringResource(R.string.main_toolbar_image),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.matchParentSize()
        )

        Row(
            verticalAlignment = Alignment.Top, modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = dimensionResource(R.dimen._8sdp),
                    vertical = dimensionResource(R.dimen._8sdp)
                ), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onBackPress() },
                modifier = Modifier
                    .align(Alignment.Top)
                    .padding(top = dimensionResource(R.dimen._16sdp))

            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back_circle),
                    contentDescription = stringResource(R.string.back_button_desc),
                    tint = Color.Unspecified
                )
            }

            Text(
                text = label.safeUnwrap(),
                fontSize = dimensionResource(R.dimen._12ssp).value.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = dimensionResource(R.dimen._16sdp))
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun DynamicSignatureScreen(
    signatureTypeId: Int?,
    statementList: List<StatementModel?>,
    jobResponse: JobsListResponse?,
    ownerName: String?,
    label: String?,
    gridConnectionTypeId: Int?,
    selectedOptions: MutableState<Map<String, String>>, // Store all selected radio button values
    onOptionSelected: (String, String) -> Unit, // Function to handle option selection
    onBackPress: () -> Unit,
    onNavigateToWebView: (String) -> Unit,
    onNavigateToSignature: () -> Unit
) {
    val values = remember { mutableStateMapOf<String, Any>() }
    val isTermsConditionsAccepted = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val totalRadioButtonGroups = remember { mutableIntStateOf(0) }


    val textParts = listOf(
        stringResource(R.string.by_continuing_you_agree_to_our),
        stringResource(R.string.terms_condition),
        stringResource(R.string.and),
        stringResource(R.string.privacy_policy)
    )
    val links = mapOf(
        stringResource(R.string.terms_condition) to (BuildConfig.DELCARATION_URL + Utils.TERMS_CONDITIONS),
        stringResource(R.string.privacy_policy) to (BuildConfig.DELCARATION_URL + Utils.PRIVACY_POLICY)
    )
    val annotatedString = buildLinkAnnotatedString(
        textParts = textParts, links = links, linkColor = colorResource(R.color.link_color)
    )

    val isButtonEnabled = remember(signatureTypeId, selectedOptions.value) {
        derivedStateOf {
            when (signatureTypeId) {
                SignatureTypeKeys.CLIENT_SIGNATURE.value, SignatureTypeKeys.DESIGNER_SIGNATURE.value, SignatureTypeKeys.ELECTRICIAN_SIGNATURE.value, SignatureTypeKeys.INSTALLER_SIGNATURE.value,SignatureTypeKeys.WITNESS_SIGNATURE.value -> isTermsConditionsAccepted.value
                else -> false
            }
        }
    }

    val isGridConnectionSet = remember { mutableStateOf(false) }
    LaunchedEffect(statementList) {
        fun setDefaultDesignModified() {
            if (!selectedOptions.value.containsKey("is_Design_Modified")) {
                statementList.firstOrNull { it?.isRadioButton == true && it.tagName == "is_Design_Modified" }
                    ?.let { defaultOption ->
                        selectedOptions.value = selectedOptions.value.toMutableMap().apply {
                            put("is_Design_Modified", defaultOption.tagValue.orEmpty())
                        }
                    }
            }
        }

        val gridValue = when (gridConnectionTypeId) {
            1, 2 -> "1"
            3 -> "0"
            else -> null
        }.safeToString()
        if (selectedOptions.value["is_Grid_Connected"] != gridValue) {
            selectedOptions.value = selectedOptions.value.toMutableMap().apply {
                put("is_Grid_Connected", gridValue)
            }
            isGridConnectionSet.value = true
        }
        setDefaultDesignModified()
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .fillMaxWidth()
            .background(colorResource(R.color.white))
            .verticalScroll(rememberScrollState())
    ) {
        CustomHeader(onBackPress = onBackPress, label = label)
        WrittenStatementTitle()
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen._10sdp),
                    bottom = dimensionResource(R.dimen._5sdp)
                ),
            thickness = dimensionResource(R.dimen._1sdp),
            color = colorResource(R.color.grey_cc)
        )

        DynamicSignatureForm(
            elements = statementList,
            variables = createJobVariables(jobResponse, ownerName.safeUnwrap()),
            values = values,
            selectedOptions = selectedOptions,
            onOptionSelected = onOptionSelected,
            isGridConnectionSet = isGridConnectionSet
        )

        val radioButtonGroups =
            statementList.filter { it?.isRadioButton == true }.mapNotNull { it?.tagName }
                .distinct().size

        totalRadioButtonGroups.intValue = radioButtonGroups
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen._7sdp))
                .background(colorResource(R.color.white))
        ) {
            CustomCheckbox(
                checked = isTermsConditionsAccepted.value,
                onCheckedChange = { isTermsConditionsAccepted.value = it },
            )
            ClickableAnnotatedText(
                annotatedString = annotatedString, onNavigateToWebView = onNavigateToWebView
            )
        }

        Button(
            enabled = isTermsConditionsAccepted.value,
            colors = ButtonColors(
                containerColor = colorResource(R.color.primary),
                contentColor = Color.White,
                disabledContainerColor = colorResource(R.color.disabled_grey),
                disabledContentColor = Color.White
            ),
            onClick = {
                if (isButtonEnabled.value) {
                    onNavigateToSignature()
                } else {
                    val message=context.getString(R.string.please_select_anyone_of_the_options)
                    context.showToast(message)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen._50sdp))
                .padding(dimensionResource(R.dimen._10sdp)),
            shape = RoundedCornerShape(dimensionResource(R.dimen._8sdp)),
        ) {
            Text(
                text = context.getString(R.string.i_agree),
                color = colorResource(R.color.white),
                fontSize = dimensionResource(R.dimen._10ssp).value.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun WrittenStatementTitle() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                paddingValues = PaddingValues(
                    top = dimensionResource(R.dimen._10sdp),
                    bottom = dimensionResource(R.dimen._5sdp),
                    start = dimensionResource(R.dimen._5sdp),
                    end = dimensionResource(R.dimen._5sdp)
                )
            ), verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_notes),
            contentDescription = stringResource(id = R.string.ic_notes),
            tint = colorResource(R.color.black)
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen._3sdp)))
        Text(
            text = stringResource(id = R.string.written_statement),
            fontSize = dimensionResource(R.dimen._14ssp).value.sp,
            color = colorResource(R.color.black),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
    }
}


@Composable
fun CustomCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val iconResId: Int = if (checked) {
        R.drawable.checked_radio_button
    } else {
        R.drawable.unchecked_radio_btn
    }
    val painter = painterResource(id = iconResId)
    Image(
        painter = painter,
        contentDescription = stringResource(R.string.terms_and_conditions_check),
        modifier = Modifier.clickable { onCheckedChange(!checked) })
}

@Composable
fun RenderElement(
    element: StatementModel?,
    variables: Map<String, String>,
    values: MutableMap<String, Any>,
    selectedOptions: MutableState<Map<String, String>>, // Store all selected radio button values
    onOptionSelected: (String, String) -> Unit,// Function to handle option selection
    isGridConnectionSet: MutableState<Boolean>
) {
    val replacedText = replacePlaceholders(element?.text.orEmpty(), variables)
    val shouldSkipBullet = replacedText.trim().startsWith("»")

    if (element?.isRadioButton == true) {
        // Get current selection for this radio button group
        val currentSelection = selectedOptions.value[element.tagName]
        val isSelected = element.tagValue == currentSelection



        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = {
                    if (!isGridConnectionSet.value || element.tagName != "is_Grid_Connected") {
                        onOptionSelected(element.tagName.orEmpty(), element.tagValue.orEmpty())
                        values[element.tagName.toString()] = element.tagValue.orEmpty()
                    }
                },
                enabled = !(isGridConnectionSet.value && element.tagName == "is_Grid_Connected"), // Disable selection if already set
                colors = RadioButtonDefaults.colors(
                    selectedColor = colorResource(R.color.primary),
                    unselectedColor = Color.Gray,
                    disabledSelectedColor = Color.LightGray,
                    disabledUnselectedColor = Color.LightGray
                ),
                modifier = Modifier.padding(end = dimensionResource(R.dimen._5sdp))
            )

            Text(
                text = replacedText,
                fontSize = dimensionResource(R.dimen._12ssp).value.sp,
                color = if (isSelected) colorResource(R.color.primary) else Color.Gray,
                lineHeight = dimensionResource(R.dimen._14sdp).value.sp,
                modifier = Modifier
                    .clickable(
                        enabled = !(isGridConnectionSet.value && element.tagName == "is_Grid_Connected"), // Disable click when grid connection is set
                        onClick = {
                            if (!isGridConnectionSet.value || element.tagName != "is_Grid_Connected") {
                                onOptionSelected(
                                    element.tagName.orEmpty(), element.tagValue.orEmpty()
                                )
                                values[element.tagName.toString()] = element.tagValue.orEmpty()
                            }
                        })
                    .padding(vertical = dimensionResource(R.dimen._5sdp))
            )

        }
    } else {
        if (element?.tag == "li" && element.isRadioButton != true) {
            Row(
                verticalAlignment = Alignment.Top, modifier = Modifier.padding(
                    start = dimensionResource(R.dimen._5sdp), top = dimensionResource(R.dimen._2sdp)
                )
            ) {
                if (!shouldSkipBullet) {
                    Text(
                        text = "• ",
                        fontSize = dimensionResource(R.dimen._14ssp).value.sp,
                        color = colorResource(R.color.black)
                    )
                }

                Text(
                    text = replacedText,
                    lineHeight = dimensionResource(R.dimen._14sdp).value.sp,
                    fontSize = dimensionResource(R.dimen._10ssp).value.sp,
                    modifier = Modifier.padding(start = if (shouldSkipBullet) 0.dp else 4.dp),
                    color = colorResource(R.color.black)
                )
            }
        } else if (element?.tag in listOf("p", "h2", "ul")) {
            Text(
                text = replacedText,
                lineHeight = dimensionResource(R.dimen._14sdp).value.sp,
                fontSize = if (element?.tag == "h2") {
                    dimensionResource(R.dimen._12ssp).value.sp
                } else {
                    dimensionResource(
                        R.dimen._10ssp
                    ).value.sp
                },
                fontWeight = if (element?.tag == "h2") {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
                modifier = Modifier.padding(dimensionResource(R.dimen._5sdp)),
                color = colorResource(R.color.black)
            )
        }
    }
}

@Composable
fun replacePlaceholders(text: String, variables: Map<String, String>): AnnotatedString {
    val cleanedText =
        HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().replace("\n", " ")

    return buildAnnotatedString {
        var lastIndex = 0

        val placeholderRegex = "\\*\\*(.*?)\\*\\*".toRegex()

        placeholderRegex.findAll(cleanedText).forEach { matchResult ->
            val placeholder = matchResult.groups[1]?.value.orEmpty()

            // Append text before placeholder (unstyled)
            append(cleanedText.substring(lastIndex, matchResult.range.first))

            // Append styled placeholder text if found in variables
            variables[placeholder]?.let { value ->
                withStyle(
                    style = SpanStyle(
                        fontSize = dimensionResource(R.dimen._10ssp).value.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.black)
                    )
                ) {
                    append(value)
                }
            } ?: append(matchResult.value) // If no matching variable, keep original placeholder

            lastIndex = matchResult.range.last + 1
        }

        // Append remaining unprocessed text
        append(cleanedText.substring(lastIndex))
    }
}

fun createJobVariables(jobResponse: JobsListResponse?, ownerName: String): Map<String, String> {
    val batteries = jobResponse?.jobBattery ?: emptyList()
    val batteryBrand = batteries.joinToString(", ") { it.brand.safeUnwrap() }
    val batteryModel = batteries.joinToString(", ") { it.model.safeUnwrap() }
    val batterySeries = batteries.joinToString(", ") { it.series.safeUnwrap() }
    val batteryManufacturer = batteries.joinToString(", ") { it.manufacturer.safeUnwrap() }
    val batteryCount = batteries.sumOf { it.numberOfBattery.safeUnwrap() }
    val usablePowerOutput = String.format(Locale.US, "%.2f", batteries.sumOf { it.usablePowerOutput.safeUnwrap() })
    val nominalPowerOutput = String.format(Locale.US, "%.2f", batteries.sumOf { it.nominalPowerOutput.safeUnwrap() })
    return listOf(
        JobFieldModel(JobFieldKeys.OWNER_NAME, ownerName.safeUnwrap()),
        JobFieldModel(JobFieldKeys.SOLAR_COMPANY_NAME, jobResponse?.companyName.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.RESELLER_COMPANY_NAME, jobResponse?.resellerCompanyName.safeUnwrap()
        ),
        JobFieldModel(JobFieldKeys.DEEMING_PERIOD, jobResponse?.deemingPeriodName.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.INSTALLATION_DATE, jobResponse?.installationFormatedDate.safeUnwrap()
        ),
        JobFieldModel(JobFieldKeys.STC_AMOUNT, jobResponse?.stCvalue.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.SOLAR_RETAILER_ENTITY_NAME,
            jobResponse?.solarRetailerEntityName.safeUnwrap()
        ),
        JobFieldModel(
            JobFieldKeys.SYSTEM_TOTAL_RATED_OUTPUT_KW, jobResponse?.systemSize.safeUnwrap()
        ),
        JobFieldModel(JobFieldKeys.PANEL_BRAND, jobResponse?.panelBrand.safeUnwrap()),
        JobFieldModel(JobFieldKeys.PANEL_MODEL, jobResponse?.panelModel.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.NO_OF_PANELS, jobResponse?.numberOfPanel.safeUnwrap().toString()
        ),
        JobFieldModel(JobFieldKeys.INVERTER_BRAND, jobResponse?.inverterBrand.safeUnwrap()),
        JobFieldModel(JobFieldKeys.INVERTER_MODEL, jobResponse?.inverterModel.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.NO_OF_INVERTERS, jobResponse?.numberOfInverter.safeUnwrap().toString()
        ),
        JobFieldModel(JobFieldKeys.SYSTEM_BRAND, jobResponse?.systemBrand.safeUnwrap()),
        JobFieldModel(JobFieldKeys.SYSTEM_MODEL, jobResponse?.systemModel.safeUnwrap()),
        JobFieldModel(JobFieldKeys.INSTALLER_NAME, jobResponse?.installerName.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.INSTALLER_ACCREDITATION_NUMBER,
            jobResponse?.installerAsoAccreditionNo.safeUnwrap()
        ),
        JobFieldModel(
            JobFieldKeys.INSTALLER_ACCREDITATION_TYPE,
            jobResponse?.installerAccreditationType.safeUnwrap()
        ),
        JobFieldModel(
            JobFieldKeys.INSTALLATION_ADDRESS, jobResponse?.completeAddressInstallation.safeUnwrap()
        ),
        JobFieldModel(JobFieldKeys.DESIGNER_NAME, jobResponse?.designerName.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.DESIGNER_ACCREDITATION_NUMBER,
            jobResponse?.designerAsoAccreditionNo.safeUnwrap()
        ),
        JobFieldModel(
            JobFieldKeys.DESIGNER_ACCREDITATION_TYPE,
            jobResponse?.designerAccreditationType.safeUnwrap()
        ),
        JobFieldModel(JobFieldKeys.ELECTRICIAN_NAME, jobResponse?.electricianName.safeUnwrap()),
        JobFieldModel(
            JobFieldKeys.NO_OF_SYSTEM_SHW, jobResponse?.numberOfSystem.safeUnwrap().toString()
        ),
        JobFieldModel(
            JobFieldKeys.SOLAR_COMPANY_REPRESENTATIVE_NAME,
            jobResponse?.companyRepresentativeName.safeUnwrap()
        ),
        JobFieldModel(JobFieldKeys.RETAILER_ABN, jobResponse?.abnNumber.safeUnwrap()),
        JobFieldModel(JobFieldKeys.BATTERY_BRAND, batteryBrand),
        JobFieldModel(JobFieldKeys.BATTERY_MODEL, batteryModel),
        JobFieldModel(JobFieldKeys.BATTERY_SERIES, batterySeries),
        JobFieldModel(JobFieldKeys.BATTERY_MANUFACTURER, batteryManufacturer),
        JobFieldModel(JobFieldKeys.NO_OF_BATTERIES, batteryCount.toString()),
        JobFieldModel(JobFieldKeys.BATTERY_USABLE_POWER_OUTPUT, usablePowerOutput),
        JobFieldModel(JobFieldKeys.BATTERY_NOMINAL_POWER_OUTPUT, nominalPowerOutput),

        ).associate { it.key to (it.value ?: "") }
}
