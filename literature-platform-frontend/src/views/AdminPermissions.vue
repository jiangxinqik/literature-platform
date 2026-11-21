<template>
  <div class="perm-page">
    <el-alert type="info" :closable="false" show-icon class="perm-tip">
      权限修改保存后<strong>立即生效</strong>，对应角色无需重新登录——鉴权过滤器每个请求都会重新读取一次权限表。
    </el-alert>

    <div class="perm-layout" v-loading="loading">
      <aside class="role-list">
        <div class="list-title">角色</div>
        <div
          v-for="role in roles"
          :key="role.roleCode"
          class="role-item"
          :class="{ active: current && current.roleCode === role.roleCode }"
          @click="selectRole(role)"
        >
          <div class="role-main">
            <span class="role-name">{{ role.roleName }}</span>
            <span class="role-code">{{ role.roleCode }}</span>
          </div>
          <el-tag size="small" type="info">{{ (role.permissionIds || []).length }} 项</el-tag>
        </div>
      </aside>

      <section class="perm-panel" v-if="current">
        <header class="panel-header">
          <div class="panel-title">
            <h3>
              {{ current.roleName }}
              <span class="code">{{ current.roleCode }}</span>
            </h3>
            <p class="desc">{{ current.description }}</p>
          </div>
          <div class="actions">
            <el-button size="small" @click="handleSelectAll">全选</el-button>
            <el-button size="small" @click="handleClear">清空</el-button>
            <el-button size="small" type="primary" :loading="saving" @click="handleSave">保存</el-button>
          </div>
        </header>

        <el-checkbox-group v-model="checkedIds" class="perm-groups">
          <div v-for="group in groups" :key="group.key" class="perm-group">
            <div class="group-title">{{ group.name }}</div>
            <div class="group-items">
              <el-checkbox
                v-for="p in group.perms"
                :key="p.id"
                :value="p.id"
                :disabled="isLocked(p)"
              >
                {{ p.permissionName }}
                <span class="perm-code">{{ p.permissionCode }}</span>
              </el-checkbox>
            </div>
          </div>
        </el-checkbox-group>

        <p class="lock-tip" v-if="current.roleCode === 'ADMIN'">
          管理员的「角色管理」权限不可取消，否则将没有人能再进入本页面。
        </p>
      </section>

      <el-empty v-else description="暂无可配置的角色" />
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllPermissions, getRolePermissions, saveRolePermissions } from '../api/permission.js'

const GROUP_DEFS = [
  { key: 'user', name: '用户管理' },
  { key: 'role', name: '角色与权限' },
  { key: 'article', name: '作品管理' },
  { key: 'audit', name: '审核管理' },
  { key: 'report', name: '举报管理' },
  { key: 'recommend', name: '推荐管理' },
  { key: 'log', name: '系统日志' }
]

export default {
  name: 'AdminPermissions',
  setup() {
    const loading = ref(false)
    const saving = ref(false)
    const permissions = ref([])
    const roles = ref([])
    const current = ref(null)
    const checkedIds = ref([])

    // 按前缀分组；未在 GROUP_DEFS 里登记的新权限自动落到「其他权限」，
    // 避免以后新增权限码（如 report:*）在页面上"隐身"、勾不上也存不了
    const groups = computed(() => {
      const defs = GROUP_DEFS.map(def => ({
        ...def,
        perms: permissions.value
          .filter(p => (p.permissionCode || '').startsWith(def.key + ':'))
          .sort((a, b) => a.id - b.id)
      })).filter(g => g.perms.length > 0)

      const known = new Set(GROUP_DEFS.map(d => d.key))
      const rest = permissions.value
        .filter(p => !known.has((p.permissionCode || '').split(':')[0]))
        .sort((a, b) => a.id - b.id)
      if (rest.length > 0) {
        defs.push({ key: '__other', name: '其他权限', perms: rest })
      }
      return defs
    })

    // 管理员必须保留角色管理权限，避免把自己锁在门外
    const isLocked = (perm) =>
      current.value?.roleCode === 'ADMIN' && perm.permissionCode === 'role:manage'

    const selectRole = (role) => {
      current.value = role
      checkedIds.value = [...(role.permissionIds || [])]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const [perms, roleList] = await Promise.all([
          getAllPermissions(),
          getRolePermissions()
        ])
        permissions.value = perms || []
        roles.value = roleList || []
        if (roles.value.length > 0) {
          selectRole(roles.value[0])
        }
      } catch (e) {
        console.error('加载权限数据失败', e)
      } finally {
        loading.value = false
      }
    }

    const handleSelectAll = () => {
      checkedIds.value = permissions.value.map(p => p.id)
    }

    const handleClear = () => {
      checkedIds.value = permissions.value.filter(p => isLocked(p)).map(p => p.id)
    }

    const handleSave = async () => {
      if (!current.value) return
      saving.value = true
      try {
        await saveRolePermissions(current.value.roleCode, checkedIds.value)
        ElMessage.success('保存成功，权限已即时生效')

        const roleList = await getRolePermissions()
        roles.value = roleList || []
        const updated = roles.value.find(r => r.roleCode === current.value.roleCode)
        if (updated) {
          selectRole(updated)
        }
      } catch (e) {
        console.error('保存角色权限失败', e)
      } finally {
        saving.value = false
      }
    }

    onMounted(loadData)

    return {
      loading,
      saving,
      permissions,
      roles,
      current,
      checkedIds,
      groups,
      isLocked,
      selectRole,
      handleSelectAll,
      handleClear,
      handleSave
    }
  }
}
</script>

<style scoped>
.perm-page {
  padding: 4px 0;
}

.perm-tip {
  margin-bottom: 16px;
}

.perm-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.role-list {
  width: 210px;
  flex-shrink: 0;
  border: 1px solid #e6d6c0;
  border-radius: 8px;
  overflow: hidden;
}

.list-title {
  padding: 10px 14px;
  font-size: 13px;
  color: #7a6552;
  background: #f7efe2;
  border-bottom: 1px solid #e6d6c0;
}

.role-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  cursor: pointer;
  border-bottom: 1px solid #ece0cf;
  transition: background 0.2s;
}

.role-item:last-child {
  border-bottom: none;
}

.role-item:hover {
  background: #f2e9db;
}

.role-item.active {
  background: #fbe8d6;
  box-shadow: inset 3px 0 0 #8b6b4f;
}

.role-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.role-name {
  font-size: 14px;
  color: #2c1810;
}

.role-code {
  font-size: 12px;
  color: #7a6552;
}

.perm-panel {
  flex: 1;
  min-width: 0;
  border: 1px solid #e6d6c0;
  border-radius: 8px;
  padding: 16px 20px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid #ece0cf;
  margin-bottom: 16px;
}

.panel-title h3 {
  margin: 0 0 4px;
  font-size: 16px;
  font-weight: 500;
  color: #2c1810;
}

.panel-title .code {
  font-size: 12px;
  font-weight: 400;
  color: #7a6552;
  margin-left: 6px;
}

.panel-title .desc {
  margin: 0;
  font-size: 12px;
  color: #7a6552;
}

.actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.perm-group {
  margin-bottom: 18px;
}

.group-title {
  font-size: 13px;
  font-weight: 500;
  color: #4a3626;
  margin-bottom: 8px;
  padding-left: 2px;
}

.group-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 24px;
}

.perm-code {
  font-size: 11px;
  color: #907c68;
  margin-left: 4px;
}

.lock-tip {
  margin: 8px 0 0;
  font-size: 12px;
  color: #c08a4a;
}
</style>
