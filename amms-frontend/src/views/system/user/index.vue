<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="用户名">
          <el-input v-model="query.username" placeholder="请输入用户名" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>用户列表</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="头像" width="70">
          <template #default="{ row }">
            <el-image
              v-if="row.avatar"
              :src="row.avatar"
              :preview-src-list="[row.avatar]"
              fit="cover"
              style="width:36px;height:36px;border-radius:50%"
            />
            <el-avatar v-else :size="36" :icon="UserFilled" />
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column prop="realName" label="真实姓名" width="110" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.roleCode)" size="small">
              {{ row.roleName || row.roleCode || '未分配' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="155">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="130">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top:16px;justify-content:flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- 新增用户对话框 -->
    <el-dialog v-model="createDialogVisible" title="新增用户" width="480px" @close="resetCreateForm">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="90px">
        <el-form-item label="头像">
          <el-upload :http-request="handleCreateAvatarUpload" :show-file-list="false" accept="image/*">
            <el-image
              v-if="createForm.avatar"
              :src="createForm.avatar"
              fit="cover"
              style="width:80px;height:80px;border-radius:50%;cursor:pointer"
            />
            <el-button v-else type="primary" plain :icon="Upload">上传头像</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="createForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="createForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="createForm.password" type="password" placeholder="请输入初始密码" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="roleCode">
          <el-select v-model="createForm.roleCode" placeholder="请选择角色" style="width:100%">
            <el-option v-for="r in roleOptions" :key="r.roleCode" :label="r.roleName" :value="r.roleCode" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑用户" width="480px" @close="resetEditForm">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="90px">
        <el-form-item label="头像">
          <el-upload :http-request="handleEditAvatarUpload" :show-file-list="false" accept="image/*">
            <el-image
              v-if="editForm.avatar"
              :src="editForm.avatar"
              fit="cover"
              style="width:80px;height:80px;border-radius:50%;cursor:pointer"
            />
            <el-button v-else type="primary" plain :icon="Upload">上传头像</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input :value="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="roleCode">
          <el-select v-model="editForm.roleCode" placeholder="请选择角色" style="width:100%">
            <el-option v-for="r in roleOptions" :key="r.roleCode" :label="r.roleName" :value="r.roleCode" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Upload, UserFilled } from '@element-plus/icons-vue'
import request from '@/api/request'
import { uploadAvatarForUser, uploadAvatarImage } from '@/api/auth'
import { getAllRoles } from '@/api/role'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const roleOptions = ref([])

const query = reactive({ page: 1, size: 10, username: '' })

// 角色标签颜色映射
const roleTagType = (code) => {
  const map = { ADMIN: 'danger', ASSET_MANAGER: 'warning', DISPATCHER: 'success', OPERATOR: '', VIEWER: 'info' }
  return map[code] || 'info'
}

function formatDateTime(dt) {
  if (!dt) return ''
  return String(dt).replace('T', ' ').slice(0, 16)
}

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/system/users', { params: query })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

async function loadRoles() {
  const res = await getAllRoles()
  roleOptions.value = res.data || []
}

function resetQuery() {
  query.username = ''
  query.page = 1
  loadData()
}

// 启用/禁用
async function handleStatusChange(row) {
  try {
    await request.put(`/system/users/${row.id}/status`, { status: row.status })
    ElMessage.success(row.status === 1 ? '用户已启用' : '用户已禁用')
  } catch {
    row.status = row.status === 1 ? 0 : 1
  }
}

// 删除
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除用户"${row.username}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/system/users/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

// ---- 新增 ----
const createDialogVisible = ref(false)
const createFormRef = ref()
const createForm = reactive({ username: '', realName: '', phone: '', password: '', roleCode: '', avatar: '' })
const createdUserId = ref(null)
const createRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入初始密码', trigger: 'blur' }, { min: 6, message: '密码不少于6位', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

function openCreate() {
  createDialogVisible.value = true
}

function resetCreateForm() {
  createFormRef.value?.resetFields()
  Object.assign(createForm, { username: '', realName: '', phone: '', password: '', roleCode: '', avatar: '' })
}

async function handleCreateAvatarUpload({ file }) {
  try {
    const res = await uploadAvatarImage(file)
    createForm.avatar = res.data
    ElMessage.success('头像上传成功')
  } catch {
    ElMessage.error('头像上传失败')
  }
}

async function submitCreate() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await request.post('/system/users', createForm)
    ElMessage.success('用户创建成功')
    createDialogVisible.value = false
    loadData()
  } finally { submitting.value = false }
}

// ---- 编辑 ----
const editDialogVisible = ref(false)
const editFormRef = ref()
const editForm = reactive({ id: null, username: '', realName: '', phone: '', roleCode: '', avatar: '' })
const editRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

function openEdit(row) {
  Object.assign(editForm, { id: row.id, username: row.username, realName: row.realName, phone: row.phone, roleCode: row.roleCode, avatar: row.avatar || '' })
  editDialogVisible.value = true
}

async function handleEditAvatarUpload({ file }) {
  try {
    const res = await uploadAvatarForUser(editForm.id, file)
    editForm.avatar = res.data
    ElMessage.success('头像上传成功')
  } catch {
    ElMessage.error('头像上传失败')
  }
}

function resetEditForm() {
  editFormRef.value?.resetFields()
}

async function submitEdit() {
  const valid = await editFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await request.put(`/system/users/${editForm.id}`, {
      realName: editForm.realName,
      phone: editForm.phone,
      roleCode: editForm.roleCode
    })
    ElMessage.success('用户信息已更新')
    editDialogVisible.value = false
    loadData()
  } finally { submitting.value = false }
}

onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<style scoped>
.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}
</style>
