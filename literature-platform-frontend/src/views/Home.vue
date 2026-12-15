<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="home-header">
      <div class="header-content">
        <div class="logo" @click="goHome">
          <span class="logo-icon">📖</span>
          <span class="logo-text">文学平台</span>
        </div>
        <div class="header-actions">
          <el-button v-if="showWriteEntry" class="btn-write" size="small" @click="goToCreate">
            <span v-if="canWrite">✍️ 写作品</span>
            <span v-else>✍️ 成为作者</span>
          </el-button>
          <el-badge v-if="!isGuest" :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
            <el-button size="small" @click="goToNotifications" class="btn-icon">✉️</el-button>
          </el-badge>
          <el-button v-if="userInfo?.role === 'ADMIN' || userInfo?.role === 'AUDITOR'" class="btn-admin" size="small" @click="goToAdmin">⚙️ 管理</el-button>
          <UserDropdown />
        </div>
      </div>
    </header>

    <!-- 轮播图 -->
    <div class="banner-wrapper" v-if="bannerList.length > 0">
      <el-carousel height="320px" indicator-position="outside" :interval="5000" arrow="always">
        <el-carousel-item v-for="item in bannerList" :key="item.id">
          <div class="banner-item" @click="goToBannerLink(item)">
            <img :src="assetUrl(item.imageUrl)" :alt="item.title || '轮播图'" />
            <div class="banner-text" v-if="item.title">
              <h2>{{ item.title }}</h2>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 搜索筛选栏 -->
    <div class="filter-bar">
      <div class="filter-content">
        <el-input v-model="searchParams.keyword" placeholder="搜索作品标题..." prefix-icon="Search" size="large" style="width: 280px" @keyup.enter="handleSearch" clearable @clear="handleSearch" />
        <el-button type="primary" size="large" @click="handleSearch">🔍 搜索</el-button>
        <el-select v-model="searchParams.category" placeholder="全部分类" size="large" style="width: 140px" clearable @change="handleSearch">
          <el-option
            v-for="item in categoryList"
            :key="item.id"
            :label="item.name"
            :value="item.name"
          />
        </el-select>
        <el-select v-model="searchParams.sortBy" placeholder="排序方式" size="large" style="width: 120px" @change="handleSearch">
          <el-option label="最新发布" value="publish_time" />
          <el-option label="最多浏览" value="view_count" />
          <el-option label="最多点赞" value="like_count" />
        </el-select>
      </div>
    </div>

    <!-- 🆕 为你推荐：登录用户按兴趣画像排序，冷启动时不显示以免与热门重复 -->
    <div class="for-you-section" v-if="personalList.length > 0 && !searchParams.keyword && !searchParams.category">
      <div class="recommend-header">
        <span class="recommend-title">✨ 为你推荐</span>
        <span class="recommend-subtitle">根据你的阅读、点赞与收藏偏好生成</span>
        <button class="for-you-refresh" :disabled="personalLoading" @click="refreshPersonalRecommend">
          <el-icon><Refresh /></el-icon>{{ personalLoading ? '换一批中…' : '换一批' }}
        </button>
      </div>
      <div class="for-you-grid">
        <div
          v-for="article in personalList"
          :key="'you-' + article.id"
          class="for-you-card"
          @click="goToDetail(article.id)"
        >
          <div class="for-you-cover">
            <img v-if="article.coverImage" :src="assetUrl(article.coverImage)" alt="封面" />
            <div v-else class="for-you-cover-placeholder">📖</div>
          </div>
          <div class="for-you-info">
            <div class="for-you-title">{{ article.title }}</div>
            <div class="for-you-author">{{ article.authorName || '佚名' }}</div>
            <div class="for-you-stats">👁 {{ article.viewCount || 0 }} · ❤️ {{ article.likeCount || 0 }}</div>
            <div class="for-you-reason" v-if="article.recommendReason">{{ article.recommendReason }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 热门推荐（分类筛选时隐藏） -->
    <div class="recommend-section" v-if="recommendList.length > 0 && !searchParams.keyword && !searchParams.category">
      <div class="recommend-header">
        <span class="recommend-title">🔥 热门推荐</span>
        <span class="recommend-subtitle">综合浏览量 · 点赞量 · 收藏量排序</span>
      </div>
      <div class="recommend-wrapper" @mouseenter="pauseRecommend" @mouseleave="resumeRecommend">
        <button v-if="canScroll" class="rec-arrow rec-arrow-left" @click="scrollRecommend(-1)">‹</button>
        <div ref="recommendViewportRef" class="recommend-viewport" :style="{ width: viewportWidth + 'px' }">
          <div class="recommend-track">
            <div v-for="(article, index) in recommendList" :key="'origin-' + article.id" class="rec-card" @click="goToDetail(article.id)">
              <div class="rec-cover">
                <img v-if="article.coverImage" :src="assetUrl(article.coverImage)" alt="封面" />
                <div v-else class="rec-cover-placeholder">📖</div>
                <div class="rec-rank" :class="getRankClass(index)">{{ index + 1 }}</div>
              </div>
              <div class="rec-info">
                <div class="rec-title">{{ article.title }}</div>
                <div class="rec-author">{{ article.authorName }}</div>
                <div class="rec-stats">❤️ {{ article.likeCount || 0 }}</div>
              </div>
            </div>
            <div v-for="(article, index) in recommendList" :key="'clone-' + article.id" class="rec-card" @click="goToDetail(article.id)">
              <div class="rec-cover">
                <img v-if="article.coverImage" :src="assetUrl(article.coverImage)" alt="封面" />
                <div v-else class="rec-cover-placeholder">📖</div>
                <div class="rec-rank" :class="getRankClass(index)">{{ index + 1 }}</div>
              </div>
              <div class="rec-info">
                <div class="rec-title">{{ article.title }}</div>
                <div class="rec-author">{{ article.authorName }}</div>
                <div class="rec-stats">❤️ {{ article.likeCount || 0 }}</div>
              </div>
            </div>
          </div>
        </div>
        <button v-if="canScroll" class="rec-arrow rec-arrow-right" @click="scrollRecommend(1)">›</button>
      </div>
    </div>

    <!-- ===== 作品列表 ===== -->
    <div class="book-shelf" ref="bookShelfRef">
      <div class="shelf-grid">
        <div
          v-for="(article, index) in articleList"
          :key="article.id"
          class="book-item"
          :data-page-index="index"
          @click="goToDetail(article.id)"
        >
          <div class="book-cover">
            <img v-if="article.coverImage" :src="assetUrl(article.coverImage)" alt="封面" />
            <div v-else class="book-cover-placeholder">📖</div>
            <div v-if="getCoverStatusLabel(article)" class="book-status" :class="getCoverStatusClass(article)">
              {{ getCoverStatusLabel(article) }}
            </div>
          </div>
          <div class="book-detail">
            <div class="book-title">{{ article.title }}</div>
            <div class="book-author">作者：{{ article.authorName }}</div>
            
            <div class="book-meta">
              <template v-if="article.isSerial === 1">
                <span class="meta-serial" :class="article.serialStatus === 'FINISHED' ? 'finished' : 'ongoing'">
                  {{ article.serialStatus === 'FINISHED' ? '已完结' : '连载中' }}
                </span>
                <span class="meta-chapters">· {{ article.chapterCount || 0 }}章</span>
                <span class="meta-words">· 共{{ getWordCount(article.wordCount) }}</span>
              </template>
              <template v-else>
                <span class="meta-words">{{ getWordCount(article.wordCount) }}</span>
              </template>
              <span v-if="article.novelType" class="meta-type">· {{ article.novelType }}</span>
            </div>

            <!-- 🆕 标签变成普通文字 -->
            <div v-if="article.tags" class="book-tags-text">
              🏷️ {{ article.tags }}
            </div>

            <div class="book-summary">{{ article.summary || '暂无简介' }}</div>
            <div class="book-footer">
              <span>🕐 {{ formatDate(article.publishTime || article.createTime) }}</span>
              <span>❤️ {{ article.likeCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <el-empty
        v-if="!loading && articleList.length === 0"
        description="暂无作品"
        class="empty-tip"
      />

      <div v-if="loadingMore" class="load-more-tip">加载中...</div>

      <div v-if="!loading && !loadingMore && !hasMore && articleList.length > 0" class="no-more-tip">
        —— 没有更多了 ——
      </div>
    </div>

    <!-- 分页（悬浮固定右下角） -->
    <div class="pagination-float">
      <el-pagination
        v-model:page-size="searchParams.size"
        v-model:current-page="searchParams.page"
        :total="total"
        :page-sizes="[12, 24, 36]"
        layout="total, sizes, prev, pager, next"
        small
        background
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { assetUrl } from '@/utils/asset'
import { ref, reactive, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, Search } from '@element-plus/icons-vue'
import { getArticleList } from '@/api/article.js'
import { getUnreadCount } from '@/api/notification'
import { getEnabledBanners } from '@/api/banner.js'
import { getEnabledCategories } from '@/api/category.js'
import { applyAsAuthor } from '@/api/user.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import UserDropdown from '@/components/UserDropdown.vue'

const router = useRouter()
const bookShelfRef = ref(null)
const recommendList = ref([])
const personalList = ref([])
const personalLoading = ref(false)      // 「换一批」按钮加载中（防连点）
const personalShownIds = ref([])        // 已展示过的作品 id，跨批次累计，换一批时传给后端排除
const loading = ref(false)
const loadingMore = ref(false)
const hasMore = ref(true)
const articleList = ref([])
const loadedPageCount = ref(1)
const total = ref(0)
const unreadCount = ref(0)
const bannerList = ref([])
const categoryList = ref([])

let userScrolled = false
let lastLoadTime = 0
let isJumping = false

const recommendViewportRef = ref(null)
const canScroll = ref(false)
const viewportWidth = ref(0)
let recommendTimer = null

const CARD_WIDTH = 150
const GAP = 16
const ONE_STEP = CARD_WIDTH + GAP

const userInfo = ref(null)
try {
  const userStr = localStorage.getItem('user')
  if (userStr && userStr !== 'undefined') {
    userInfo.value = JSON.parse(userStr)
  }
} catch (e) {
  console.error('解析用户信息失败', e)
}

const isGuest = computed(() => userInfo.value?.role === 'GUEST')
const canWrite = computed(() => {
  if (!userInfo.value) return false
  return userInfo.value.role === 'AUTHOR' || userInfo.value.role === 'ADMIN'
})
// 读者也能看到写作入口，点了先引导升级为作者
const isReader = computed(() => userInfo.value?.role === 'READER')
const showWriteEntry = computed(() => canWrite.value || isReader.value)

const goHome = () => router.push('/')
const goToDetail = (id) => router.push(`/article/${id}`)
const goToAdmin = () => router.push('/admin')
const goToNotifications = () => router.push('/notifications')

/**
 * 写作品入口：
 * - 作者 / 管理员 -> 直接进创作页
 * - 读者 -> 弹窗询问是否成为作者，确认后调接口升级并换发 token
 */
const goToCreate = async () => {
  if (canWrite.value) {
    router.push('/article/create')
    return
  }
  if (!userInfo.value) {
    router.push('/login')
    return
  }
  if (isGuest.value) {
    ElMessage.warning('游客账号不能成为作者，请先注册正式账号')
    return
  }

  try {
    await ElMessageBox.confirm(
      '成为作者后就可以发布自己的作品了，是否现在申请？',
      '成为作者',
      { confirmButtonText: '成为作者', cancelButtonText: '再想想', type: 'info' }
    )
  } catch {
    return
  }

  try {
    const res = await applyAsAuthor()
    const data = res?.data || res
    if (data?.token) {
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify({ ...userInfo.value, ...data }))
    }
    ElMessage.success('已升级为作者，开始创作吧 ✍️')
    setTimeout(() => {
      window.location.href = '/article/create'
    }, 600)
  } catch (error) {
    ElMessage.error(error?.message || '申请失败，请稍后重试')
  }
}

const loadBanners = async () => {
  try {
    const res = await getEnabledBanners()
    const list = Array.isArray(res) ? res : (res?.list || res?.data || [])
    bannerList.value = list
  } catch (error) {
    bannerList.value = []
  }
}

const loadCategories = async () => {
  try {
    const res = await getEnabledCategories()
    if (Array.isArray(res)) {
      categoryList.value = res
    } else if (res && res.list) {
      categoryList.value = res.list
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const goToBannerLink = (item) => {
  if (!item.linkUrl) return
  if (item.linkUrl.startsWith('/article/')) {
    const id = item.linkUrl.split('/')[2]
    router.push(`/article/${id}`)
  } else if (item.linkUrl.startsWith('http')) {
    window.open(item.linkUrl, '_blank')
  } else {
    router.push(item.linkUrl)
  }
}

const loadUnreadCount = async () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) return
  try {
    const user = JSON.parse(userStr)
    const res = await getUnreadCount(user.id)
    unreadCount.value = res || 0
  } catch (error) {
    console.error('获取未读数量失败:', error)
  }
}

const searchParams = reactive({
  page: 1,
  size: 12,
  keyword: '',
  category: '',
  sortBy: 'publish_time',
})

const loadArticles = async (mode = 'replace') => {
  if (mode === 'replace') {
    loading.value = true
  } else {
    loadingMore.value = true
  }

  try {
    let pageToLoad
    if (mode === 'append') {
      pageToLoad = loadedPageCount.value + 1
    } else {
      pageToLoad = 1
    }

    const data = await getArticleList({
      pageNum: pageToLoad,
      pageSize: searchParams.size,
      keyword: searchParams.keyword || undefined,
      category: searchParams.category || undefined,
      sortBy: searchParams.sortBy,
    })
    const list = data?.list || []
    total.value = data?.total || 0

    if (mode === 'append') {
      articleList.value = [...articleList.value, ...list]
      loadedPageCount.value = pageToLoad
    } else {
      articleList.value = list
      loadedPageCount.value = 1
      searchParams.page = 1
    }

    hasMore.value = loadedPageCount.value < Math.ceil(total.value / searchParams.size)
  } catch (error) {
    if (mode === 'replace') {
      articleList.value = []
      total.value = 0
      loadedPageCount.value = 1
    }
    hasMore.value = false
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 平滑滚动 + 锁定「滚动反推页码」，直到真正停稳才解锁。
// 原先固定 800ms 解锁：长距离跳页（如第 1 页 -> 第 8 页）平滑滚动要 1.3s 以上，
// 中途失去保护后 updatePageByScroll 会按当前位置把页码改回去，页码就会来回弹（8 -> 7 -> 8）。
let jumpToken = 0

const smoothScrollTo = (top) => {
  const token = ++jumpToken
  isJumping = true
  window.scrollTo({ top, behavior: 'smooth' })

  const startedAt = performance.now()
  let lastY = window.scrollY
  let stableFrames = 0

  const watch = () => {
    // 期间又有新的跳页指令，本次监听作废
    if (token !== jumpToken) return

    const y = window.scrollY
    if (Math.abs(y - lastY) <= 1) {
      stableFrames++
    } else {
      stableFrames = 0
    }
    lastY = y

    // 连续 4 帧没动视为已停稳；前 200ms 不判定，避免平滑滚动启动延迟被误判为停止
    if (stableFrames >= 4 && performance.now() - startedAt > 200) {
      isJumping = false
      return
    }
    requestAnimationFrame(watch)
  }
  requestAnimationFrame(watch)

  // 兜底：页面被外力卡住时最多锁 2.5s，避免永久锁死导致页码不再跟随滚动
  setTimeout(() => {
    if (token === jumpToken) isJumping = false
  }, 2500)
}

const scrollToListTop = () => {
  const el = bookShelfRef.value
  if (!el) return
  const top = el.getBoundingClientRect().top + window.scrollY - 80
  smoothScrollTo(top)
}

const scrollToPage = (page) => {
  const pageSize = searchParams.size
  const targetIndex = (page - 1) * pageSize
  const targetEl = document.querySelector(`[data-page-index="${targetIndex}"]`)
  if (targetEl) {
    const top = targetEl.getBoundingClientRect().top + window.scrollY - 120
    smoothScrollTo(top)
  } else {
    scrollToListTop()
  }
}

const handleSearch = () => {
  searchParams.page = 1
  loadArticles('replace')
  scrollToListTop()
}

// 每次翻页递增。连续点击时，先发出的慢请求回来后若已过期就整包丢弃，
// 否则它会把后点的那一页页码和滚动位置覆盖掉（表现为页码乱跳）。
let pageReqToken = 0

const handlePageChange = async (page) => {
  const token = ++pageReqToken
  const totalPages = Math.ceil(total.value / searchParams.size)

  if (page > loadedPageCount.value && page <= totalPages) {
    loading.value = true
    try {
      const newItems = []
      for (let p = loadedPageCount.value + 1; p <= page; p++) {
        const data = await getArticleList({
          pageNum: p,
          pageSize: searchParams.size,
          keyword: searchParams.keyword || undefined,
          category: searchParams.category || undefined,
          sortBy: searchParams.sortBy,
        })
        if (token !== pageReqToken) return
        newItems.push(...(data?.list || []))
        total.value = data?.total || total.value
      }
      articleList.value = [...articleList.value, ...newItems]
      loadedPageCount.value = page
      hasMore.value = loadedPageCount.value < Math.ceil(total.value / searchParams.size)
    } catch (error) {
      console.error('加载失败:', error)
    } finally {
      if (token === pageReqToken) loading.value = false
    }

    if (token !== pageReqToken) return
    searchParams.page = page
    await nextTick()
    scrollToPage(page)
    return
  }

  if (page <= loadedPageCount.value) {
    if (token !== pageReqToken) return
    searchParams.page = page
    scrollToPage(page)
  }
}

const handleSizeChange = () => {
  searchParams.page = 1
  loadArticles('replace')
  scrollToListTop()
}

const loadMore = () => {
  const now = Date.now()
  if (now - lastLoadTime < 500) return
  if (loading.value || loadingMore.value || !hasMore.value) return
  lastLoadTime = now
  loadArticles('append')
}

const updatePageByScroll = () => {
  if (isJumping) return
  const pageSize = searchParams.size
  const scrollTop = window.scrollY

  for (let p = loadedPageCount.value; p >= 1; p--) {
    const targetIndex = (p - 1) * pageSize
    const targetEl = document.querySelector(`[data-page-index="${targetIndex}"]`)
    if (targetEl) {
      const elTop = targetEl.getBoundingClientRect().top + window.scrollY
      if (scrollTop >= elTop - 200) {
        if (searchParams.page !== p) {
          searchParams.page = p
        }
        return
      }
    }
  }
  if (searchParams.page !== 1) {
    searchParams.page = 1
  }
}

const handleScroll = () => {
  // 🆕 首次滚动只是置位标志，不做加载判断。
  // 但要区分「刚开始滚动」和「一次就跳到底」：
  //   前者置位后可以立即继续判断，不影响；
  //   后者（点滚动条、按 End 键）只产生一次 scroll 事件，
  //   若置位后就 return，这一下就永远不会触发加载，用户会以为"到底了没内容"。
  if (!userScrolled) {
    if (window.scrollY > 100) {
      userScrolled = true
    } else {
      return
    }
  }

  const scrollTop = window.scrollY
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  if (scrollTop + windowHeight >= docHeight - 50) {
    // 跳页过程中不反推页码：从底部往回跳时起点本就处于「到底」状态，
    // 这里若强行把页码改成最后一页，会把刚点出的目标页码顶掉，出现 8 -> 1 -> 8 的闪烁
    if (!isJumping) {
      const lastPage = loadedPageCount.value
      if (searchParams.page !== lastPage) {
        searchParams.page = lastPage
      }
    }
    if (!loading.value && !loadingMore.value && hasMore.value) {
      loadMore()
    }
    return
  }

  updatePageByScroll()

  if (loading.value || loadingMore.value || !hasMore.value) return

  if (scrollTop + windowHeight >= docHeight - 300) {
    loadMore()
  }
}

const loadRecommend = async () => {
  try {
    const { getHotRecommend } = await import('@/api/recommend.js')
    const res = await getHotRecommend(8)
    recommendList.value = res || []
    nextTick(() => {
      setTimeout(() => {
        updateViewportWidth()
        startRecommendTimer()
      }, 300)
    })
  } catch (error) {
    recommendList.value = []
  }
}

// 把一批推荐放进页面，同时把它们的 id 记进「已展示」集合
const applyPersonalList = (list) => {
  personalList.value = list
  const shown = new Set(personalShownIds.value)
  list.forEach(a => { if (a && a.id != null) shown.add(a.id) })
  personalShownIds.value = [...shown]
}

// 🆕 为你推荐：只要本机存了 user.id 就展示（含游客账号登录）
//   纯未登录没有 id → 不展示，页面上只剩「热门推荐」
const loadPersonalRecommend = async () => {
  let user = {}
  try {
    user = JSON.parse(localStorage.getItem('user') || '{}') || {}
  } catch (e) {
    user = {}
  }
  if (!user.id) {
    personalList.value = []
    return
  }
  personalLoading.value = true
  try {
    const { getPersonalRecommend } = await import('@/api/recommend.js')
    // 不传 userId：后端从 Token 解，避免 ?userId=2 看别人的画像；第二参是已展示过的 id
    const res = await getPersonalRecommend(6, personalShownIds.value)
    // 登录（含游客账号）即展示：有偏好的推个性化内容，
    // 新号/无偏好的由后端用热门兜底（理由标为「为你精选的新作品」）
    applyPersonalList(res || [])
  } catch (error) {
    console.error('加载个性化推荐失败', error)
    personalList.value = []
  } finally {
    personalLoading.value = false
  }
}

// 「换一批」（G3）：带已展示过的 id 请后端排除，拿到下一批；
// 候选池 500 / 每批 6，能翻 80 余批——真翻空了就清空排除集合从头再来
const refreshPersonalRecommend = async () => {
  if (personalLoading.value) return
  personalLoading.value = true
  try {
    const { getPersonalRecommend } = await import('@/api/recommend.js')
    let list = (await getPersonalRecommend(6, personalShownIds.value)) || []
    if (list.length === 0 && personalShownIds.value.length > 0) {
      personalShownIds.value = []
      list = (await getPersonalRecommend(6, [])) || []
    }
    if (list.length > 0) {
      applyPersonalList(list)   // 失败/空时不闪空，保留旧列表
    }
  } catch (error) {
    console.error('换一批失败', error)
  } finally {
    personalLoading.value = false
  }
}

const updateViewportWidth = () => {
  const el = recommendViewportRef.value
  if (!el) return
  const parentWidth = el.parentElement.clientWidth
  viewportWidth.value = parentWidth
  canScroll.value = recommendList.value.length * ONE_STEP - GAP > parentWidth
  if (!canScroll.value) {
    el.scrollLeft = 0
  }
}

const startRecommendTimer = () => {
  if (recommendTimer) return
  if (recommendList.value.length === 0) return
  recommendTimer = setInterval(() => {
    scrollRecommend(1)
  }, 2000)
}

const pauseRecommend = () => {
  if (recommendTimer) {
    clearInterval(recommendTimer)
    recommendTimer = null
  }
}

const resumeRecommend = () => {
  startRecommendTimer()
}

const scrollRecommend = (direction) => {
  const el = recommendViewportRef.value
  if (!el) return
  const originCount = recommendList.value.length
  const originWidth = originCount * ONE_STEP

  if (direction > 0) {
    if (el.scrollLeft >= originWidth - 5) {
      el.style.scrollBehavior = 'auto'
      el.scrollLeft = el.scrollLeft - originWidth
      requestAnimationFrame(() => {
        el.style.scrollBehavior = 'smooth'
        el.scrollTo({ left: el.scrollLeft + ONE_STEP, behavior: 'smooth' })
      })
    } else {
      el.scrollTo({ left: el.scrollLeft + ONE_STEP, behavior: 'smooth' })
    }
  } else {
    if (el.scrollLeft <= 5) {
      el.style.scrollBehavior = 'auto'
      el.scrollLeft = originWidth + el.scrollLeft
      requestAnimationFrame(() => {
        el.style.scrollBehavior = 'smooth'
        el.scrollTo({ left: el.scrollLeft - ONE_STEP, behavior: 'smooth' })
      })
    } else {
      el.scrollTo({ left: el.scrollLeft - ONE_STEP, behavior: 'smooth' })
    }
  }

  if (recommendTimer) {
    clearInterval(recommendTimer)
    recommendTimer = null
    startRecommendTimer()
  }
}

const getRankClass = (index) => {
  if (index === 0) return 'rank-gold'
  if (index === 1) return 'rank-silver'
  if (index === 2) return 'rank-bronze'
  return 'rank-normal'
}

const getCoverStatusLabel = (article) => {
  if (article.isSerial === 1) {
    return article.serialStatus === 'FINISHED' ? '已完结' : '连载中'
  }
  return ''
}

const getCoverStatusClass = (article) => {
  if (article.isSerial === 1) {
    return article.serialStatus === 'FINISHED' ? 'finished' : 'ongoing'
  }
  return ''
}

const getWordCount = (words) => {
  if (!words || words === 0) return '0字'
  if (words > 10000) return (words / 10000).toFixed(1) + '万字'
  return words + '字'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  return date.toLocaleDateString('zh-CN')
}

const handleResize = () => {
  updateViewportWidth()
}

onMounted(() => {
  loadBanners()
  loadCategories()
  loadRecommend()
  loadPersonalRecommend()
  loadArticles('replace')
  loadUnreadCount()
  window.addEventListener('resize', handleResize)
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  if (recommendTimer) {
    clearInterval(recommendTimer)
    recommendTimer = null
  }
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
/* ===== 全局 ===== */
.home-container {
  min-height: 100vh;
  background: #f5f0e8;
}

/* ===== 顶部导航 ===== */
.home-header {
  background: linear-gradient(135deg, #2c1810, #4a2c20);
  padding: 0 40px;
  height: 64px;
  display: flex;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(0,0,0,0.3);
}
.header-content {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.logo-icon { font-size: 28px; }
.logo-text { font-size: 24px; font-weight: 700; color: #f0d5b0; letter-spacing: 2px; }
.header-actions { display: flex; align-items: center; gap: 12px; }

.btn-write { background: #f0d5b0; color: #2c1810; border: none; font-weight: 600; }
.btn-write:hover { background: #e8c8a0; }
.btn-admin { background: #8b6b4f; color: #f0d5b0; border: none; }
.btn-admin:hover { background: #7a5d43; }
.btn-icon { background: transparent; border: none; font-size: 20px; padding: 4px 8px; color: #f0d5b0; }
.btn-icon:hover { background: rgba(255,255,255,0.1); }
.user-info {
  display: flex; align-items: center; gap: 4px; cursor: pointer;
  color: #f0d5b0; padding: 6px 12px; border-radius: 20px; font-size: 14px;
}
.user-info:hover { background: rgba(255,255,255,0.1); }

.user-avatar {
  margin-right: 6px;
  background: #f0d5b0;
  color: #2c1810;
  font-weight: 600;
  font-size: 12px;
  flex-shrink: 0;
}

/* ===== 轮播图 ===== */
.banner-wrapper { max-width: 1400px; margin: 0 auto; padding: 16px 40px 0 40px; }
.banner-item { width: 100%; height: 100%; position: relative; cursor: pointer; border-radius: 8px; overflow: hidden; }
.banner-item img { width: 100%; height: 100%; object-fit: cover; }
.banner-item .banner-text { position: absolute; bottom: 40px; left: 40px; color: #fff; text-shadow: 0 2px 12px rgba(0,0,0,0.6); }
.banner-item .banner-text h2 { font-size: 28px; margin: 0; font-weight: 700; }
.el-carousel { border-radius: 8px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }

/* ===== 筛选栏 ===== */
.filter-bar { padding: 16px 40px; background: #fff9f0; border-bottom: 1px solid #e8ddd0; }
.filter-content { max-width: 1400px; margin: 0 auto; display: flex; gap: 12px; flex-wrap: wrap; align-items: center; }

/* ===== 热门推荐 ===== */
/* 🆕 为你推荐 */
.for-you-section { max-width: 1400px; margin: 0 auto; padding: 20px 40px 8px 40px; }
/* 「换一批」按钮（G3）：放在「为你推荐」标题行右侧，低调不抢戏 */
.for-you-refresh {
  border: none;
  background: transparent;
  color: #8a6d3b;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  padding: 2px 6px;
  border-radius: 6px;
  transition: background 0.2s;
}
.for-you-refresh:hover:not(:disabled) { background: #fdf3e3; }
.for-you-refresh:disabled { opacity: 0.5; cursor: not-allowed; }
.for-you-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; }
.for-you-card {
  display: flex;
  gap: 12px;
  background: #fff;
  border-radius: 10px;
  padding: 12px;
  cursor: pointer;
  transition: box-shadow 0.2s, transform 0.2s;
}
.for-you-card:hover { box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1); transform: translateY(-2px); }
.for-you-cover {
  width: 68px;
  height: 92px;
  flex-shrink: 0;
  border-radius: 6px;
  overflow: hidden;
  background: #f5f0e8;
  box-shadow: 0 0 0 1px rgba(44, 24, 16, 0.10), 0 2px 6px rgba(44, 24, 16, 0.10);
  display: flex;
  align-items: center;
  justify-content: center;
}
.for-you-cover img { width: 100%; height: 100%; object-fit: cover; }
.for-you-cover-placeholder { font-size: 24px; }
.for-you-info { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 3px; }
.for-you-title {
  font-size: 14px;
  font-weight: 500;
  color: #3d2c1e;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.for-you-author { font-size: 12px; color: #a89888; }
.for-you-stats { font-size: 12px; color: #b5a89a; }
.for-you-reason {
  font-size: 11px;
  color: #8b6b4f;
  background: #f3ece2;
  border-radius: 4px;
  padding: 2px 6px;
  align-self: flex-start;
  margin-top: auto;
}

.recommend-section { max-width: 1400px; margin: 0 auto; padding: 20px 40px 8px 40px; }
.recommend-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.recommend-title { font-size: 22px; font-weight: 700; color: #2c1810; letter-spacing: 1px; }
.recommend-subtitle { font-size: 13px; color: #8b6b4f; }

.recommend-wrapper { position: relative; }

.recommend-viewport {
  overflow-x: auto;
  overflow-y: hidden;
  padding: 8px 4px 16px 4px;
  scroll-behavior: smooth;
  scrollbar-width: none;
}
.recommend-viewport::-webkit-scrollbar { display: none; }

.recommend-track {
  display: flex;
  gap: 16px;
}

.rec-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 10;
  width: 36px;
  height: 56px;
  border: none;
  border-radius: 4px;
  background: rgba(44, 24, 16, 0.55);
  color: #f0d5b0;
  font-size: 24px;
  cursor: pointer;
  transition: background 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  line-height: 1;
}
.rec-arrow:hover { background: rgba(44, 24, 16, 0.85); }
.rec-arrow-left { left: -10px; }
.rec-arrow-right { right: -10px; }

.rec-card {
  flex: 0 0 150px;
  cursor: pointer;
  border-radius: 6px;
  overflow: hidden;
  background: #fffbf5;
  box-shadow: 0 2px 8px rgba(44,24,16,0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.rec-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(44,24,16,0.16); }
.rec-cover { position: relative; width: 100%; aspect-ratio: 4/5; background: #e8ddd0; overflow: hidden; }
.rec-cover img { width: 100%; height: 100%; object-fit: cover; }
.rec-cover-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  font-size: 48px; color: #b5a89a; background: linear-gradient(135deg, #f0ebe3, #e8ddd0);
}

.rec-rank {
  position: absolute; top: 8px; left: 8px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-weight: 800; color: #fff; z-index: 2;
  box-shadow: 0 4px 12px rgba(0,0,0,0.25);
  border: 2px solid #fffbf5;
}
.rank-gold { background: linear-gradient(135deg, #ffd700, #ff8c00); width: 44px; height: 44px; font-size: 20px; }
.rank-silver { background: linear-gradient(135deg, #e0e0e0, #a0a0a0); width: 38px; height: 38px; font-size: 17px; }
.rank-bronze { background: linear-gradient(135deg, #e8a87c, #cd7f32); width: 32px; height: 32px; font-size: 14px; }
.rank-normal { background: rgba(44, 24, 16, 0.6); width: 26px; height: 26px; font-size: 12px; }

.rec-info { padding: 10px 12px; }
.rec-title {
  font-size: 14px; font-weight: 600; color: #2c1810;
  display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden;
}
.rec-author { font-size: 12px; color: #8b6b4f; }
.rec-stats { font-size: 12px; color: #a89888; }

/* ===== 作品列表 ===== */
.book-shelf { max-width: 1400px; margin: 0 auto; padding: 16px 40px 100px 40px; }
.shelf-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 20px; }

.book-item {
  display: flex; gap: 14px; padding: 14px 16px; background: #fffbf5;
  border-radius: 8px; box-shadow: 0 2px 8px rgba(44, 24, 16, 0.06);
  cursor: pointer; transition: transform 0.3s ease, box-shadow 0.3s ease;
  min-width: 0;
  overflow: hidden;
}
.book-item:hover { transform: translateY(-4px); box-shadow: 0 8px 28px rgba(44, 24, 16, 0.14); }

.book-cover {
  flex: 0 0 100px; width: 100px; aspect-ratio: 4/5;
  background: #e8ddd0; border-radius: 4px; overflow: hidden; position: relative;
}
.book-cover img { width: 100%; height: 100%; object-fit: cover; }
.book-cover-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  font-size: 40px; color: #b5a89a; background: linear-gradient(135deg, #f0ebe3, #e8ddd0);
}
.book-status {
  position: absolute; bottom: 4px; right: 4px; padding: 1px 8px; border-radius: 8px;
  font-size: 10px; font-weight: 600; color: #fff;
}
.book-status.finished { background: #6f8f5f; }
.book-status.ongoing { background: #c08a4a; }

.book-detail {
  flex: 1; display: flex; flex-direction: column; justify-content: space-between;
  min-width: 0; padding: 2px 0;
  overflow: hidden;
}
.book-title {
  font-size: 15px; font-weight: 700; color: #2c1810;
  display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden;
  word-break: break-all;
  max-width: 100%;
}
.book-author {
  font-size: 12px; color: #8b6b4f;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.book-meta { display: flex; align-items: center; gap: 4px; font-size: 11px; color: #a89888; overflow: hidden; }
.book-summary {
  font-size: 12px; color: #7a6a5a;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
  line-height: 1.5; margin-top: 2px;
  word-break: break-all;
}
.book-footer {
  display: flex; justify-content: space-between; font-size: 11px; color: #a89888;
  margin-top: 4px; padding-top: 4px; border-top: 1px solid #f0ebe3;
}
.book-footer span:last-child { color: #d4885a; }

.meta-serial { font-weight: 600; }
.meta-serial.ongoing { color: #c08a4a; }
.meta-serial.finished { color: #6f8f5f; }
.meta-chapters { color: #a89888; }
.meta-type { color: #a89888; }
.meta-words { color: #a89888; }

/* 🆕 首页卡片标签文字 */
.book-tags-text {
  font-size: 12px;
  color: #b07d4b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-top: 2px;
}

/* 空列表、加载中、没有更多 */
.empty-tip { padding: 60px 0; }
.load-more-tip {
  text-align: center; padding: 20px; color: #8b6b4f; font-size: 14px;
}
.no-more-tip {
  text-align: center; padding: 20px; color: #a89888; font-size: 14px;
  letter-spacing: 2px;
}

/* 分页悬浮固定右下角 */
.pagination-float {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 99;
  background: rgba(255, 251, 245, 0.96);
  border-radius: 12px;
  padding: 8px 12px;
  box-shadow: 0 4px 20px rgba(44, 24, 16, 0.18);
  backdrop-filter: blur(8px);
  border: 1px solid #e8ddd0;
}

/* ===== 响应式 ===== */
@media (max-width: 1200px) {
  .shelf-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; }
  .for-you-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 768px) {
  .shelf-grid { grid-template-columns: repeat(1, minmax(0, 1fr)); gap: 12px; }
  .for-you-grid { grid-template-columns: repeat(1, minmax(0, 1fr)); }
  .home-header { padding: 0 16px; }
  .filter-bar { padding: 12px 16px; }
  .recommend-section { padding: 12px 16px; }
  .book-shelf { padding: 12px 16px 100px 16px; }
  .book-cover { flex: 0 0 80px; width: 80px; }
  .book-item { padding: 10px 12px; }
  .book-title { font-size: 14px; }
  .rec-arrow-left { left: 0; }
  .rec-arrow-right { right: 0; }
  .pagination-float {
    right: 12px;
    bottom: 12px;
    padding: 6px 8px;
  }
}
@media (max-width: 480px) {
  .book-cover { flex: 0 0 70px; width: 70px; }
  .book-summary { display: none; }
  .book-item { gap: 10px; }
  .pagination-float {
    right: 8px;
    bottom: 8px;
    padding: 4px 6px;
  }
}
</style>