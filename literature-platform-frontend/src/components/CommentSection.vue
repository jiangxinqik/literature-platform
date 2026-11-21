<template>
    <div class="comment-section">
        <h3 class="comment-title">💬 评论 ({{ totalComments }})</h3>

        <!-- 写评论框 -->
        <div v-if="isLoggedIn && !isGuest" class="comment-input-box">
            <el-input
                v-model="newCommentContent"
                type="textarea"
                :rows="3"
                placeholder="说点什么..."
                maxlength="500"
                show-word-limit
            />
            <div class="comment-actions">
                <el-button type="primary" @click="submitComment" :loading="submitting">
                    发表评论
                </el-button>
            </div>
        </div>
        <div v-else-if="isGuest" class="login-tip">
            <el-alert title="游客不能评论，请先注册登录" type="warning" :closable="false" />
        </div>
        <div v-else class="login-tip">
            <el-alert title="请先登录后发表评论" type="info" :closable="false" />
        </div>

        <!-- 评论列表 -->
        <div v-if="loading" class="loading-tip">
            <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="comments.length === 0" class="empty-tip">
            <el-empty description="暂无评论，快来抢沙发吧！" />
        </div>
        <div v-else class="comment-list">
            <!-- ========== 第 1 层：顶级评论 ========== -->
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-top">
                    <div class="comment-avatar">
                        <el-avatar :size="40">
                            {{ getAvatarText(comment.nickname || comment.username) }}
                        </el-avatar>
                    </div>
                    <div class="comment-body">
                        <div class="comment-user">
                            <span class="username">{{ comment.nickname || comment.username }}</span>
                            <span class="time">{{ formatTime(comment.createTime) }}</span>
                        </div>
                        <div class="comment-content">{{ comment.content }}</div>

                        <!-- 回复/删除/展开 同一行 -->
                        <div class="comment-tools">
                            <span v-if="!isGuest" class="tool-btn" @click="showReplyInput(comment.id, comment.userId, comment.nickname || comment.username)">
                                <el-icon><ChatDotRound /></el-icon> 回复
                            </span>
                            <!-- 🆕 权限控制：能删才显示 -->
                            <span v-if="canDelete(comment)" class="tool-btn delete-btn" @click="handleDelete(comment.id)">
                                <el-icon><Delete /></el-icon> 删除
                            </span>
                            <span v-if="getChildCount(comment) > 0" class="tool-btn expand-btn" @click="toggleExpand(comment.id)">
                                <template v-if="isExpanded(comment.id)">
                                    <el-icon><ArrowUp /></el-icon> 收起
                                </template>
                                <template v-else>
                                    <el-icon><ArrowDown /></el-icon> 查看 {{ getChildCount(comment) }} 条回复
                                </template>
                            </span>
                        </div>

                        <!-- 顶级评论下的回复输入框 -->
                        <div v-if="replyTargetId === comment.id" class="reply-input-box">
                            <el-input
                                v-model="replyContent"
                                type="textarea"
                                :rows="2"
                                :placeholder="'回复 @' + replyTargetNickname"
                                maxlength="500"
                                show-word-limit
                            />
                            <div class="reply-actions">
                                <el-button size="small" @click="cancelReply">取消</el-button>
                                <el-button size="small" type="primary" @click="submitReply(comment.id)" :loading="submitting">
                                    回复
                                </el-button>
                            </div>
                        </div>

                        <!-- ========== 第 2、3 层：默认折叠，展开后才显示 ========== -->
                        <div v-if="isExpanded(comment.id) && comment.children && comment.children.length > 0" class="child-comments">
                            <div v-for="child in comment.children" :key="child.id" class="child-comment-item">
                                <div class="child-comment-body">
                                    <span class="child-username">{{ child.nickname || child.username }}</span>
                                    <span v-if="child.replyToNickname" class="reply-to">
                                        回复 <span class="reply-target">@{{ child.replyToNickname }}</span>
                                    </span>
                                    <span class="child-time">{{ formatTime(child.createTime) }}</span>
                                    <div class="child-content">{{ child.content }}</div>
                                    <div class="child-tools">
                                        <span v-if="!isGuest" class="tool-btn" @click="showReplyInput(child.id, child.userId, child.nickname || child.username)">
                                            <el-icon><ChatDotRound /></el-icon> 回复
                                        </span>
                                        <!-- 🆕 权限控制：能删才显示 -->
                                        <span v-if="canDelete(child)" class="tool-btn delete-btn" @click="handleDelete(child.id)">
                                            <el-icon><Delete /></el-icon> 删除
                                        </span>
                                    </div>

                                    <!-- 第 2 层回复输入框 -->
                                    <div v-if="replyTargetId === child.id" class="reply-input-box">
                                        <el-input
                                            v-model="replyContent"
                                            type="textarea"
                                            :rows="2"
                                            :placeholder="'回复 @' + replyTargetNickname"
                                            maxlength="500"
                                            show-word-limit
                                        />
                                        <div class="reply-actions">
                                            <el-button size="small" @click="cancelReply">取消</el-button>
                                            <el-button size="small" type="primary" @click="submitReply(child.id)" :loading="submitting">
                                                回复
                                            </el-button>
                                        </div>
                                    </div>

                                    <!-- ========== 第 3 层：孙评论 ========== -->
                                    <div v-if="child.children && child.children.length > 0" class="grandchild-comments">
                                        <div v-for="grandchild in child.children" :key="grandchild.id" class="grandchild-comment-item">
                                            <div class="grandchild-comment-body">
                                                <span class="child-username">{{ grandchild.nickname || grandchild.username }}</span>
                                                <span v-if="grandchild.replyToNickname" class="reply-to">
                                                    回复 <span class="reply-target">@{{ grandchild.replyToNickname }}</span>
                                                </span>
                                                <span class="child-time">{{ formatTime(grandchild.createTime) }}</span>
                                                <div class="child-content">{{ grandchild.content }}</div>
                                                <div class="child-tools">
                                                    <!-- 🆕 权限控制：能删才显示 -->
                                                    <span v-if="canDelete(grandchild)" class="tool-btn delete-btn" @click="handleDelete(grandchild.id)">
                                                        <el-icon><Delete /></el-icon> 删除
                                                    </span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 🆕 分页 -->
        <div v-if="total > pageSize" class="pagination-wrapper">
            <el-pagination
                v-model:current-page="pageNum"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="handlePageChange"
            />
        </div>
    </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Delete, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import { createComment, getCommentList, deleteComment } from '@/api/comment.js'

