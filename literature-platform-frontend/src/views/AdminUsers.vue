<template>
  <div class="admin-users-page">
    <div class="page-header">
      <h2>👥 用户管理</h2>
      <span class="total-count">共 {{ total }} 位用户</span>
    </div>

    <!-- 搜索栏 -->
    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索用户名/昵称/邮箱..."
        prefix-icon="Search"
        style="width: 300px"
        clearable
        @keyup.enter="loadUsers"
        @clear="loadUsers"
      />
      <el-select
        v-model="filterRole"
        placeholder="全部角色"
        clearable
        style="width: 150px"
        @change="loadUsers"
      >
        <el-option label="全部" value="" />
        <el-option label="管理员" value="ADMIN" />
        <el-option label="作者" value="AUTHOR" />
        <el-option label="审核员" value="AUDITOR" />
        <el-option label="普通用户" value="READER" />
        <el-option label="游客" value="GUEST" />
      </el-select>
      <el-select
        v-model="filterStatus"
        placeholder="全部状态"
        clearable
        style="width: 130px"
        @change="loadUsers"
      >
        <el-option label="全部" value="" />
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadUsers">搜索</el-button>
    </div>

    <!-- 工具栏：新建用户 + 导出 -->
    <div class="toolbar">
      <el-button type="primary" @click="openCreate">➕ 新建用户</el-button>
      <el-button type="success" @click="handleExport">📊 导出Excel</el-button>
    </div>

    <!-- 用户列表 -->
    <div class="table-wrapper" v-loading="loading">
      <el-table :data="userList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="160" />
        <el-table-column prop="role" label="角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)" size="small">
              {{ getRoleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <template v-if="row.id !== currentUserId">
              <el-button
                v-if="row.status === 1"
                size="small"
                type="warning"
                @click="handleBan(row)"
              >
                禁用
              </el-button>
              <el-button
                v-else
                size="small"
                type="success"
                @click="handleUnban(row)"
              >
                启用
              </el-button>
              <el-button
                size="small"
                type="danger"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
            <span v-else style="color: #7a6552; font-size: 13px;">当前账号</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:page-size="pageSize"
          v-model:current-page="pageNum"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadUsers"
          @current-change="loadUsers"
        />
      </div>
    </div>

    <!-- 新建用户 -->
    <el-dialog v-model="showCreate" title="新建用户" width="480px" @closed="resetCreate">
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="3-20 位字母、数字或下划线" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" show-password placeholder="不少于 6 位" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="createForm.nickname" placeholder="不填则与用户名相同" clearable />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="createForm.email" placeholder="选填" clearable />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="createForm.role" style="width: 100%">
            <el-option label="普通用户（读者）" value="READER" />
            <el-option label="作者" value="AUTHOR" />
            <el-option label="审核员" value="AUDITOR" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <p class="create-tip">💡 密码使用 BCrypt 加密存储；用户名与邮箱不可重复。</p>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">确定创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminUsers, banUser, unbanUser, deleteUser, createUser } from '@/api/admin.js'
import { exportUsers } from '@/api/export.js'

export default {
  name: 'AdminUsers',
  setup() {
    const loading = ref(false)
    const userList = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(10)
    const keyword = ref('')
    const filterRole = ref('')
    const filterStatus = ref('')

    // ---------- 新建用户 ----------
    const showCreate = ref(false)
    const creating = ref(false)
    const createRef = ref(null)
    const createForm = reactive({
      username: '',
      password: '',
      nickname: '',
      email: '',
      role: 'READER',
    })
    const createRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度需为 3-20 个字符', trigger: 'blur' },
        { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' },
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码不能少于 6 位', trigger: 'blur' },
      ],
      email: [
        { pattern: /^$|^[\w.%+-]+@[\w.-]+\.[A-Za-z]{2,}$/, message: '邮箱格式不正确', trigger: 'blur' },
      ],
      role: [{ required: true, message: '请选择角色', trigger: 'change' }],
    }

    const openCreate = () => {
      resetCreate()
      showCreate.value = true
    }

    const resetCreate = () => {
      createForm.username = ''
      createForm.password = ''
      createForm.nickname = ''
      createForm.email = ''
      createForm.role = 'READER'
      createRef.value?.clearValidate()
    }

    const handleCreate = async () => {
      if (!createRef.value) return
      const valid = await createRef.value.validate().catch(() => false)
      if (!valid) return
      creating.value = true
      try {
        await createUser({ ...createForm })
        ElMessage.success('用户创建成功 ✅')
        showCreate.value = false
        pageNum.value = 1
        loadUsers()
      } catch (error) {
        if (error?.statusCode === 409) {
          ElMessage.warning(error.message || '用户名或邮箱已存在')
        } else {
          ElMessage.error(error.message || '创建失败，请稍后重试')
        }
      } finally {
        creating.value = false
      }
    }

    const currentUserId = computed(() => {
      const userStr = localStorage.getItem('user')
      if (!userStr) return null
      try {
        return JSON.parse(userStr).id
      } catch {
        return null
      }
    })

    const loadUsers = async () => {
      loading.value = true
      try {
        const res = await getAdminUsers({
          page: pageNum.value,
          size: pageSize.value,
          keyword: keyword.value || undefined,
          role: filterRole.value || undefined,
          status: filterStatus.value !== '' ? filterStatus.value : undefined,
        })
        userList.value = res?.list || []
        total.value = res?.total || 0
      } catch (error) {
        console.error('加载用户列表失败:', error)
        ElMessage.error('加载失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const handleExport = async () => {
      try {
        await exportUsers()
        ElMessage.success('导出成功 ✅')
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败，请稍后重试')
      }
    }

    const handleBan = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要禁用用户 "${row.username}" 吗？`, '提示', {
          confirmButtonText: '确定禁用',
          cancelButtonText: '取消',
          type: 'warning',
        })
        await banUser(row.id)
        ElMessage.success('已禁用')
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('禁用失败:', error)
          ElMessage.error(error.response?.data?.msg || '操作失败')
        }
      }
    }

    const handleUnban = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要启用用户 "${row.username}" 吗？`, '提示', {
          confirmButtonText: '确定启用',
          cancelButtonText: '取消',
          type: 'info',
        })
        await unbanUser(row.id)
        ElMessage.success('已启用')
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('启用失败:', error)
          ElMessage.error(error.response?.data?.msg || '操作失败')
        }
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？此操作不可恢复！`, '危险操作', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'error',
        })
        await deleteUser(row.id)
        ElMessage.success('已删除')
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error(error.response?.data?.msg || '操作失败')
        }
      }
    }

    const getRoleType = (role) => {
      const map = {
        ADMIN: 'danger',
        AUTHOR: 'primary',
        AUDITOR: 'warning',
        READER: 'success',
        GUEST: 'info',
      }
      return map[role] || 'info'
    }

    const getRoleLabel = (role) => {
      const map = {
        ADMIN: '管理员',
        AUTHOR: '作者',
        AUDITOR: '审核员',
        READER: '普通用户',
        GUEST: '游客',
      }
      return map[role] || role
    }

    onMounted(() => {
      loadUsers()
    })

    return {
      loading,
      userList,
      total,
      pageNum,
      pageSize,
      keyword,
      filterRole,
      filterStatus,
      currentUserId,
      loadUsers,
      handleBan,
      handleUnban,
      handleDelete,
      getRoleType,
      getRoleLabel,
      handleExport,
      // 新建用户
      showCreate,
      creating,
      createRef,
      createForm,
      createRules,
      openCreate,
      resetCreate,
      handleCreate
    }
  },
}
</script>

<style scoped>
.admin-users-page {
  padding: 20px 30px;
  min-height: 100vh;
  background: #f2e9db;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 22px;
  font-weight: 600;
  color: #2c1810;
  margin: 0;
}

.total-count {
  font-size: 14px;
  color: #7a6552;
}

.filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 12px;
  background: #fffdf9;
  padding: 16px 20px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.table-wrapper {
  background: #fffdf9;
  border-radius: 8px;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
}

.create-tip {
  margin: 4px 0 0 80px;
  font-size: 12px;
  color: #7a6552;
  line-height: 1.6;
}
</style>