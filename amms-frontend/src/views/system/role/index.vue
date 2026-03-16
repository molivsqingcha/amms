<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" placeholder="请输入角色名称" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:100px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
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
          <span>角色列表</span>
          <el-button type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="roleCode" label="角色编码" width="160" />
        <el-table-column prop="roleName" label="角色名称" width="140" />
        <el-table-column label="系统内置" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isSystem === 1 ? 'danger' : 'info'" size="small">
              {{ row.isSystem === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              :disabled="row.isSystem === 1"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
        <el-table-column label="创建时间" width="155">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="openAssignResource(row)">分配资源</el-button>
            <el-button link type="danger" :disabled="row.isSystem === 1" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增角色对话框 -->
    <el-dialog v-model="createDialogVisible" title="新增角色" width="460px" @close="resetCreateForm">
      <el-form ref="createFormRef" :model="createForm" :rules="formRules" label-width="90px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="createForm.roleCode" placeholder="如：OPERATOR" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="createForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑角色对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑角色" width="460px" @close="resetEditForm">
      <el-form ref="editFormRef" :model="editForm" :rules="formRules" label-width="90px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="editForm.roleCode" :disabled="editForm.isSystem === 1" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="editForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配资源对话框 -->
    <el-dialog v-model="resourceDialogVisible" :title="`分配资源 - ${currentRole?.roleName}`" width="500px">
      <div v-loading="resourceLoading">
        <el-tree
          ref="resourceTreeRef"
          :data="resourceTree"
          :props="{ label: 'name', children: 'children' }"
          show-checkbox
          node-key="id"
          :default-checked-keys="checkedResourceIds"
          :default-expand-all="true"
        />
        <el-empty v-if="!resourceLoading && resourceTree.length === 0" description="暂无资源数据" />
      </div>
      <template #footer>
        <el-button @click="resourceDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAssignResource">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getRoleList, createRole, updateRole, updateRoleStatus, deleteRole } from '@/api/role'
import { getResourceTree } from '@/api/resource'
import { getRoleResources, assignResourcesToRole, clearRoleResources } from '@/api/roleResource'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({ page: 1, size: 10, roleName: '', status: null })

function formatDateTime(dt) {
  if (!dt) return ''
  return String(dt).replace('T', ' ').slice(0, 16)
}

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.status === null) delete params.status
    const res = await getRoleList(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.roleName = ''
  query.status = null
  query.page = 1
  loadData()
}

async function handleStatusChange(row) {
  try {
    await updateRoleStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '角色已启用' : '角色已禁用')
  } catch {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除角色"${row.roleName}"吗？`, '提示', { type: 'warning' })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

// ---- 表单公共规则 ----
const formRules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

// ---- 新增 ----
const createDialogVisible = ref(false)
const createFormRef = ref()
const createForm = reactive({ roleCode: '', roleName: '', remark: '' })

function openCreate() {
  createDialogVisible.value = true
}

function resetCreateForm() {
  createFormRef.value?.resetFields()
  Object.assign(createForm, { roleCode: '', roleName: '', remark: '' })
}

async function submitCreate() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createRole(createForm)
    ElMessage.success('角色创建成功')
    createDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

// ---- 编辑 ----
const editDialogVisible = ref(false)
const editFormRef = ref()
const editForm = reactive({ id: null, roleCode: '', roleName: '', remark: '', isSystem: 0 })

function openEdit(row) {
  Object.assign(editForm, { id: row.id, roleCode: row.roleCode, roleName: row.roleName, remark: row.remark || '', isSystem: row.isSystem })
  editDialogVisible.value = true
}

function resetEditForm() {
  editFormRef.value?.resetFields()
}

async function submitEdit() {
  const valid = await editFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await updateRole(editForm.id, { roleCode: editForm.roleCode, roleName: editForm.roleName, remark: editForm.remark })
    ElMessage.success('角色更新成功')
    editDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

// ---- 分配资源 ----
const resourceDialogVisible = ref(false)
const resourceLoading = ref(false)
const resourceTreeRef = ref()
const resourceTree = ref([])
const checkedResourceIds = ref([])
const currentRole = ref(null)

async function openAssignResource(row) {
  currentRole.value = row
  resourceDialogVisible.value = true
  resourceLoading.value = true
  try {
    const [treeRes, assignedRes] = await Promise.all([
      getResourceTree(),
      getRoleResources(row.id)
    ])
    resourceTree.value = treeRes.data || []
    checkedResourceIds.value = assignedRes.data || []
  } finally {
    resourceLoading.value = false
  }
}

async function submitAssignResource() {
  submitting.value = true
  try {
    const checkedKeys = resourceTreeRef.value?.getCheckedKeys() || []
    const halfCheckedKeys = resourceTreeRef.value?.getHalfCheckedKeys() || []
    const allIds = [...checkedKeys, ...halfCheckedKeys]
    await clearRoleResources(currentRole.value.id)
    if (allIds.length > 0) {
      await assignResourcesToRole(currentRole.value.id, allIds)
    }
    ElMessage.success('资源分配成功')
    resourceDialogVisible.value = false
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}
</style>
