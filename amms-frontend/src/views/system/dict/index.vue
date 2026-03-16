<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="字典类型">
          <el-select v-model="query.dictType" placeholder="全部类型" clearable style="width:180px">
            <el-option v-for="item in dictTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="字典值">
          <el-input v-model="query.itemValue" placeholder="请输入字典值" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width:120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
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
          <span>字典列表</span>
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增字典项</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="字典类型" width="140">
          <template #default="{ row }">{{ getDictTypeLabel(row.dictType) }}</template>
        </el-table-column>
        <el-table-column prop="itemValue" label="字典值" min-width="160" />
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="更新时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.updateTime || row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑字典项' : '新增字典项'" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="字典类型" prop="dictType">
          <el-select v-model="form.dictType" placeholder="请选择" style="width:100%">
            <el-option v-for="item in dictTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="字典值" prop="itemValue">
          <el-input v-model="form.itemValue" placeholder="请输入字典值" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { createDictItem, deleteDictItem, getDictPage, updateDictItem } from '@/api/dict'

const dictTypeOptions = [
  { label: '农机类型', value: 'MACHINE_TYPE' },
  { label: '作业类型', value: 'WORK_TYPE' },
  { label: '配件单位', value: 'PARTS_UNIT' }
]

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ page: 1, size: 10, dictType: '', itemValue: '', status: undefined })

const form = reactive({ id: null, dictType: '', itemValue: '', sort: 0, status: 1, remark: '' })

const formRules = {
  dictType: [{ required: true, message: '请选择字典类型', trigger: 'change' }],
  itemValue: [{ required: true, message: '请输入字典值', trigger: 'blur' }]
}

function getDictTypeLabel(dictType) {
  return dictTypeOptions.find(item => item.value === dictType)?.label || dictType
}

function formatDateTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 16)
}

async function loadData() {
  loading.value = true
  try {
    const res = await getDictPage(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.page = 1
  query.dictType = ''
  query.itemValue = ''
  query.status = undefined
  loadData()
}

function openDialog(row = null) {
  if (row) {
    Object.assign(form, {
      id: row.id,
      dictType: row.dictType,
      itemValue: row.itemValue,
      sort: row.sort ?? 0,
      status: row.status ?? 1,
      remark: row.remark || ''
    })
  } else {
    Object.assign(form, { id: null, dictType: '', itemValue: '', sort: 0, status: 1, remark: '' })
  }
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.clearValidate()
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      dictType: form.dictType,
      itemValue: form.itemValue,
      sort: form.sort,
      status: form.status,
      remark: form.remark
    }
    if (form.id) {
      await updateDictItem(form.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createDictItem(payload)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除字典项“${row.itemValue}”吗？`, '提示', { type: 'warning' })
    await deleteDictItem(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

onMounted(loadData)
</script>

<style scoped>
.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}
</style>