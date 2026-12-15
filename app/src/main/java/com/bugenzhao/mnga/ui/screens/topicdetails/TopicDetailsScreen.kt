package com.bugenzhao.mnga.ui.screens.topicdetails

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugenzhao.mnga.App
import com.bugenzhao.mnga.logicCall
import com.bugenzhao.mnga.model.GenericPostModel
import com.bugenzhao.mnga.model.NavigationIdentifier
import com.bugenzhao.mnga.model.PlusFeature
import com.bugenzhao.mnga.model.PlusModel
import com.bugenzhao.mnga.model.QuotedPostResolver
import com.bugenzhao.mnga.model.ToastModel
import com.bugenzhao.mnga.model.TopicDetailsActionModel
import com.bugenzhao.mnga.model.TopicPostLocator
import com.bugenzhao.mnga.model.VotesModel
import com.bugenzhao.mnga.model.ViewingImageModel
import com.bugenzhao.mnga.model.isAnonymous
import com.bugenzhao.mnga.model.appScope
import com.bugenzhao.mnga.protos.datamodel.ForumId
import com.bugenzhao.mnga.protos.datamodel.Post
import com.bugenzhao.mnga.protos.datamodel.PostId
import com.bugenzhao.mnga.protos.datamodel.Topic
import com.bugenzhao.mnga.protos.datamodel.postIdOrNull
import com.bugenzhao.mnga.protos.service.AsyncRequest
import com.bugenzhao.mnga.protos.service.SyncRequest
import com.bugenzhao.mnga.protos.service.TopicDetailsRequest
import com.bugenzhao.mnga.protos.service.TopicDetailsResponse
import com.bugenzhao.mnga.protos.service.UpdateTopicProgressRequest
import com.bugenzhao.mnga.storage.TopicResumeFrom
import com.bugenzhao.mnga.ui.components.DateTimeText
import com.bugenzhao.mnga.ui.components.hotAccentColor
import com.bugenzhao.mnga.ui.components.toggleTopicFavor
import com.bugenzhao.mnga.ui.components.imageviewer.ImageViewerDialog
import com.bugenzhao.mnga.ui.editor.EditorController
import com.bugenzhao.mnga.ui.editor.PostReplyTask
import com.bugenzhao.mnga.ui.nav.Navigator
import com.bugenzhao.mnga.ui.nav.Route
import com.bugenzhao.mnga.util.Constants
import com.bugenzhao.mnga.util.Haptics
import com.bugenzhao.mnga.util.L
import java.util.Date
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Topic details reading screen, ported from `Shared/Views/TopicDetailsView.swift`.
 * Creates its paging data source, locator, quoted-post resolver, action model
 * and vote store, and reacts to every action-model flow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailsScreen(
    navigator: Navigator,
    route: Route.TopicDetails,
    editor: EditorController? = null,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    // Screen mode, derived from the route.
    val onlyPostId = route.postId?.takeIf { it.isNotEmpty() && !route.anonymousAuthorOnly }
    val authorOnlyMode = route.authorId != null || route.anonymousAuthorOnly
    val forceLocalMode = route.localCache
    val enableAuthorOnly = !forceLocalMode && !authorOnlyMode
    val mock = route.topicId.startsWith("mnga_")

    // Local favorite override (kept after the More-menu toggle), ahead of the
    // response-provided state.
    var favoredOverride by remember(route) { mutableStateOf<Boolean?>(null) }

    // Mutable topic mirror, refreshed from every response.
    var topic by remember(route) {
        mutableStateOf(
            Topic.newBuilder()
                .setId(route.topicId)
                .apply { route.fav?.let { fav = it } }
                .build()
        )
    }

    // Resume reading progress (Plus feature `resumeProgress`).
    var floorToJump by remember(route) { mutableStateOf<Int?>(null) }
    var postIdToJump by remember(route) { mutableStateOf<PostId?>(null) }
    val initialPage = remember(route) {
        var page = route.startPage ?: 1
        if (onlyPostId == null && route.startPage == null && !forceLocalMode) {
            val resumeFrom = App.prefs.resumeTopicFrom
            val initialFloor: Int? = when (resumeFrom) {
                TopicResumeFrom.LAST ->
                    topic.lastViewingFloor.takeIf { topic.hasLastViewingFloor() && it >= 3 }
                        ?.plus(1)
                TopicResumeFrom.HIGHEST ->
                    topic.highestViewedFloor.takeIf { topic.hasHighestViewedFloor() && it >= 3 }
                        ?.plus(1)
                else -> null
            }
            if (initialFloor != null) {
                floorToJump = initialFloor
                page = (initialFloor + Constants.postPerPage) / Constants.postPerPage
            }
        }
        page
    }

    // Data source over `topicDetails`, held by the entry-scoped ViewModel so
    // the loaded floors survive pop-backs (composition is disposed, ViewModel
    // is not) — no refetch on return.
    val topicDetailsVM: TopicDetailsViewModel = viewModel(
        factory = TopicDetailsViewModel.factory(route, initialPage),
    )
    val dataSource = topicDetailsVM.dataSource

    val action = remember(route) { TopicDetailsActionModel() }
    val postLocator = remember(route) { TopicPostLocator(scope, topic) }
    val votes = remember(route) { VotesModel() }
    val quotedPosts = remember(route) {
        QuotedPostResolver(scope).apply {
            localPostProvider = { id -> dataSource.items.firstOrNull { it.id == id } }
        }
    }
    val viewingImage = remember(route) { ViewingImageModel() }
    val currentViewingFloor = remember(route) { CurrentViewingFloor() }

    // Posting flows (reply / quote / comment / edit / report) are performed by
    // the global editor controller, whose sheet the root hosts.
    val onPostAction: ((action: String, post: Post) -> Unit)? = remember(editor) {
        editor?.let { controller ->
            { postAction, post ->
                when (postAction) {
                    PostRowAction.REPLY -> controller.reply(post)
                    PostRowAction.QUOTE -> controller.quote(post)
                    PostRowAction.COMMENT -> controller.comment(post)
                    PostRowAction.MODIFY -> controller.modify(post)
                    PostRowAction.REPORT -> controller.report(post)
                    else -> {}
                }
            }
        }
    }

    // Pull the just-posted reply into view: each task carries the page its
    // result lands on, so reload exactly that one once the send succeeds.
    val noSent = remember { MutableStateFlow<GenericPostModel.Context?>(null) }
    val sentContext by (editor?.postReply?.sent ?: noSent).collectAsState()
    LaunchedEffect(sentContext) {
        val task = sentContext?.task as? PostReplyTask ?: return@LaunchedEffect
        if (task.action.postIdOrNull?.tid != route.topicId) return@LaunchedEffect
        when (val page = task.pageToReload) {
            is GenericPostModel.PageToReload.Last -> dataSource.reloadLastPage()
            is GenericPostModel.PageToReload.Exact ->
                dataSource.reload(page = page.page, evenIfNotLoaded = true)
        }
    }

    val state by dataSource.state.collectAsState()
    val response = state.latestResponse as? TopicDetailsResponse
    val localMode = forceLocalMode || (response?.isLocalCache == true)

    val listState = rememberLazyListState()

    // Jump selector state.
    var showJumpSelector by remember { mutableStateOf(false) }
    var jumpSelectorMode by remember { mutableStateOf(TopicJumpSelectorMode.FLOOR) }
    val maxFloor = (response?.topic ?: topic).repliesNum

    // 热门回复整体收起/展开：默认展开；定位到已折叠的热评时会自动展开。
    var hotRepliesCollapsed by rememberSaveable(route) { mutableStateOf(false) }

    // Reply chain / quoted replies overlays.
    val replyChain by action.showingReplyChain.collectAsState()
    val quotedReplies by action.showingQuotedReplies.collectAsState()
    val scrollToPid by action.scrollToPid.collectAsState()

    // First post (main floor).
    val items = state.items
    val first = remember(items) {
        items.minByOrNull { it.floor }?.takeIf { it.id.pid == "0" }
    }
    val blockWords by App.blockWords.words.collectAsState()
    fun isBlockedUserPost(post: Post): Boolean =
        App.users.cachedUser(post.authorId)?.let { user ->
            blockWords.contains(com.bugenzhao.mnga.storage.BlockWordsStorage.fromUser(user.name))
        } == true
    val visibleItems = remember(items, blockWords) {
        items.filterNot(::isBlockedUserPost)
    }
    val visibleFirst = remember(first, blockWords) {
        first?.takeUnless(::isBlockedUserPost)?.let { mainPost ->
            mainPost.toBuilder()
                .clearHotReplies()
                .addAllHotReplies(mainPost.hotRepliesList.filterNot(::isBlockedUserPost))
                .build()
        }
    }
    val atForum = remember(response, items) {
        val name = response?.forumName?.takeIf { it.isNotEmpty() } ?: return@remember null
        val fid = items.firstOrNull()?.fid?.takeIf { it.isNotEmpty() } ?: return@remember null
        com.bugenzhao.mnga.protos.datamodel.Forum.newBuilder()
            .setId(ForumId.newBuilder().setFid(fid))
            .setName(name)
            .build()
    }

    // Update the topic mirror + indexes whenever a response lands.
    LaunchedEffect(response) {
        val newTopic = response?.topic ?: return@LaunchedEffect
        if (onlyPostId == null && enableAuthorOnly) postLocator.seed(response.repliesList)
        quotedPosts.seed(response.repliesList)
        action.indexReplyRelations(response.repliesList)
        val mainFloor = response.repliesList.firstOrNull { it.id.pid == "0" }
        if (mainFloor != null && mainFloor.hotRepliesList.isNotEmpty()) {
            action.indexReplyRelations(mainFloor.hotRepliesList)
        }
        topic = topic.toBuilder().apply {
            if (id.isEmpty()) setId(newTopic.id)
            if (newTopic.fid.isNotEmpty()) setFid(newTopic.fid)
            if (newTopic.hasParentForum()) setParentForum(newTopic.parentForum)
            setAuthorId(newTopic.authorId)
            setSubject(newTopic.subject)
            setPostDate(newTopic.postDate)
            setLastPostDate(newTopic.lastPostDate)
            setRepliesNum(newTopic.repliesNum)
            if (newTopic.hasRepliesNumLastVisit()) setRepliesNumLastVisit(newTopic.repliesNumLastVisit)
            if (newTopic.hasHighestViewedFloor()) setHighestViewedFloor(newTopic.highestViewedFloor)
            if (newTopic.hasLastViewingFloor()) setLastViewingFloor(newTopic.lastViewingFloor)
            if (newTopic.hasFav()) setFav(newTopic.fav)
            if (newTopic.isFavored) setIsFavored(true)
        }.build()
    }

    // Initial load.
    LaunchedEffect(Unit) { dataSource.initialLoad() }

    // XML parse error: optionally auto-open in the browser.
    LaunchedEffect(state.latestError) {
        val e = state.latestError ?: return@LaunchedEffect
        if (e.isXMLParseError && App.prefs.autoOpenInBrowserWhenBanned.value) {
            delay(750)
            openInBrowser(context, topic)
        }
    }

    // Scroll targets from the action model.
    val rows = remember(visibleItems, visibleFirst, response, atForum, onlyPostId, hotRepliesCollapsed) {
        buildRows(
            items = visibleItems,
            first = visibleFirst,
            showTail = shouldShowTailSection(dataSource, state, response, onlyPostId != null),
            hotCollapsed = hotRepliesCollapsed,
        )
    }
    val currentRows by rememberUpdatedState(rows)

    // 胶囊页码指示器：当前页取屏幕顶部第一个可见楼层所在页，
    // 总页数取数据源。items/totalPages 是普通字段，靠 state
    // 快照触发重算（数据源每次落盘都伴随 state 发射）。
    val indicatorCurrentPage by remember(dataSource) {
        derivedStateOf {
            state.items
            state.latestResponse
            val floor = currentRows.drop(listState.firstVisibleItemIndex)
                .firstOrNull { it is RowSpec.Reply }
                ?.let { (it as RowSpec.Reply).post.floor }
            floor?.let { f ->
                dataSource.pagedItems()
                    .firstOrNull { (_, its) -> its.any { it.floor == f } }
                    ?.first
            } ?: (dataSource.firstLoadedPage ?: 1)
        }
    }
    val indicatorTotalPages by remember(dataSource) {
        derivedStateOf {
            state.latestResponse
            dataSource.totalPages.coerceAtLeast(1)
        }
    }
    LaunchedEffect(action, listState) {
        action.scrollToFloor.collect { floor ->
            if (floor != null) {
                // currentRows 始终是最新 rows（effect 不随 rows 重启，
                // 避免闭包过期导致加载前页后滚动目标找不到）。
                // floor <= 0 指向主题首楼（RowSpec.Header，位于 index 0）。
                val index = if (floor <= 0) 0 else currentRows.indexOfFirst { it.floor == floor }
                if (index == 0) {
                    listState.scrollToItem(0, 0)
                } else if (index > 0) {
                    listState.animateScrollToItem(index)
                }
                action.scrollToFloor.value = null
            }
        }
    }
    LaunchedEffect(action, rows) {
        action.scrollToPid.collect { pid ->
            if (pid != null) {
                val index = rows.indexOfFirst { it.pid == pid }
                if (index >= 0) {
                    listState.animateScrollToItem(index)
                    action.scrollToPid.value = null
                } else if (hotRepliesCollapsed &&
                    visibleFirst?.hotRepliesList?.any { it.id.pid == pid } == true
                ) {
                    // 目标在已折叠的热门回复里：展开后本 effect 随 rows 重启，
                    // StateFlow 会重新发出同一个 pid，届时再滚动。
                    hotRepliesCollapsed = false
                } else {
                    action.scrollToPid.value = null
                }
            }
        }
    }

    // After a refresh (incl. page jumps), scroll to the pending target.
    LaunchedEffect(state.lastRefreshTime) {
        if (state.lastRefreshTime == null) return@LaunchedEffect
        val floor = floorToJump
        val pid = postIdToJump
        if (floor == null && pid == null) return@LaunchedEffect
        if (floor != null && floor <= 0) {
            // 回到首页 / 跳至首楼：等列表重组一帧后立即滚到最顶部（index=0, offset=0）。
            androidx.compose.runtime.withFrameNanos {}
            listState.scrollToItem(0, 0)
        } else {
            delay(500)
            when {
                floor != null -> action.scrollToFloor.value = floor
                pid != null -> action.scrollToPid.value = pid.pid
            }
        }
        floorToJump = null
        postIdToJump = null
    }

    // Navigation wiring for every action-model flow.
    LaunchedEffect(action) {
        action.navigateToTid.collect { tid ->
            if (tid != null) {
                navigator.push(Route.TopicDetails(topicId = tid))
                action.navigateToTid.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.navigateToPid.collect { pid ->
            if (pid != null) {
                navigator.push(Route.TopicDetails(topicId = "", postId = pid))
                action.navigateToPid.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.showUserProfile.collect { user ->
            if (user != null) {
                navigator.push(Route.UserProfile(user = user))
                action.showUserProfile.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.navigateToForum.collect { forum ->
            if (forum != null) {
                navigator.push(Route.TopicList(forumId = forum.id, categoryName = forum.name))
                action.navigateToForum.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.navigateToRemoteUserID.collect { uid ->
            if (uid != null) {
                navigator.push(Route.UserProfile(userId = uid))
                action.navigateToRemoteUserID.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.navigateToRemoteUserName.collect { name ->
            if (name != null) {
                navigator.push(Route.UserProfile(userName = name))
                action.navigateToRemoteUserName.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.navigateToAuthorOnly.collect { authorOnly ->
            if (authorOnly != null) {
                when (authorOnly) {
                    is TopicDetailsActionModel.AuthorOnly.ByUID ->
                        navigator.push(
                            Route.TopicDetails(
                                topicId = topic.id,
                                fav = route.fav,
                                authorId = authorOnly.uid,
                            )
                        )
                    is TopicDetailsActionModel.AuthorOnly.Anonymous ->
                        navigator.push(
                            Route.TopicDetails(
                                topicId = topic.id,
                                fav = route.fav,
                                anonymousAuthorOnly = true,
                                postId = authorOnly.postId?.pid,
                            )
                        )
                }
                action.navigateToAuthorOnly.value = null
            }
        }
    }
    LaunchedEffect(action) {
        action.navigateToLocalMode.collect { local ->
            if (local) {
                navigator.push(
                    Route.TopicDetails(
                        topicId = topic.id,
                        fav = route.fav,
                        postId = route.postId,
                        localCache = true,
                        startPage = 1,
                    )
                )
                action.navigateToLocalMode.value = false
            }
        }
    }

    // Sync reading progress when leaving the screen.
    DisposableEffect(route) {
        onDispose {
            syncTopicProgress(topic, currentViewingFloor)
        }
    }

    // Titles: subject + mode subtitle / forum name.
    val title = topic.subject.content.ifEmpty { L.str(context, "Topic %@", topic.id) }
    val subtitle = when {
        localMode -> L.str(context, "Cached Topic")
        !enableAuthorOnly && authorOnlyMode -> L.str(context, "Author Only")
        onlyPostId != null -> L.str(context, "Reply")
        atForum != null -> atForum.name
        else -> null
    }

    // AppBar 标题随滚动渐显：头部一滚动就开始淡入（前 80px 内线性），
    // 完全滚出视口（index >= 1）后全亮。
    val headerScrolledAway by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 1 }
    }
    val titleAlpha by animateFloatAsState(
        targetValue = if (headerScrolledAway) {
            1f
        } else {
            (listState.firstVisibleItemScrollOffset / 80f).coerceIn(0f, 1f)
        },
        animationSpec = tween(200),
        label = "appBarTitleAlpha",
    )

    // Locate a post within this topic (from rows' "Locate This Floor").
    fun locatePostInCurrentTopic(post: Post) {
        scope.launch {
            val result = postLocator.locate(post.id).await()
            result.fold(
                onSuccess = { location ->
                    action.scrollToFloor.value = null
                    action.scrollToPid.value = null
                    floorToJump = null
                    if (dataSource.items.any { it.id == post.id }) {
                        action.scrollToPid.value = post.id.pid
                    } else {
                        postIdToJump = post.id
                        dataSource.loadFromPage = location.page
                    }
                },
                onFailure = { e ->
                    ToastModel.showAuto(ToastModel.Message.Error(e.message ?: "error"))
                },
            )
        }
    }
    val childLocateFloor: ((Post) -> Unit)? =
        if (forceLocalMode || onlyPostId != null) null else { post -> locatePostInCurrentTopic(post) }

    Scaffold(
        // 正文用亮色背景（与 AppBar 默认色一致，滚动后 AppBar 变暗区分）。
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (headerScrolledAway) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                ),
                title = {
                    Column(Modifier.alpha(titleAlpha)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                        if (subtitle != null) {
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navigator.pop() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.size(12.dp))
                    }
                    val unread by App.notis.unreadCountAnimated.collectAsState()
                    IconButton(onClick = { navigator.push(Route.Notifications) }) {
                        BadgedBox(badge = {
                            if (unread > 0) Badge { Text(unread.toString()) }
                        }) {
                            Icon(Icons.Filled.Notifications, contentDescription = null)
                        }
                    }
                    TopicDetailsMoreMenu(
                        topic = topic,
                        enableAuthorOnly = enableAuthorOnly,
                        localMode = localMode,
                        atForum = atForum,
                        isFavorite = favoredOverride ?: topic.isFavored,
                        onToggleFavorite = if (!mock) {
                            {
                                toggleTopicFavor(
                                    scope = scope,
                                    view = view,
                                    topicId = topic.id,
                                    currentFavored = favoredOverride ?: topic.isFavored,
                                    onResult = { favored -> favoredOverride = favored },
                                )
                            }
                        } else {
                            null
                        },
                        onAuthorOnly = {
                            if (PlusModel.checkPlus(PlusFeature.AUTHOR_ONLY)) {
                                val isAnonymous = topic.authorName.isAnonymous()
                                action.navigateToAuthorOnly.value =
                                    if (isAnonymous) {
                                        TopicDetailsActionModel.AuthorOnly.Anonymous(null)
                                    } else {
                                        TopicDetailsActionModel.AuthorOnly.ByUID(topic.authorId)
                                    }
                            }
                        },
                        onViewCached = { action.navigateToLocalMode.value = true },
                        onGotoForum = { forum -> action.navigateToForum.value = forum },
                        onJump = if (!mock && onlyPostId == null) {
                            { if (PlusModel.checkPlus(PlusFeature.JUMP)) showJumpSelector = true }
                        } else null,
                        onLoadFirstPage = if (!mock && onlyPostId == null) {
                            val firstLoaded = dataSource.firstLoadedPage
                            val needsReloadFirstPage = firstLoaded != null && firstLoaded >= 2
                            if (needsReloadFirstPage || indicatorCurrentPage >= 2) {
                                {
                                    if (needsReloadFirstPage) {
                                        floorToJump = 0
                                        dataSource.refresh(fromPage = 1, silentOnError = false)
                                    } else {
                                        scope.launch { listState.scrollToItem(0, 0) }
                                    }
                                }
                            } else null
                        } else null,
                        onReply = if (onlyPostId == null && !mock && onPostAction != null) {
                            val target = first ?: topic.id.takeIf { it.isNotEmpty() }?.let { tid ->
                                val fid = items.firstOrNull()?.fid?.takeIf { it.isNotEmpty() }
                                    ?: topic.fid.takeIf { it.isNotEmpty() }
                                    ?: ""
                                Post.newBuilder()
                                    .setId(PostId.newBuilder().setTid(tid).setPid("0").build())
                                    .setFid(fid)
                                    .build()
                            }
                            target?.let { post -> { onPostAction.invoke(PostRowAction.REPLY, post) } }
                        } else null,
                        onGotoTopic = if (onlyPostId != null && topic.id.isNotEmpty()) {
                            {
                                // Leave the single-post view for the full topic.
                                navigator.push(
                                    Route.TopicDetails(
                                        topicId = topic.id,
                                        fav = route.fav,
                                    )
                                )
                            }
                        } else null,
                    )
                },
            )
        },
    ) { padding ->
        // 加载上一页：记录加载前的锚定楼层，加载完成后滚回该楼层——前面
        // 的 items 前插进来，但阅读位置保持不变。锚点优先取跳转目标
        // （jumpFloor，跳转/恢复场景），否则取屏幕顶部第一个可见楼层
        // （跳过 Header；Header 可见时也拿得到真实楼层）。
        var pendingAnchor by remember { mutableStateOf<Int?>(null) }
        // 目标页开头的楼层：跳过 0 楼（主题楼——主题在头部单独渲染，
        // 不在列表行里，滚动目标必须落在列表行上）。
        fun pageStartFloor(page: Int): Int? =
            dataSource.itemsAtPage(page).filter { it.floor > 0 }.minOfOrNull { it.floor }
        // scrollToPageStart=true（手势翻页）：加载完成后滚到目标页开头楼层
        // （ViewPager 翻页语义：翻页即显示新页开头，竖着滚动才连续阅读）；
        // 否则保持原阅读位置（滑到顶自动加载/跳转预载）。
        fun loadBack(
            prevPage: Int,
            jumpFloor: Int? = null,
            scrollToPageStart: Boolean = false,
            onDone: (() -> Unit)? = null,
        ) {
            val anchorFloor = if (scrollToPageStart) null else jumpFloor ?: currentRows
                .drop(listState.firstVisibleItemIndex)
                .firstOrNull { it is RowSpec.Reply }
                ?.let { (it as RowSpec.Reply).post.floor }
            dataSource.reload(page = prevPage, evenIfNotLoaded = true) {
                val target = if (scrollToPageStart) pageStartFloor(prevPage) else anchorFloor
                if (target != null) pendingAnchor = target
                onDone?.invoke()
            }
        }
        // reload 完成回调执行时重组尚未发生（currentRows 还是旧 rows），
        // 直接滚动会按旧 index 定位而错位；这里挂起等到 pendingAnchor
        // 变化后的重组完成，用最新 rows 计算 index，再瞬时回位——同帧
        // 完成，用户看到的位置不发生跳变。
        LaunchedEffect(pendingAnchor) {
            val floor = pendingAnchor ?: return@LaunchedEffect
            val index = rows.indexOfFirst { it.floor == floor }
            if (index >= 0) listState.scrollToItem(index)
            pendingAnchor = null
        }

        // ViewPager 式翻页动画：内容随手指横向平移，松手后按方向滑出
        // （左滑出左侧/右滑出右侧），加载完成后新内容从对侧滑入；未触发
        // 加载（位移不足/边界/加载中）则回弹。swipeLocked 期间手势只跟
        // 手不触发，避免动画与手势互相覆盖。
        val density = LocalDensity.current
        val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
        var contentOffset by remember { mutableFloatStateOf(0f) }
        var swipeLocked by remember { mutableStateOf(false) }
        var showSwipeOverlay by remember { mutableStateOf(false) }
        val swipeScope = rememberCoroutineScope()
        fun settleSwipe() {
            swipeScope.launch {
                swipeLocked = true
                animate(contentOffset, 0f, animationSpec = tween(220, easing = FastOutSlowInEasing)) { v, _ ->
                    contentOffset = v
                }
                swipeLocked = false
            }
        }
        // 按页码翻页（ViewPager 切换动画）：右滑 fromLeft=true（新页从左侧
        // 滑入）、左滑 fromLeft=false（从右侧滑入）。目标页已加载则直接滚到
        // 该页开头，不重复加载、不跨页跳转；未加载才发起加载（顺序页
        // loadMore，任意页 reload）。竖着滚动才是页内连续阅读（60→59）。
        fun swipeToPage(targetPage: Int, fromLeft: Boolean) {
            if (targetPage < 1) {
                settleSwipe()
                return
            }
            val exitX = if (fromLeft) screenWidthPx else -screenWidthPx
            swipeScope.launch {
                swipeLocked = true
                animate(
                    contentOffset, exitX,
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                ) { v, _ -> contentOffset = v }
                if (dataSource.itemsAtPage(targetPage).isNotEmpty()) {
                    // 目标页已加载：直接滚到该页开头，无加载等待。
                    pageStartFloor(targetPage)?.let { pendingAnchor = it }
                    showSwipeOverlay = false
                    contentOffset = -exitX
                    animate(
                        contentOffset, 0f,
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                    ) { v, _ -> contentOffset = v }
                    swipeLocked = false
                    return@launch
                }
                // 目标页未加载：发起加载。
                showSwipeOverlay = true
                var ok = false
                if (fromLeft) {
                    // 上一页：reload 任意页。
                    loadBack(targetPage, scrollToPageStart = true) { ok = true }
                    while (!ok && dataSource.isLoading) delay(50)
                } else {
                    // 下一页：顺序页走 loadMore；中间缺页（页号 ≤ 已加载页数但
                    // 内容缺失）走 reload；超出末尾则不加载。
                    when {
                        dataSource.hasMore && targetPage == dataSource.loadedPage + 1 -> {
                            val before = dataSource.items.size
                            dataSource.loadMore()
                            while (dataSource.isLoading) delay(50)
                            ok = dataSource.items.size != before &&
                                dataSource.state.value.latestError == null
                        }
                        targetPage <= dataSource.loadedPage -> {
                            loadBack(targetPage, scrollToPageStart = true) { ok = true }
                            while (!ok && dataSource.isLoading) delay(50)
                        }
                        else -> ok = false
                    }
                }
                showSwipeOverlay = false
                if (ok) {
                    pageStartFloor(targetPage)?.let { pendingAnchor = it }
                    contentOffset = -exitX
                    animate(
                        contentOffset, 0f,
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                    ) { v, _ -> contentOffset = v }
                    swipeLocked = false
                } else {
                    settleSwipe()
                }
            }
        }

        // 滑到当前页顶部时自动加载上一页（无需下拉手势）；加载中由列表
        // 顶部的"正在加载上一页"提示展示。只有第一页顶部下拉才是刷新。
        // 注意：snapshotFlow 只追踪列表位置（Compose snapshot 状态），
        // 数据源状态在 collect 时实时读取。
        val isLoadingPrev =
            state.isLoading && (dataSource.firstLoadedPage ?: 1) > 1
        fun maybeAutoLoadPrev() {
            if (listState.firstVisibleItemIndex <= 1 &&
                (dataSource.firstLoadedPage ?: 1) > 1 &&
                !dataSource.state.value.isLoading
            ) {
                loadBack((dataSource.firstLoadedPage ?: 1) - 1)
            }
        }
        // 1) 用户滚动到顶部时触发。
        LaunchedEffect(dataSource, listState) {
            snapshotFlow { listState.firstVisibleItemIndex <= 1 }
                .collect { atTop -> if (atTop) maybeAutoLoadPrev() }
        }
        // 2) 跳转/刷新后兜底：自动预载上一页一次（保证跳转到后面楼层后能
        //    往回滑；内容不满一屏无法滚动触发时也不会卡住）。reload 不更新
        //    lastRefreshTime，所以不会连发。锚定跳转目标楼层（jumpFloor 的
        //    快照——跳转滚动 effect 稍后会把该变量清空，需先捕获）。
        LaunchedEffect(state.lastRefreshTime) {
            if (state.lastRefreshTime != null && (dataSource.firstLoadedPage ?: 1) > 1) {
                val jumpFloor = floorToJump
                delay(300)
                // 等待当前加载（如跳转后触发的 loadMore）结束，否则
                // reload 的 isLoading guard 会拒绝预载。
                while (dataSource.state.value.isLoading) {
                    delay(100)
                }
                loadBack((dataSource.firstLoadedPage ?: 1) - 1, jumpFloor)
            }
        }

        // 第一页下拉刷新；>第一页下拉 = 手动加载上一页（滑到顶自动加载
        // 失败时的兜底入口），无翻页动画、保持位置，与自动触发一致（顶部
        // 显示"正在加载上一页"提示）。
        val pullRefreshState = rememberPullToRefreshState()
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .pullToRefresh(
                    state = pullRefreshState,
                    isRefreshing = state.isRefreshing,
                    onRefresh = {
                        if ((dataSource.firstLoadedPage ?: 1) <= 1) {
                            dataSource.refreshAsync(sleepMillis = 500)
                        } else if (!dataSource.isLoading) {
                            loadBack((dataSource.firstLoadedPage ?: 1) - 1)
                        }
                    },
                ),
        ) {
            PullToRefreshDefaults.Indicator(
                state = pullRefreshState,
                isRefreshing = state.isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            if (localMode) {
                LocalCacheBanner(
                    reason = response?.localReason ?: "",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            if (response == null && state.latestError?.isXMLParseError == true) {
                XMLParseErrorMain(
                    topic = topic,
                    onRefresh = { dataSource.refresh(animated = true) },
                    onOpenInBrowser = { openInBrowser(context, topic) },
                )
            } else {
                // While the first page loads, the toolbar spinner is the only
                // loading indicator; render the (empty) list below it.
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        // ViewPager 式横向翻页：右滑加载上一页、左滑加载下一页。
                        // 拖动时内容跟手平移；松手时累计位移 ≥70dp 且边界允许则
                        // 滑出→加载→新内容从对侧滑入，否则回弹。手势期间列表
                        // 垂直滚动让位于水平手势；系统边缘返回手势仍由系统处理。
                        .pointerInput(dataSource) {
                            val threshold = with(density) { 70.dp.toPx() }
                            var totalX = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { totalX = 0f },
                                onDragEnd = {
                                    val dx = totalX
                                    totalX = 0f
                                    if (swipeLocked) return@detectHorizontalDragGestures
                                    if (kotlin.math.abs(dx) < threshold) {
                                        settleSwipe()
                                        return@detectHorizontalDragGestures
                                    }
                                    // 当前页：屏幕顶部第一个可见楼层所在页；无可见
                                    // 楼层（顶部 Header 区）时取最早加载页。
                                    val curFloor = currentRows
                                        .drop(listState.firstVisibleItemIndex)
                                        .firstOrNull { it is RowSpec.Reply }
                                        ?.let { (it as RowSpec.Reply).post.floor }
                                    val curPage = curFloor?.let { f ->
                                        dataSource.pagedItems()
                                            .firstOrNull { (_, its) -> its.any { it.floor == f } }
                                            ?.first
                                    } ?: (dataSource.firstLoadedPage ?: 1)
                                    // 按页码翻页：右滑到上一页（从左侧滑入），
                                    // 左滑到下一页（从右侧滑入）。
                                    if (dx > 0) swipeToPage(curPage - 1, fromLeft = true)
                                    else swipeToPage(curPage + 1, fromLeft = false)
                                },
                                onDragCancel = {
                                    totalX = 0f
                                    settleSwipe()
                                },
                            ) { change, dragAmount ->
                                change.consume()
                                totalX += dragAmount
                                if (!swipeLocked) contentOffset = totalX
                            }
                        }
                        // 跟手平移发生在 graphicsLayer：绘制/命中随平移变化，
                        // 手势判定仍用原始坐标。
                        .graphicsLayer { translationX = contentOffset },
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    // 自动加载上一页时，顶部居中显示加载提示。
                    // 独立为无外部捕获的 Composable，避免 Kotlin/Compose 多层嵌套
                    // lambda 捕获外层 context 在异常路径下为空导致 L.str NPE。
                    if (isLoadingPrev) {
                        item(key = "loading-prev") {
                            LoadingPreviousPageRow()
                        }
                    }
                    itemsIndexed(rows, key = { _, row -> row.key }) { index, row ->
                        Column {
                            TopicDetailsRow(
                                row = row,
                                index = index,
                                isLoading = state.isLoading,
                                first = visibleFirst,
                                topic = topic,
                                action = action,
                                votes = votes,
                                quotedPosts = quotedPosts,
                                viewingImage = viewingImage,
                                enableAuthorOnly = enableAuthorOnly,
                                scrollToPid = scrollToPid,
                                locateFloor = childLocateFloor,
                                dataSource = dataSource,
                                currentViewingFloor = currentViewingFloor,
                                onPostAction = onPostAction,
                                hotCollapsed = hotRepliesCollapsed,
                                onToggleHotReplies = { hotRepliesCollapsed = !hotRepliesCollapsed },
                                onLoadNewReplies = {
                                    dataSource.reloadLastPage(evenIfNotLoaded = true) {
                                        Haptics.vibrate(context, Haptics.NotificationType.SUCCESS)
                                    }
                                },
                            )
                            // 楼层之间用撑满全屏的浅色分割线分隔（无卡片背景）。
                            // 热点回复区自带热色底纹作为边界，共用分割线不再切进去。
                            val bordersHotBand = row.paintsOwnEdges ||
                                rows.getOrNull(index + 1)?.paintsOwnEdges == true
                            if (index < rows.lastIndex && !bordersHotBand) {
                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
                // 翻页切换中（内容已滑出屏幕、等待新页加载）的居中加载指示。
                if (showSwipeOverlay) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            // 胶囊页码指示器：长按展开横向页码列表，点击页码跳转。
            // 单页帖子不展示；单帖视图（onlyPostId）与 mock 主题不展示；
            // 可在设置-主题详情中关闭（底部快速翻页）。
            val showQuickPageJump by App.prefs.topicDetailsShowQuickPageJump.flow.collectAsState()
            if (!mock && onlyPostId == null && indicatorTotalPages >= 2 && showQuickPageJump) {
                PageIndicatorOverlay(
                    currentPage = indicatorCurrentPage,
                    totalPages = indicatorTotalPages,
                    isListScrolling = listState.isScrollInProgress,
                    onJumpToPage = { page ->
                        if (page != indicatorCurrentPage) {
                            // 复用右上角菜单已有的跳转路径：目标页首楼层 + 从目标页重载。
                            // 楼层是唯一真相来源（TopicJumpSelector）：page = (floor + 20) / 20，
                            // 反推首楼层 floor = (page - 1) * 20。
                            floorToJump = (page - 1) * Constants.postPerPage
                            dataSource.loadFromPage = page
                        }
                    },
                    // 点击胶囊：打开与右上角菜单相同的跳转弹窗。
                    onTap = { showJumpSelector = true },
                )
            }
        }
    }

    // Overlays.
    if (showJumpSelector) {
        TopicJumpSelector(
            maxFloor = maxFloor,
            mode = jumpSelectorMode,
            initialFloor = currentViewingFloor.currentLowest ?: 0,
            onModeChange = { jumpSelectorMode = it },
            onDismiss = { showJumpSelector = false },
            onJump = { floor, page ->
                floorToJump = floor
                dataSource.loadFromPage = page
            },
        )
    }
    (replyChain ?: quotedReplies)?.let { chain ->
        ReplyChainOverlay(
            chain = chain,
            topic = topic,
            resolver = quotedPosts,
            votes = votes,
            viewingImage = viewingImage,
            onDismiss = {
                action.showingReplyChain.value = null
                action.showingQuotedReplies.value = null
            },
            onNavigateAuthorOnly = { post ->
                val isAnonymous = App.users.localUser(post.authorId)
                    ?.name?.isAnonymous() == true
                action.navigateToAuthorOnly.value =
                    if (isAnonymous) {
                        TopicDetailsActionModel.AuthorOnly.Anonymous(post.id)
                    } else {
                        TopicDetailsActionModel.AuthorOnly.ByUID(post.authorId)
                    }
            },
        )
    }
    ImageViewerDialog(model = viewingImage)
}

// region Supporting models

/** Queue an author-only view of the topic for the author of [post]. */
private fun navigateAuthorOnly(action: TopicDetailsActionModel, post: Post) {
    val isAnonymous = App.users.localUser(post.authorId)
        ?.name?.isAnonymous() == true
    action.navigateToAuthorOnly.value =
        if (isAnonymous) {
            TopicDetailsActionModel.AuthorOnly.Anonymous(post.id)
        } else {
            TopicDetailsActionModel.AuthorOnly.ByUID(post.authorId)
        }
}

/** Tracks the floors currently visible on screen. */
class CurrentViewingFloor {
    private val floors = mutableSetOf<Int>()
    var highestSeen: Int? = null
        private set

    val currentLowest: Int? get() = floors.minOrNull()

    fun appear(floor: Int) {
        floors.add(floor)
    }

    fun disappear(floor: Int) {
        floors.remove(floor)
        highestSeen = maxOf(highestSeen ?: 0, floor)
    }
}

/** Top-of-list indicator shown while auto-loading the previous page. */
@Composable
private fun LoadingPreviousPageRow() {
    val context = LocalContext.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
            )
            Text(
                L.str(context, "Loading Previous Page"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** One LazyColumn row descriptor. */
sealed interface RowSpec {
    val key: String
    val floor: Int? get() = null
    val pid: String? get() = null

    /**
     * True for the rows of the hot-reply band, which paint their own edges —
     * the stream's shared rule must not cut into the block, from either side.
     */
    val paintsOwnEdges: Boolean get() = false

    data object Header : RowSpec {
        override val key: String = "header"
    }

    /** Opens the hot-reply card: the flame marker over [count] replies. */
    data class HotHeader(val count: Int, val collapsed: Boolean = false) : RowSpec {
        override val key: String = "hot_header"
        override val paintsOwnEdges: Boolean = true
    }

    /**
     * A hot reply, the last one marked so each row can paint its slice of the
     * single rounded card the whole block sits in.
     */
    data class HotReply(val post: Post, val isLast: Boolean) : RowSpec {
        override val key: String = "hot_${post.id.pid}"
        override val pid: String get() = post.id.pid
        override val paintsOwnEdges: Boolean = true
    }

    data class Reply(val post: Post) : RowSpec {
        override val key: String = "floor_${post.floor}"
        override val floor: Int get() = post.floor
        override val pid: String get() = post.id.pid
    }

    data object Tail : RowSpec {
        override val key: String = "tail"
    }
}

private fun buildRows(
    items: List<Post>,
    first: Post?,
    showTail: Boolean,
    hotCollapsed: Boolean = false,
): List<RowSpec> {
    val rows = mutableListOf<RowSpec>(RowSpec.Header)
    first?.hotRepliesList?.takeIf { it.isNotEmpty() }?.let { hot ->
        rows += RowSpec.HotHeader(hot.size, collapsed = hotCollapsed)
        if (!hotCollapsed) {
            hot.forEachIndexed { index, post ->
                rows += RowSpec.HotReply(post, isLast = index == hot.lastIndex)
            }
        }
    }

    val paged = run {
        val byPage = items.groupBy { it.atPage }
        byPage.keys.sorted().map { page -> page to byPage.getValue(page).sortedBy { it.floor } }
    }
    for ((page, posts) in paged) {
        for (post in posts) {
            if (first != null && post.id == first.id) continue
            rows += RowSpec.Reply(post)
        }
    }
    if (showTail) rows += RowSpec.Tail
    return rows
}

private fun shouldShowTailSection(
    dataSource: com.bugenzhao.mnga.model.PagingDataSource<TopicDetailsResponse, Post>,
    state: com.bugenzhao.mnga.model.PagingDataSource.State<Post>,
    response: TopicDetailsResponse?,
    onlyPost: Boolean,
): Boolean {
    if (onlyPost || response == null) return false
    if (dataSource.isInitialLoading) return false
    if (dataSource.hasMore) return false
    val lastRefresh = state.lastRefreshTime ?: return false
    val lastReply = state.items.maxOfOrNull { it.postDate } ?: return false
    if (lastReply <= 0) return false
    return Date(lastReply * 1000).time >= lastRefresh.time - 3600_000
}

/** Builds the `topicDetails`-backed data source per the RPC table. */
internal fun buildTopicDetailsDataSource(
    scope: kotlinx.coroutines.CoroutineScope,
    topicId: String,
    fav: String?,
    onlyPostId: String?,
    localCache: Boolean,
    authorId: String?,
    anonymousAuthorOnly: Boolean,
    useDisabledStrategy: Boolean,
    finishOnError: Boolean,
    initialPage: Int,
): com.bugenzhao.mnga.model.PagingDataSource<TopicDetailsResponse, Post> =
    com.bugenzhao.mnga.model.PagingDataSource(
        scope = scope,
        responseParser = { TopicDetailsResponse.parser() },
        buildRequest = { page ->
            val builder = TopicDetailsRequest.newBuilder().setTopicId(topicId).setPage(page)
            if (useDisabledStrategy) {
                builder.setWebApiStrategyValue(0) // DISABLED
            } else {
                builder.setWebApiStrategyValue(App.prefs.topicDetailsWebApiStrategy.raw)
            }
            fav?.let { builder.fav = it }
            onlyPostId?.let { builder.setPostId(it) }
            if (localCache) builder.setLocalCache(true)
            authorId?.let { builder.setAuthorId(it) }
            if (anonymousAuthorOnly) {
                builder.setAnonymousAuthorOnly(true)
            }
            AsyncRequest.newBuilder().setTopicDetails(builder).build()
        },
        onResponse = { resp ->
            if (resp.hasLocalReason()) {
                ToastModel.showAuto(ToastModel.Message.CacheLoaded(resp.localReason))
            }
            resp.inPlaceUsersList.forEach { App.users.add(it) }
            Pair(resp.repliesList, resp.pages.toInt().takeIf { it > 0 })
        },
        id = { it.floor.toString() },
        finishOnError = finishOnError,
        initialPage = initialPage,
    )

/** Fire-and-forget reading-progress sync, run off the main thread. */
private fun syncTopicProgress(topic: Topic, viewing: CurrentViewingFloor) {
    if (topic.id.isEmpty() || topic.id.startsWith("mnga_")) return
    val seen = viewing.highestSeen ?: 0
    val highest = maxOf(if (topic.hasHighestViewedFloor()) topic.highestViewedFloor else 0, seen)
    val current = viewing.currentLowest ?: 0
    appScope.launch {
        withContext(Dispatchers.IO) {
            runCatching {
                logicCall(
                    SyncRequest.newBuilder()
                        .setUpdateTopicProgress(
                            UpdateTopicProgressRequest.newBuilder()
                                .setTopicId(topic.id)
                                .setHighestFloor(highest)
                                .setCurrentFloor(current)
                        )
                        .build()
                )
            }
        }
    }
}

private fun openInBrowser(context: android.content.Context, topic: Topic) {
    val navID = NavigationIdentifier.TopicID(topic.id, topic.fav.takeIf { it.isNotEmpty() })
    navID.webpageURL?.let {
        runCatching {
            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(it)))
        }
    }
}

// endregion

// region Row rendering

@Composable
private fun TopicDetailsRow(
    row: RowSpec,
    index: Int,
    isLoading: Boolean,
    first: Post?,
    topic: Topic,
    action: TopicDetailsActionModel,
    votes: VotesModel,
    quotedPosts: QuotedPostResolver,
    viewingImage: ViewingImageModel,
    enableAuthorOnly: Boolean,
    scrollToPid: String?,
    locateFloor: ((Post) -> Unit)?,
    dataSource: com.bugenzhao.mnga.model.PagingDataSource<TopicDetailsResponse, Post>,
    currentViewingFloor: CurrentViewingFloor,
    onPostAction: ((action: String, post: Post) -> Unit)?,
    hotCollapsed: Boolean,
    onToggleHotReplies: () -> Unit,
    onLoadNewReplies: () -> Unit,
) {
    val context = LocalContext.current

    when (row) {
        RowSpec.Header -> {
            Column {
                TopicSubjectHeader(topic = topic)
                // 屏宽浅色分割线：分隔主题头部与帖子流。
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
                if (first != null) {
                    PostRow(
                        post = first,
                        isAuthor = first.authorId == topic.authorId,
                        action = action,
                        votes = votes,
                        quotedResolver = quotedPosts,
                        viewingImage = viewingImage,
                        enableAuthorOnly = enableAuthorOnly,
                        onPostAction = onPostAction,
                        onNavigateAuthorOnly = { navigateAuthorOnly(action, it) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }

        is RowSpec.HotHeader -> HotBandHeader(
            count = row.count,
            collapsed = row.collapsed,
            onToggle = onToggleHotReplies,
        )

        is RowSpec.HotReply -> Box(
            Modifier.hotBandCard(
                topRounded = false,
                bottomRounded = row.isLast,
                separated = !row.isLast,
            ),
        ) {
            PostRow(
                post = row.post,
                isAuthor = row.post.authorId == topic.authorId,
                action = action,
                votes = votes,
                quotedResolver = quotedPosts,
                viewingImage = viewingImage,
                enableAuthorOnly = enableAuthorOnly,
                onPostAction = onPostAction,
                onNavigateAuthorOnly = { navigateAuthorOnly(action, it) },
                modifier = Modifier.padding(
                    start = HotCardInset + HotCardInnerPadding,
                    end = HotCardInset + HotCardInnerPadding,
                    top = 10.dp,
                    bottom = if (row.isLast) 12.dp else 10.dp,
                ),
            )
        }

        is RowSpec.Reply -> ReplyRow(
            post = row.post,
            index = index,
            topic = topic,
            action = action,
            votes = votes,
            quotedPosts = quotedPosts,
            viewingImage = viewingImage,
            enableAuthorOnly = enableAuthorOnly,
            scrollToPid = scrollToPid,
            locateFloor = locateFloor,
            dataSource = dataSource,
            currentViewingFloor = currentViewingFloor,
            onPostAction = onPostAction,
        )

        RowSpec.Tail -> {
            val loading = isLoading
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                    TextButton(onClick = { if (!loading) onLoadNewReplies() }, enabled = !loading) {
                        Icon(Icons.Filled.Refresh, null, Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(L.str(context, "Load New Replies"))
                    }
                    Spacer(Modifier.weight(1f))
                    if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                }
        }
    }
}

// region Hot-reply band

/**
 * 热门回复区圆角卡片的几何参数：外边距与楼中楼评论区一致（正文列在 16dp 行内边距
 * 之外还有 2dp），内部再留 [HotCardInnerPadding]，圆角同为 14dp。
 */
private val HotCardInset = 18.dp
private val HotCardInnerPadding = 12.dp
private val HotCardRadius = 14.dp

/**
 * The rounded card a hot-reply row sits on: one continuous rounded rectangle
 * across the whole block, warm-tinted so it reads apart from the neutral
 * comment card. Each row paints only its own slice — the first row rounds the
 * top, the last rounds the bottom, middle rows stay square on both sides; the
 * rounded ends that fall outside the row are clipped away, so neighbouring
 * rows join without a seam. A hairline separates replies inside the card.
 */
@Composable
private fun Modifier.hotBandCard(
    topRounded: Boolean,
    bottomRounded: Boolean,
    separated: Boolean,
): Modifier {
    val heat = hotAccentColor()
    val surface = MaterialTheme.colorScheme.surface
    val dark = surface.luminance() < 0.5f
    // 在 surface 底色上叠一层热色：浅色主题淡暖，深色主题加浓，与评论区的中性底色区分。
    val cardColor = lerp(surface, heat, if (dark) 0.20f else 0.12f)
    return this
        .fillMaxWidth()
        .drawBehind {
            val inset = HotCardInset.toPx()
            val radius = HotCardRadius.toPx()
            val width = (size.width - inset * 2).coerceAtLeast(0f)
            val extend = radius * 2f
            val top = if (topRounded) 0f else -extend
            val bottom = if (bottomRounded) size.height else size.height + extend
            clipRect {
                drawRoundRect(
                    color = cardColor,
                    topLeft = Offset(inset, top),
                    size = Size(width, bottom - top),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
            if (separated) {
                val lineInset = HotCardInnerPadding.toPx()
                drawLine(
                    color = heat.copy(alpha = 0.22f),
                    start = Offset(inset + lineInset, size.height),
                    end = Offset(size.width - inset - lineInset, size.height),
                    strokeWidth = 1f,
                )
            }
        }
}

/**
 * Opens the hot-reply card: a flame, the label, how many replies made the cut,
 * a hairline that fades out to the right, and the collapse chevron. The whole
 * row toggles the block.
 */
@Composable
private fun HotBandHeader(
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
) {
    val context = LocalContext.current
    val heat = hotAccentColor()
    val cardShape = if (collapsed) {
        RoundedCornerShape(HotCardRadius)
    } else {
        RoundedCornerShape(topStart = HotCardRadius, topEnd = HotCardRadius)
    }
    Box(
        Modifier
            .fillMaxWidth()
            .hotBandCard(topRounded = true, bottomRounded = collapsed, separated = false),
    ) {
        Row(
            Modifier
                .padding(horizontal = HotCardInset)
                .fillMaxWidth()
                .clip(cardShape)
                .clickable(onClick = onToggle)
                .padding(
                    start = HotCardInnerPadding,
                    end = HotCardInnerPadding,
                    top = 10.dp,
                    bottom = 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = heat,
            )
            Spacer(Modifier.width(5.dp))
            Text(
                L.str(context, "Hot Replies"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = heat,
            )
            if (count > 1) {
                Spacer(Modifier.width(6.dp))
                Text(
                    count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = heat.copy(alpha = 0.6f),
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(heat.copy(alpha = 0.3f), heat.copy(alpha = 0f)),
                        )
                    ),
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                if (collapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = heat,
            )
        }
    }
}

// endregion

@Composable
private fun ReplyRow(
    post: Post,
    index: Int,
    topic: Topic,
    action: TopicDetailsActionModel,
    votes: VotesModel,
    quotedPosts: QuotedPostResolver,
    viewingImage: ViewingImageModel,
    enableAuthorOnly: Boolean,
    scrollToPid: String?,
    locateFloor: ((Post) -> Unit)?,
    dataSource: com.bugenzhao.mnga.model.PagingDataSource<TopicDetailsResponse, Post>,
    currentViewingFloor: CurrentViewingFloor,
    onPostAction: ((action: String, post: Post) -> Unit)?,
) {
    // Track the viewing floor while this row is composed.
    DisposableEffect(post.id) {
        currentViewingFloor.appear(post.floor)
        onDispose { currentViewingFloor.disappear(post.floor) }
    }
    // Prefetch near the end of the list.
    DisposableEffect(post.id, index) {
        dataSource.loadMoreIfNeeded(index)
        onDispose { }
    }

    PostRow(
        post = post,
        isAuthor = post.authorId == topic.authorId,
        action = action,
        votes = votes,
        quotedResolver = quotedPosts,
        viewingImage = viewingImage,
        enableAuthorOnly = enableAuthorOnly,
        locateFloor = locateFloor,
        shouldHighlight = scrollToPid == post.id.pid,
        onHighlightConsumed = { action.scrollToPid.value = null },
        onPostAction = onPostAction,
        onNavigateAuthorOnly = { navigateAuthorOnly(action, it) },
        modifier = Modifier.padding(16.dp),
    )
}

/** Topic subject with optional tag bar. */
/** 话题色池：浅底 + 深字/描边；同一话题按 hash 稳定取色。 */
private val TagChipPalette = listOf(
    Color(0xFFE8F0FE) to Color(0xFF1A73E8), // 蓝
    Color(0xFFFCE8E6) to Color(0xFFD93025), // 红
    Color(0xFFE6F4EA) to Color(0xFF188038), // 绿
    Color(0xFFFEF7E0) to Color(0xFFB06000), // 琥珀
    Color(0xFFF3E8FD) to Color(0xFF9334E6), // 紫
    Color(0xFFE0F7FA) to Color(0xFF00838F), // 青
    Color(0xFFFBE9E7) to Color(0xFFD84315), // 橙
    Color(0xFFFCE4EC) to Color(0xFFC2185B), // 粉
)

@Composable
private fun TopicSubjectHeader(topic: Topic) {
    val context = LocalContext.current
    val postScalePercent by App.prefs.postContentFontScalePercent.flow.collectAsState()
    val postScale = com.bugenzhao.mnga.ui.theme.FontScale.scaleFactor(postScalePercent)
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp)) {
        // 主题标题：大号加粗，置于头部最上方。
        Text(
            topic.subject.content.ifEmpty { L.str(context, "Untitled") },
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = com.bugenzhao.mnga.ui.theme.FontScale.topicHeaderTitleFontSize(postScale),
                fontWeight = FontWeight.Bold,
                lineHeight = com.bugenzhao.mnga.ui.theme.FontScale.topicHeaderTitleLineHeight(postScale),
            ),
        )

        // 话题与版块：位于标题下方，话题以圆角色块展示。
        val tags = topic.subject.tagsList
        if (tags.isNotEmpty() || topic.hasParentForum()) {
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (topic.hasParentForum()) {
                    Icon(
                        Icons.Filled.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        topic.parentForum.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                tags.forEach { tag ->
                    val (chipBg, chipFg) =
                        TagChipPalette[abs(tag.hashCode()) % TagChipPalette.size]
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = chipBg,
                        border = BorderStroke(1.dp, chipFg.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = chipFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        // 元信息行：回复数、浏览人数、发帖时间（各带小图标）。
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    topic.repliesNum.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    Icons.Outlined.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DateTimeText(timestampSeconds = topic.postDate)
            }
        }
    }
}

// endregion

// region Menus, banners, error states

@Composable
private fun TopicDetailsMoreMenu(
    topic: Topic,
    enableAuthorOnly: Boolean,
    localMode: Boolean,
    atForum: com.bugenzhao.mnga.protos.datamodel.Forum?,
    onAuthorOnly: () -> Unit,
    onViewCached: () -> Unit,
    onGotoForum: (com.bugenzhao.mnga.protos.datamodel.Forum) -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onJump: (() -> Unit)? = null,
    onLoadFirstPage: (() -> Unit)? = null,
    onReply: (() -> Unit)? = null,
    onGotoTopic: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            // Debug id header.
            Text(
                "#" + topic.id + (topic.fav.takeIf { it.isNotEmpty() }?.let { " @$it" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            HorizontalDivider()
            if (onJump != null) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "Jump to...")) },
                    leadingIcon = { Icon(Icons.Filled.SwapVert, null) },
                    onClick = { open = false; onJump() },
                )
            }
            if (onLoadFirstPage != null) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "Load First Page")) },
                    leadingIcon = { Icon(Icons.Filled.ArrowUpward, null) },
                    onClick = { open = false; onLoadFirstPage() },
                )
            }
            if (onReply != null) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "Reply")) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Reply, null) },
                    onClick = { open = false; onReply() },
                )
            }
            if (onGotoTopic != null) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "Goto Topic")) },
                    leadingIcon = { Icon(Icons.Filled.SubdirectoryArrowRight, null) },
                    onClick = { open = false; onGotoTopic() },
                )
            }
            if (onJump != null || onLoadFirstPage != null || onReply != null || onGotoTopic != null) {
                HorizontalDivider()
            }
            if (enableAuthorOnly) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "Author Only")) },
                    leadingIcon = { Icon(Icons.Filled.Person, null) },
                    onClick = { open = false; onAuthorOnly() },
                )
            }
            if (!localMode) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "View Cached Topic")) },
                    leadingIcon = { Icon(Icons.Filled.Bookmark, null) },
                    onClick = { open = false; onViewCached() },
                )
            }
            if (onToggleFavorite != null) {
                DropdownMenuItem(
                    text = {
                        Text(
                            L.str(
                                context,
                                if (isFavorite) "Remove from Favorites" else "Mark as Favorite",
                            )
                        )
                    },
                    leadingIcon = {
                        Icon(
                            if (isFavorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                        )
                    },
                    onClick = { open = false; onToggleFavorite() },
                )
            }
            HorizontalDivider()
            val navID = NavigationIdentifier.TopicID(topic.id, topic.fav.takeIf { it.isNotEmpty() })
            DropdownMenuItem(
                text = { Text(L.str(context, "LumaGA Link")) },
                leadingIcon = { Icon(Icons.Filled.Bookmark, null) },
                onClick = {
                    navID.mngaURL?.let {
                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as? android.content.ClipboardManager
                        cm?.setPrimaryClip(
                            android.content.ClipData.newPlainText("LumaGA", it)
                        )
                    }
                    open = false
                },
            )
            DropdownMenuItem(
                text = { Text(L.str(context, "Open in Browser")) },
                leadingIcon = { Icon(Icons.Filled.OpenInBrowser, null) },
                onClick = { open = false; openInBrowser(context, topic) },
            )
            if (atForum != null) {
                DropdownMenuItem(
                    text = { Text(L.str(context, "Goto Forum") + " " + atForum.name) },
                    leadingIcon = { Icon(Icons.Filled.SwapVert, null) },
                    onClick = { open = false; onGotoForum(atForum) },
                )
            }
        }
    }
}