export default {
    name: 'CommentSection',
    components: { ChatDotRound, Delete, ArrowDown, ArrowUp },
    props: {
        articleId: {
            type: Number,
            required: true
        },
        articleAuthorId: {
            type: Number,
            required: true
        }
    },
    setup(props) {
        const comments = ref([])
        const loading = ref(false)
        const submitting = ref(false)
        const newCommentContent = ref('')
        const replyContent = ref('')
        const replyTargetId = ref(null)
        const replyTargetUserId = ref(null)
        const replyTargetNickname = ref('')

        // 🆕 分页
        const pageNum = ref(1)
        const pageSize = ref(10)
        const total = ref(0)

        const expandedComments = ref(new Set())

        const currentUser = computed(() => {
            const userStr = localStorage.getItem('user')
            if (!userStr || userStr === 'undefined' || userStr === 'null') return null
            try {
                return JSON.parse(userStr)
            } catch {
                return null
            }
        })

        const isLoggedIn = computed(() => {
            const token = localStorage.getItem('token')
            return token && token !== 'undefined' && token !== 'null' && token.trim() !== ''
        })

        const isGuest = computed(() => {
            return currentUser.value?.role === 'GUEST'
        })

        // 🆕 核心：判断是否有权删除评论（和后端逻辑对齐）
        const canDelete = (comment) => {
            if (!currentUser.value || !isLoggedIn.value) return false
            if (isGuest.value) return false

            const user = currentUser.value
            const isAdmin = user.role === 'ADMIN'
            const isOwner = comment.userId === user.id
            const isArticleAuthor = props.articleAuthorId === user.id

            if (isAdmin) return true
            
            // 如果是文章作者，不能删管理员或审核员的评论（这里简单写一下，不深究角色，只要不是自己写的都允许）
            if (isArticleAuthor) {
                // 如果评论就是作者自己的，那当然能删
                if (isOwner) return true
                // 如果评论是别人的，作者也能删
                return true
            }
            
            return isOwner
        }

        // 总评论数（顶级 + 2 层子 + 3 层孙）
        const totalComments = computed(() => {
            let count = 0
            comments.value.forEach(top => {
                count += 1
                if (top.children) {
                    top.children.forEach(child => {
                        count += 1
                        if (child.children) {
                            count += child.children.length
                        }
                    })
                }
            })
            return count
        })

        const getAvatarText = (name) => {
            if (!name) return '用'
            return name.charAt(0).toUpperCase()
        }

        const getChildCount = (comment) => {
            if (!comment.children || comment.children.length === 0) return 0
            let count = comment.children.length
            comment.children.forEach(child => {
                if (child.children) {
                    count += child.children.length
                }
            })
            return count
        }

        const isExpanded = (commentId) => {
            return expandedComments.value.has(commentId)
        }

        const toggleExpand = (commentId) => {
            const newSet = new Set(expandedComments.value)
            if (newSet.has(commentId)) {
                newSet.delete(commentId)
            } else {
                newSet.add(commentId)
            }
            expandedComments.value = newSet
        }

        const loadComments = async () => {
            loading.value = true
            try {
                const res = await getCommentList(props.articleId, pageNum.value, pageSize.value)
                // 🆕 拆包：res 是 PageResult
                if (res && res.list) {
                    comments.value = res.list || []
                    total.value = res.total || 0
                } else if (Array.isArray(res)) {
                    comments.value = res
                    total.value = res.length
                } else {
                    comments.value = []
                    total.value = 0
                }
            } catch (error) {
                console.error('加载评论失败', error)
                ElMessage.error('加载评论失败')
            } finally {
                loading.value = false
            }
        }

        // 🆕 翻页
        const handlePageChange = (page) => {
            pageNum.value = page
            expandedComments.value = new Set()  // 翻页后折叠所有
            loadComments()
        }

        const submitComment = async () => {
            if (isGuest.value) {
                ElMessage.warning('游客不能评论，请先注册登录')
                return
            }
            if (!newCommentContent.value.trim()) {
                ElMessage.warning('请输入评论内容')
                return
            }
            submitting.value = true
            try {
                const res = await createComment({
                    articleId: props.articleId,
                    parentId: 0,
                    content: newCommentContent.value.trim()
                })
                if (res) {
                    ElMessage.success('评论成功')
                    newCommentContent.value = ''
                    pageNum.value = 1  // 🆕 回到第 1 页
                    await loadComments()
                } else {
                    ElMessage.error('评论失败')
                }
            } catch (error) {
                console.error('评论失败:', error)
            } finally {
                submitting.value = false
            }
        }

        const showReplyInput = (commentId, userId, nickname) => {
            if (!isLoggedIn.value) {
                ElMessage.warning('请先登录')
                return
            }
            if (isGuest.value) {
                ElMessage.warning('游客不能回复，请先注册登录')
                return
            }
            if (replyTargetId.value === commentId) {
                cancelReply()
                return
            }
            replyTargetId.value = commentId
            replyTargetUserId.value = userId
            replyTargetNickname.value = nickname || '用户'
            replyContent.value = ''
        }

        const cancelReply = () => {
            replyTargetId.value = null
            replyTargetUserId.value = null
            replyTargetNickname.value = ''
            replyContent.value = ''
        }

        const submitReply = async (parentId) => {
            if (isGuest.value) {
                ElMessage.warning('游客不能回复，请先注册登录')
                return
            }
            if (!replyContent.value.trim()) {
                ElMessage.warning('请输入回复内容')
                return
            }
            submitting.value = true
            try {
                const res = await createComment({
                    articleId: props.articleId,
                    parentId: parentId,
                    replyToUserId: replyTargetUserId.value,
                    content: replyContent.value.trim()
                })
                if (res) {
                    ElMessage.success('回复成功')
                    replyContent.value = ''
                    cancelReply()
                    if (parentId !== 0) {
                        const topId = findTopLevelId(parentId)
                        if (topId) {
                            const newSet = new Set(expandedComments.value)
                            newSet.add(topId)
                            expandedComments.value = newSet
                        }
                    }
                    await loadComments()
                } else {
                    ElMessage.error('回复失败')
                }
            } catch (error) {
                console.error('回复失败:', error)
            } finally {
                submitting.value = false
            }
        }

        const findTopLevelId = (commentId) => {
            for (const top of comments.value) {
                if (top.id === commentId) return top.id
                if (top.children) {
                    for (const child of top.children) {
                        if (child.id === commentId) return top.id
                        if (child.children) {
                            for (const gc of child.children) {
                                if (gc.id === commentId) return top.id
                            }
                        }
                    }
                }
            }
            return null
        }

        const handleDelete = async (commentId) => {
            if (!isLoggedIn.value) {
                ElMessage.warning('请先登录')
                return
            }
            if (isGuest.value) {
                ElMessage.warning('游客不能删除评论，请先注册登录')
                return
            }

            try {
                await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                })
                const res = await deleteComment(commentId)
                if (res) {
                    ElMessage.success('删除成功')
                    await loadComments()
                } else {
                    ElMessage.error('删除失败')
                }
            } catch (error) {
                if (error !== 'cancel') {
                    console.error('删除失败', error)
                    const msg = error.response?.data?.msg || '删除失败，请稍后重试'
                    ElMessage.error(msg)
                }
            }
        }

        const formatTime = (time) => {
            if (!time) return ''
            const date = new Date(time)
            const now = new Date()
            const diff = (now - date) / 1000
            if (diff < 60) return '刚刚'
            if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
            if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
            if (diff < 172800) return '昨天'
            if (diff < 259200) return '前天'
            return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        }

        onMounted(() => {
            loadComments()
        })

        return {
            comments,
            loading,
            submitting,
            newCommentContent,
            replyContent,
            replyTargetId,
            replyTargetNickname,
            isLoggedIn,
            isGuest,
            currentUser,
            canDelete,  // 🆕 返回出去
            totalComments,
            pageNum,
            pageSize,
            total,
            getAvatarText,
            getChildCount,
            isExpanded,
            toggleExpand,
            submitComment,
            showReplyInput,
            cancelReply,
            submitReply,
            handleDelete,
            formatTime,
            loadComments,
            handlePageChange
        }
    }
}
</script>

