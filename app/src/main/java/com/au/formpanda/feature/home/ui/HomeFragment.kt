/*
 * Copyright (c) Qasim Abbasi 2023.
 */
package com.au.formpanda.feature.home.ui

import android.text.Editable
import android.view.View
import android.widget.EditText
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.BuildConfig
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.custemviews.MultiTextWatcher
import com.au.formpanda.databinding.FragmentHomeBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.convertDatesToDisplayFormat
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getFormattedDateRange
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.handleDeviceId
import com.au.formpanda.extensions.initializePieChart
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.roundToOneDecimalPlace
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setBackgroundTint
import com.au.formpanda.extensions.setGoneOrVisible
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.showConfirmationAlertDialog
import com.au.formpanda.extensions.showDialogFragment
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.home.data.model.JobsListRequest
import com.au.formpanda.feature.home.data.model.NavigationItemModel
import com.au.formpanda.feature.home.presentation.HomeViewModel
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse
import com.au.formpanda.feature.home.ui.adapter.JobsAdapter
import com.au.formpanda.feature.home.ui.adapter.NavigationMenuAdapter
import com.au.formpanda.feature.home.ui.filter.DashBoardFilterFragment
import com.au.formpanda.feature.home.ui.filter.JobFilter
import com.au.formpanda.feature.linkeddevices.ui.ActiveDevicesBottomSheet
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.main.MainActivity
import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import com.au.formpanda.interfaces.JobsItemClickListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.OnDialogClickListener
import com.au.formpanda.interfaces.RangePickerListener
import com.au.formpanda.interfaces.SearchCallback
import com.au.formpanda.interfaces.SearchJobClickListener
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.RecyclerTouchListener
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.DISPLAY_DATE_FORMAT
import com.au.formpanda.utils.Utils.END_DATE
import com.au.formpanda.utils.Utils.JOB_STATUS_LIST
import com.au.formpanda.utils.Utils.JOB_TYPE_LIST
import com.au.formpanda.utils.Utils.START_DATE
import com.au.formpanda.utils.Utils.YY_MM_DD_FORMAT
import com.au.formpanda.utils.Utils.hideKeyboard
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.JobStatusKeys
import com.au.formpanda.utils.enums.JobTypeKeys
import com.au.formpanda.utils.enums.NotificationCategory
import com.au.formpanda.utils.enums.SidebarMenuKeys
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.formatter.IValueFormatter
import com.github.mikephil.charting.utils.ViewPortHandler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>(R.layout.fragment_home),
    SwipeRefreshLayout.OnRefreshListener, IValueFormatter, RangePickerListener, OnClickListener,
    JobsItemClickListener, OnDialogClickListener, SearchJobClickListener, SearchCallback {

    private val homeViewModel: HomeViewModel by viewModels()
    private lateinit var jobsAdapter: JobsAdapter
    private var jobFilter: JobFilter? = null
    private var endDate: String? = null
    private var startDate: String? = null
    private var notificationList: List<Notification> = arrayListOf()
    private lateinit var navigationAdapter: NavigationMenuAdapter
    private var job: Job? = null
    private var jobsList: List<JobsListResponse>? = null
    private var userId: Int = 0

    @Inject
    lateinit var navItems: ArrayList<NavigationItemModel>

    override fun init() {
        val (startDate, endDate) = getFormattedDateRange()
        updateDates(startDate = startDate.safeUnwrap(), endDate = endDate.safeUnwrap())

    }

    private fun serviceCallback(): ServiceCallback? {
        return activity as? ServiceCallback
    }

    override fun onBind() {
        lifecycleScope.launch(homeViewModel.coroutineContextProvider.io) {
            userId = homeViewModel.getUserId()
            fetchData()
        }
        updateVisitStatusListener()
        requestPermissions()
        setAdapters()
        initViews()
        setupNavigationMenu()
        dateRangeSelectors()
        performSearch()
        setDateRanges(startDate = startDate, endDate = endDate)
    }

    private fun initViews() {
        val listener = this
        val userName = homeViewModel.getUserName()
        val profileImage = homeViewModel.getSelfieImage()
        val accreditationNum = homeViewModel.getAccreditationNumber()
        setProfileStatus(
            isPending = homeViewModel.isProfilePending(),
            isVerified = homeViewModel.isProfileVerified()
        )
        binding?.contentHome?.apply {
            layoutHeader.profileImage = profileImage
            layoutHeader.profilePlaceholder = R.drawable.profile_placeholder
            this.jobAdapter = jobsAdapter
            layoutHeader.clickListener = listener
            clickListener = listener
            homeSwipeRefresh.setOnRefreshListener(listener)
            if (layoutPieChart.isInflated.not()) {
                layoutPieChart.viewStub?.inflate()
            }
        }
        binding?.apply {
            navAdapter = navigationAdapter
            binding?.navAdapter = navAdapter
            header.layoutProfile.profileImage = profileImage
            header.layoutProfile.userName = userName
            header.layoutProfile.userRole = accreditationNum
            header.layoutProfile.profilePlaceholder = R.drawable.profile_placeholder
            header.clickListener = listener
            header.layoutProfile.clickListener = listener
            clickListener = listener
        }
    }

    private fun setProfileStatus(
        isPending: Boolean, isVerified: Boolean
    ) {
        if (isVerified) {
            setProfileStatusTheme(
                backgroundColorResId = R.color.green_color,
                drawableResId = R.drawable.ic_tick,
                borderColor = R.color.primary_light_dark
            )
        } else if (isPending) {
            setProfileStatusTheme(
                backgroundColorResId = R.color.orange,
                drawableResId = R.drawable.ic_pending,
                borderColor = R.color.orange
            )
        } else {
            setProfileStatusTheme(
                backgroundColorResId = R.color.red,
                drawableResId = R.drawable.ic_unvarified,
                borderColor = R.color.red
            )
        }
    }

    private fun setProfileStatusTheme(
        backgroundColorResId: Int, drawableResId: Int, borderColor: Int
    ) {
        binding?.apply {
            contentHome.layoutHeader.imgProfile.borderColor =
                ContextCompat.getColor(requireContext(), borderColor)
            contentHome.layoutHeader.imgVerify.setImageResource(drawableResId)
            contentHome.layoutHeader.imgVerify.setBackgroundTint(colorRes = backgroundColorResId)
            header.layoutProfile.imgProfile.borderColor =
                ContextCompat.getColor(requireContext(), borderColor)
            header.layoutProfile.imgVerify.setImageResource(drawableResId)
            header.layoutProfile.imgVerify.setBackgroundTint(colorRes = backgroundColorResId)
        }

    }

    private fun fetchData() {
        if (START_DATE.isNotEmpty() && END_DATE.isNotEmpty()) {
            startDate = START_DATE
            endDate = END_DATE
            updateDates(startDate = startDate.safeUnwrap(), endDate = endDate.safeUnwrap())

        } else {
            val (startDate, endDate) = getFormattedDateRange()
            updateDates(startDate = startDate.safeUnwrap(), endDate = endDate.safeUnwrap())
        }
        homeViewModel.getOpenJobs(
            viewModelScope = homeViewModel.viewModelScope, userId = userId
        )
        updateDates(startDate = startDate, endDate = endDate)
        homeViewModel.getWrittenStatement(isRefresh = false)
        homeViewModel.getOverallProgress(isRefresh = false)
        if (isConnectionOn(context = requireContext())) {
            getNotifications(isRefresh = true)
        } else {
            getNotifications(isRefresh = false)
        }

    }

    private fun setAdapters() {
        jobsAdapter = JobsAdapter(itemsClickListener = this)
        navigationAdapter = NavigationMenuAdapter(items = navItems, currentPos = 0)
    }

    fun startServiceIfTableNotEmpty() {
        homeViewModel.areTablesNotEmpty { isNotEmpty ->
            serviceCallback()?.shouldStartService(shouldStart = isNotEmpty)
        }
    }

    override fun setupObservers() {
        observe(singleLiveEvent = homeViewModel.serverJobsResponseState, ::serverJobsResponse)
        observe(singleLiveEvent = homeViewModel.localJobsByDateResponseState, ::jobsByDateResponse)
        observe(singleLiveEvent = homeViewModel.notificationResponseState, ::notificationResponse)
        observe(singleLiveEvent = homeViewModel.overallProgressState, ::overallProgressResponse)
        observe(singleLiveEvent = homeViewModel.openJobsResponseState, ::openJobsResponse)
        observe(singleLiveEvent = homeViewModel.jobTypeResponseState, ::jobTypesResponse)
        observe(singleLiveEvent = homeViewModel.searchJobsResponseState, ::searchResponse)
    }

    private fun updateVisitStatusListener() {
        homeViewModel.updateVisitStatus.observe(viewLifecycleOwner) { isVisitUpdated ->
            if (isVisitUpdated) {
                getSelectedDateOpenJobs(
                    startDate = startDate, endDate = endDate
                )
            }
        }
    }

    private fun getNotifications(isRefresh: Boolean) {
        homeViewModel.getNotifications(
            viewModelScope = homeViewModel.viewModelScope,
            apiCallJobs = homeViewModel.apiCallJobs,
            isRefresh = isRefresh,
            notificationRequestModel = NotificationRequestModel(
                id = 0, category = NotificationCategory.NOTIFICATION.value, userId = userId
            )
        )
    }

    private fun serverJobsResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                getSelectedDateOpenJobs(
                    startDate = startDate.safeUnwrap(), endDate = endDate.safeUnwrap()
                )
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopLoaders()
                setupEmptyJobState()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun searchResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                if (fetchState.data != null) {
                    fetchState.data.cast<List<JobsListResponse>> { jobsResponse ->
                        jobFilter = jobsResponse.let { jobFilterList ->
                            binding?.contentHome?.tvLoadJob?.let { noDataTextView ->
                                JobFilter(
                                    adapter = jobsAdapter,
                                    originalList = jobFilterList,
                                    noDataTextView = noDataTextView,
                                    searchCallback = this@HomeFragment
                                )
                            }
                        }
                    }
                } else {
                    setupEmptyJobState()
                }
            }

            is FetchState.Failure -> Unit

            is FetchState.Loading -> Unit
        }

    }

    private fun jobsByDateResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                fetchState.data?.cast<List<JobsListResponse>> { response ->
                    if (JOB_STATUS_LIST?.isNotEmpty() == true && JOB_TYPE_LIST?.isNotEmpty() == true) {
                        onFilterApply(
                            jobStatusList = JOB_STATUS_LIST.safeUnwrap(),
                            jobTypeList = JOB_TYPE_LIST.safeUnwrap()
                        )
                    }
                    setupJobs(jobsResponse = response.safeCast<List<JobsListResponse>>())
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopLoaders()
            }

            is FetchState.Loading -> Unit
        }

    }

    private fun jobTypesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                if (fetchState.data != null) {
                    fetchState.data.cast<List<JobsListResponse>> { response ->
                        setupJobs(jobsResponse = response.safeCast<List<JobsListResponse>>())
                    }
                } else {
                    setupEmptyJobState()
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopLoaders()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun setupJobs(jobsResponse: List<JobsListResponse>?) {
        val listSize = jobsResponse?.size.safeUnwrap()
        if (listSize > 0) {
            val jobsList = jobsResponse?.sortedByDescending { it.jobId }
            this.jobsList = jobsList
            binding?.contentHome?.apply {
                jobsCount = listSize.toStringOrEmpty()
                recyclerViewJobs.layoutManager?.scrollToPosition(0)
                recyclerViewJobs.visible()
                tvLoadJob.gone()
                tvCount.visible()
                jobsAdapter.setItems(newJobsList = jobsList.safeUnwrap())
                stopLoaders()
                showPullToRefresh(show = false)
            }
        } else {
            setupEmptyJobState()
            showPullToRefresh(show = true)
        }
        startServiceIfTableNotEmpty()
    }

    private fun overallProgressResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                fetchState.data?.cast<OverallProgressResponse> { response ->
                    val completedJobsPer = response.completedJobPercentage?.roundToOneDecimalPlace()
                    val openJobsPer = response.openJobPercentage?.roundToOneDecimalPlace()
                    setupPieChart(
                        completedJobColor = ContextCompat.getColor(
                            requireContext(), R.color.green_color
                        ),
                        openJobColor = ContextCompat.getColor(
                            requireContext(), R.color.purple
                        ),
                        completedJobPercentage = completedJobsPer.safeUnwrap(),
                        openJobPercentage = openJobsPer.safeUnwrap(),
                    )
                }
            }

            is FetchState.Failure -> {
                stopLoaders()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun openJobsResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val jobsResponse = fetchState.data?.safeCast<List<JobsListResponse>>()
                if (jobsResponse?.size.safeUnwrap() > 0) {
                    updateDates(
                        startDate = startDate, endDate = endDate.safeUnwrap()
                    )
                    getSelectedDateOpenJobs(
                        startDate = startDate, endDate = endDate
                    )
                } else {
                    getJobs(
                        jobStatus = listOf(JobStatusKeys.ALL_STATUSES.value),
                        jobType = listOf(JobTypeKeys.ALL_TYPES.value),
                    )
                }
            }

            is FetchState.Failure -> {
                stopLoaders()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun notificationResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<NotificationResponse>> { response ->
                    if (response.isSucceeded) {
                        val notificationResponse = response.data.safeCast<NotificationResponse>()
                        notificationList = emptyList()
                        notificationList = notificationResponse?.notification.safeUnwrap()
                        setNotifications(notificationResponse?.totalUnreadNotification)

                    }
                }
            }

            is FetchState.Failure -> Unit

            is FetchState.Loading -> Unit
        }
    }

    private fun setNotifications(totalUnreadNotification: Int?) {
        if (totalUnreadNotification.safeUnwrap() > 0) {
            binding?.contentHome?.layoutHeader?.apply {
                tvNotification.visible()
                tvNotification.setSafeText("$totalUnreadNotification")
            }
        }
    }

    private fun showDateRangePicker() {
        navigate(
            HomeFragmentDirections.actionHomeFragmentToDateRangePickerDialog(
                startDate = startDate.safeUnwrap(), endDate = endDate.safeUnwrap()
            )
        )
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun showPullToRefresh(show: Boolean) {
        binding?.contentHome?.apply {
            if (show) {
                pullHint.visible()
                imageviewRefresh.visible()
            } else {
                pullHint.gone()
                imageviewRefresh.gone()
            }
        }
    }

    private fun startShimmer() {
        binding?.contentHome?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
            tvJobTitle.invisible()
            tvCount.invisible()
            layoutDateRange.root.invisible()
            imgCalendarPicker.invisible()
            mainNestedScroll.invisible()
        }
    }

    private fun stopShimmer() {
        binding?.contentHome?.apply {
            shimmerLayout.shimmerEffect.gone()
            llSearch.visible()
            imgFilters.visible()
            imgCalendarPicker.visible()
            tvJobTitle.visible()
            mainNestedScroll.visible()
            layoutDateRange.root.visible()
            shimmerLayout.shimmerEffect.stopShimmer()
        }
    }

    private fun performSearch() {
        binding?.contentHome?.apply {
            clearIcon.setOnClickListener {
                clearSearch()
            }
            searchEditText.let { searchJobTextWatcher.registerEditText(it) }

        }
    }

    private fun getJobs(
        jobStatus: List<Int>? = listOf(0), jobType: List<Int>? = listOf(0)
    ) {
        try {
            startShimmer()
            clearSearch()
            homeViewModel.getServerJobsList(
                viewModelScope = homeViewModel.viewModelScope,
                apiCallJobs = homeViewModel.apiCallJobs,
                userId = userId,
                jobsListRequest = JobsListRequest(
                    isDeleted = false,
                    jobStatus = jobStatus,
                    jobType = jobType,
                    installerId = userId,
                )
            )
        } catch (ex: Exception) {
            logCrashlytics(
                throwable = ex,
                tag = "getJobs",
                message = "getJobs calling failed"
            )
        }
    }

    private fun getSelectedDateOpenJobs(
        startDate: String?,
        endDate: String?,
    ) {
        try {
            startShimmer()
            homeViewModel.getOpenJobsByDate(
                viewModelScope = homeViewModel.viewModelScope,
                startDate = startDate!!.substring(0, 10),
                endDate = endDate!!.substring(0, 10),
                userId = userId
            )
        } catch (ex: Exception) {
            logCrashlytics(
                throwable = ex,
                tag = "getSelectedDateOpenJobs",
                message = "Get selected date open jobs failed"
            )
        }
    }

    private fun dateRangeSelectors() {
        Utils.dateRangeSelectors = { startDate, endDate ->
            setRangeView(startDate = startDate, endDate = endDate)
            START_DATE = startDate
            END_DATE = endDate
        }
    }

    private fun setRangeView(startDate: String?, endDate: String?) {
        updateDates(startDate = startDate, endDate = endDate)
        setDateRanges(startDate = startDate, endDate = endDate)
        getSelectedDateOpenJobs(startDate = startDate, endDate = endDate)
    }

    private val searchJobTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            if (s != null) {
                if (s.length.safeUnwrap() > 0) {
                    homeViewModel.searchJobs(
                        viewModelScope = homeViewModel.viewModelScope,
                        query = s.safeToString(),
                        userId = userId
                    )
                    jobFilter?.filter(s)
                    binding?.contentHome?.clearIcon?.visible()
                } else {
                    binding?.contentHome?.clearIcon?.gone()
                    getSelectedDateOpenJobs(
                        startDate = startDate.safeUnwrap(),
                        endDate = endDate.safeUnwrap(),
                    )
                }
            }
        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })

    private fun setupPieChart(
        completedJobColor: Int,
        openJobColor: Int,
        completedJobPercentage: Double,
        openJobPercentage: Double,
    ) {
        val pieChart = binding?.root?.findViewById<PieChart>(R.id.piepieChart)
        val pieChartLayout = binding?.root?.findViewById<LinearLayoutCompat>(R.id.layout_pieChart)
        val jobStatusList = mutableListOf<String>()
        val jobUnitsList = mutableListOf<Double>()
        val jobColorsList = mutableListOf<Int>()
        if (completedJobPercentage != 0.0) {
            jobStatusList.add(getString(R.string.completed))
            jobUnitsList.add(completedJobPercentage)
            jobColorsList.add(completedJobColor)
        }

        if (openJobPercentage != 0.0) {
            jobStatusList.add(getString(R.string.status_new))
            jobUnitsList.add(openJobPercentage)
            jobColorsList.add(openJobColor)
        }

        if (jobUnitsList.isEmpty()) {
            pieChartLayout?.gone()
            binding?.contentHome?.tvTitleChart?.invisible()
        } else {
            pieChart?.initializePieChart(
                jobStatus = jobStatusList.toTypedArray(),
                jobUnits = jobUnitsList.toDoubleArray(),
                iValueFormatter = this@HomeFragment,
                completedJobColor = jobColorsList[0],
                openJobColor = if (jobColorsList.size > 1) jobColorsList[1] else jobColorsList[0]
            )
        }
    }

    private fun navigateToProfile() {
        navigate(HomeFragmentDirections.actionHomeFragmentToProfileFragment(isHome = true))
    }

    private fun setupEmptyJobState() {
        stopLoaders()
        binding?.contentHome?.apply {
            recyclerViewJobs.gone()
            tvLoadJob.visible()
            tvCount.gone()
            tvLoadJob.setSafeText(getString(R.string.no_job_found))
        }
    }

    private fun logoutAlertDialog() {
        requireContext().showConfirmationAlertDialog(
            title = resources.getString(R.string.logout_dialog_title),
            message = resources.getString(R.string.logout_dialog_message),
            icon = R.drawable.form_panda_logo,
            positiveButtonText = getString(R.string.yes),
            negativeButtonText = getString(R.string.no),
            onPositiveClick = {
                logoutApiCall(deviceId = requireContext().getAndroidId())
                delayOnLifecycle(
                    delayInMs = 1000L,
                    coroutineContext = homeViewModel.coroutineContextProvider.main,
                    block = {
                        (activity as MainActivity).clearData()
                    })
                serviceCallback()?.shouldStartService(shouldStart = false)
            },
            onNegativeClick = {})
    }

    private fun logoutApiCall(deviceId: String) {
        homeViewModel.logout(
            apiCallJobs = homeViewModel.apiCallJobs,
            viewModelScope = homeViewModel.viewModelScope,
            logoutRequest = LogoutRequest(
                allDeviceLogout = false, deviceId
            )
        )
    }

    override fun onStop() {
        super.onStop()
        job?.cancel()
    }

    private fun updateDates(startDate: String?, endDate: String?) {
        this.startDate = startDate.safeUnwrap()
        this.endDate = endDate.safeUnwrap()
    }


    private fun toggleDrawer() {
        binding?.apply {
            if (drawerLayout.isDrawerVisible(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }
    }

    private fun navigateToConnectedDevices() {
        val activeDialogFragment = ActiveDevicesBottomSheet()
        childFragmentManager.showDialogFragment(
            dialogFragment = activeDialogFragment,
            tag = getString(R.string.active_devices),
            configureDialog = {
                activeDialogFragment.setClickListener(this)
            })

    }

    private fun navigateToFilters() {
        val dashBoardFilterFragment = DashBoardFilterFragment.getInstance()
        childFragmentManager.showBottomSheetFragment(
            bottomSheetFragment = dashBoardFilterFragment,
            tag = getString(R.string.job_filters),
            configureBottomSheet = {
                dashBoardFilterFragment.setClickListener(this)
            })

    }

    private fun setupNavigationMenu() {
        context?.let {
            val listener = RecyclerTouchListener(context = it) { _, position ->
                hideKeyboard(requireContext(), binding!!.contentHome.mainNestedScroll)
                binding!!.drawerLayout.closeDrawer(GravityCompat.START)
                when (position) {
                    SidebarMenuKeys.DASHBOARD_SCREEN.intValue -> Unit
                    SidebarMenuKeys.LINK_DEVICES_SCREEN.intValue -> {
                        navigateToConnectedDevices()
                    }

                    SidebarMenuKeys.PRIVACY_POLICY.intValue -> {
                        navigate(
                            HomeFragmentDirections.actionHomeFragmentToWebViewDialogFragment(
                                url = BuildConfig.DELCARATION_URL + Utils.PRIVACY_POLICY
                            )
                        )

                    }

                    SidebarMenuKeys.TERMS_CONDITIONS_SCREEN.intValue -> {
                        navigate(
                            HomeFragmentDirections.actionHomeFragmentToTermsAndConditionFragment(
                                isAccepted = true
                            )
                        )
                    }
                }
            }
            binding?.recyclerViewNavbar?.addOnItemTouchListener(listener)
        }
    }
    override fun getFormattedValue(
        value: Float, p1: Entry?, p2: Int, p3: ViewPortHandler?
    ): String {
        return String.format(getString(R.string._0f), value)

    }

    /***
     * Date range picker listener
     */
    override fun onClick(startDate: String, endDate: String) {
        hideKeyboard(requireContext(), binding!!.contentHome.mainNestedScroll)
        setDateRanges(startDate = startDate, endDate = endDate)

    }

    private fun setDateRanges(startDate: String?, endDate: String?) {
        val (formattedStart, formattedEnd) = convertDatesToDisplayFormat(
            startDate = startDate.safeUnwrap(),
            endDate = endDate.safeUnwrap(),
            inputFormat = YY_MM_DD_FORMAT,
            outputFormat = DISPLAY_DATE_FORMAT
        )
        binding?.contentHome?.apply {
            fromDate = formattedStart
            toDate = formattedEnd
            layoutDateRange.root.visible()
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        hideKeyboard(requireContext(), binding!!.contentHome.mainNestedScroll)
        when (view.id) {
            R.id.imageview_refresh -> {
                binding?.contentHome?.apply {
                    onRefresh()
                }
            }

            R.id.img_calendar_picker -> {
                showDateRangePicker()
            }

            R.id.navigation_layout -> Unit
            R.id.imgNotification -> {
                navigate(
                    HomeFragmentDirections.actionHomeFragmentToNotificationFragment(
                        notificationList = notificationList.toTypedArray()
                    )
                )
            }

            R.id.imgMenu -> {
                toggleDrawer()
            }

            R.id.imgProfile -> {
                navigateToProfile()
            }

            R.id.img_filters -> {
                navigateToFilters()
            }

            R.id.layout_support -> {
                toggleDrawer()
                navigate(HomeFragmentDirections.actionHomeFragmentToSupportFragment())
            }

            R.id.tvLogout -> {
                logoutAlertDialog()
            }

            R.id.layout_profile -> {
                toggleDrawer()
                navigateToProfile()
            }
        }

    }

    private fun clearSearch() {
        binding?.contentHome?.apply {
            searchEditText.setSafeText("")
        }
    }

    override fun onItemClick(
        view: View,
        jobId: Int?,
        name: String?,
        address: String?,
        jobTypeId: Int?,
        systemSize: String?,
        jobVisitId: Int?,
        jobVisitStatusId: Int?,
        jobTypeName: String?,
    ) {
        clearSearch()
        hideKeyboard(requireContext(), binding!!.contentHome.mainNestedScroll)
        val fragmentIdentifier = when (view.id) {
            R.id.cl_jobs, R.id.tv_overview -> getString(R.string.isOverview)
            R.id.tv_requirements -> getString(R.string.isRequirements)
            R.id.tv_resources -> getString(R.string.isResources)
            else -> null
        }
        fragmentIdentifier?.let {
            navigateToJobsFragment(
                it, jobId, jobTypeId, jobVisitId, jobVisitStatusId
            )
        }
    }

    private fun navigateToJobsFragment(
        fragmentIdentifier: String,
        jobId: Int?,
        jobTypeId: Int?,
        jobVisitId: Int?,
        jobVisitStatusId: Int?,
    ) {
        Keys.IS_FRAGMENT = fragmentIdentifier
        navigate(
            HomeFragmentDirections.actionHomeFragmentToJobsFragment(
                jobId = jobId.safeUnwrap(),
                jobTypeId = jobTypeId.safeUnwrap(),
                jobVisitId = jobVisitId.safeUnwrap(),
                jobVisitStatusId = jobVisitStatusId.safeUnwrap(),
            )
        )
    }

    override fun onDialogClick(deviceId: String) {
        requireContext().handleDeviceId(
            deviceIdToCheck = deviceId,
            logoutAction = { logoutAlertDialog() },
            nonLogoutAction = {
                logoutApiCall(deviceId = deviceId)
            })
    }

    override fun onFilterApply(
        jobTypeList: ArrayList<Int>, jobStatusList: ArrayList<Int>
    ) {
        homeViewModel.getJobsByTypesAndStatus(
            startDate = startDate.safeUnwrap(),
            endDate = endDate.safeUnwrap(),
            jobTypeIds = jobTypeList,
            jobStatusIds = jobStatusList,
            viewModelScope = homeViewModel.viewModelScope,
            userId = userId
        )
    }

    override fun onSearchResult(isEmpty: Boolean, searchCount: Int) {
        binding?.contentHome?.apply {
            recyclerViewJobs.setGoneOrVisible(condition = isEmpty)
            jobsCount = searchCount.toStringOrEmpty()
        }
    }

    override fun onRefresh() {
        serviceCallback()?.shouldStartService(shouldStart = false)
        val (startDate, endDate) = getFormattedDateRange()

        updateDates(startDate = startDate.safeUnwrap(), endDate = endDate.safeUnwrap())
        setDateRanges(startDate = startDate, endDate = endDate)
        if (isConnectionOn(context = requireContext())) {
            START_DATE = startDate
            END_DATE = endDate
            getJobs(
                jobStatus = listOf(JobStatusKeys.ALL_STATUSES.value),
                jobType = listOf(JobTypeKeys.ALL_TYPES.value),
            )
            homeViewModel.getWrittenStatement(isRefresh = true)
            getNotifications(isRefresh = true)
            homeViewModel.getOverallProgress(isRefresh = true)
            resetFilters()
        } else {
            alertDialog(
                title = getString(R.string.error),
                message = getString(R.string.please_check_your_internet_connection_and_try_again)
            ) {
                stopLoaders()
            }

        }
    }

    private fun resetFilters() {
        DashBoardFilterFragment.resetInstance()
        JOB_STATUS_LIST?.clear()
        JOB_TYPE_LIST?.clear()
    }

    private fun stopLoaders() {
        stopShimmer()
        binding?.contentHome?.apply {
            homeSwipeRefresh.isRefreshing = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        resetFilters()
    }
}