/** Banner shown when the replies come from the local cache. */
@Composable
private fun LocalCacheBanner(reason: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            if (reason.isEmpty()) {
                L.str(context, "Cached Topic")
            } else {
                L.str(context, "Cached Topic") + " · " + reason
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

/** Content shown when the XML API response cannot be parsed (e.g. banned). */
@Composable
private fun XMLParseErrorMain(
    topic: Topic,
    onRefresh: () -> Unit,
    onOpenInBrowser: () -> Unit,
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TopicSubjectHeader(topic = topic)
            TextButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, null, Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(L.str(context, "Refresh"))
            }
            TextButton(onClick = onOpenInBrowser) {
                Icon(Icons.Filled.OpenInBrowser, null, Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(L.str(context, "Open in Browser"))
            }
        }
    }
}

// endregion

// region Reply chain overlay

/** Full-screen list of a reply chain, ported from `PostReplyChainView`. */
@Composable
private fun ReplyChainOverlay(
    chain: List<PostId>,
    topic: Topic,
    resolver: QuotedPostResolver,
    votes: VotesModel,
    viewingImage: ViewingImageModel,
    onDismiss: () -> Unit,
    onNavigateAuthorOnly: (Post) -> Unit,
) {
    val context = LocalContext.current
    val posts by resolver.posts.collectAsState()
    val failed by resolver.failed.collectAsState()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
        ),
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                    Text(
                        L.str(context, "Replies"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { resolver.resetFailures() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(chain, key = { _, id -> "${id.tid}_${id.pid}" }) { _, id ->
                        val post = posts[id]
                        when {
                            post != null -> PostRow(
                                post = post,
                                isAuthor = post.authorId == topic.authorId,
                                votes = votes,
                                quotedResolver = resolver,
                                viewingImage = viewingImage,
                                enableAuthorOnly = false,
                                showMenu = false,
                                onNavigateAuthorOnly = onNavigateAuthorOnly,
                            )

                            id in failed -> Box(Modifier.fillMaxWidth().padding(24.dp)) {
                                Text(
                                    L.str(
                                        context,
                                        "Reply not found. It may have been deleted.",
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            else -> {
                                LaunchedEffect(id) { resolver.load(id) }
                                com.bugenzhao.mnga.ui.components.LoadingRow()
                            }
                        }
                    }
                }
            }
        }
    }
}

// endregion