<style scoped>
.comment-section {
    padding: 20px 0;
}
.comment-title {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 20px;
    color: #3d2c1e;
}
.comment-input-box {
    margin-bottom: 20px;
}
.comment-actions {
    margin-top: 10px;
    text-align: right;
}
.login-tip {
    margin-bottom: 20px;
}
.loading-tip {
    padding: 20px 0;
}
.empty-tip {
    padding: 40px 0;
}
.comment-list {
    margin-top: 20px;
}
.comment-item {
    margin-bottom: 20px;
    border-bottom: 1px solid #f0f0f0;
    padding-bottom: 15px;
}
.comment-top {
    display: flex;
    gap: 12px;
}
.comment-avatar {
    flex-shrink: 0;
}
.comment-body {
    flex: 1;
    min-width: 0;
}
.comment-user {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
}
.username {
    font-weight: 600;
    color: #3d2c1e;
}
.time {
    color: #a89888;
    font-size: 12px;
}
.comment-content {
    margin: 8px 0;
    line-height: 1.6;
    color: #3d2c1e;
    word-break: break-all;
}
.comment-tools {
    display: flex;
    gap: 16px;
    margin-top: 6px;
}
.tool-btn {
    cursor: pointer;
    color: #a89888;
    font-size: 13px;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    transition: color 0.2s;
}
.tool-btn:hover {
    color: #409EFF;
}
.delete-btn:hover {
    color: #F56C6C !important;
}
.expand-btn:hover {
    color: #409EFF !important;
}
.reply-input-box {
    margin-top: 12px;
}
.reply-actions {
    margin-top: 8px;
    display: flex;
    gap: 10px;
    justify-content: flex-end;
}
.child-comments {
    margin-top: 12px;
    padding-left: 12px;
    border-left: 2px solid #e4e7ed;
}
.child-comment-item {
    padding: 10px 0;
    border-bottom: 1px dashed #f0f0f0;
}
.child-comment-item:last-child {
    border-bottom: none;
}
.child-comment-body {
    position: relative;
}
.child-username {
    font-weight: 600;
    color: #3d2c1e;
    font-size: 14px;
}
.reply-to {
    color: #a89888;
    font-size: 13px;
    margin: 0 4px;
}
.reply-target {
    color: #409EFF;
    font-weight: 500;
}
.child-time {
    color: #a89888;
    font-size: 12px;
    margin-left: 10px;
}
.child-content {
    margin: 6px 0 4px 0;
    line-height: 1.6;
    color: #3d2c1e;
    word-break: break-all;
    font-size: 14px;
}
.child-tools {
    display: flex;
    gap: 16px;
    margin-top: 4px;
}
.grandchild-comments {
    margin-top: 10px;
    padding-left: 16px;
    border-left: 2px solid #f0f0f0;
}
.grandchild-comment-item {
    padding: 8px 0;
    border-bottom: 1px dashed #f7f1e8;
}
.grandchild-comment-item:last-child {
    border-bottom: none;
}
.grandchild-comment-body {
    position: relative;
}

/* 🆕 分页 */
.pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 20px;
    padding-top: 16px;
    border-top: 1px solid #f0f0f0;
}
</style>