<template>
  <div class="page-container">
    <!-- 统计数据 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-mini">
          <div class="stat-mini-item">
            <span class="stat-num">{{ stats.monthCount || 0 }}</span>
            <span class="stat-desc">本月作业次数</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索 + 操作栏 -->
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="农机ID">
          <el-input v-model.number="query.machineId" placeholder="农机ID" clearable style="width:120px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增记录</el-button>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="machineId" label="农机ID" width="80" />
        <el-table-column prop="operatorId" label="操作员ID" width="100" />
        <el-table-column prop="farmerId" label="农户ID" width="80" />
        <el-table-column label="实际开始" width="160">
          <template #default="{ row }">{{ formatDateTime(row.actualStart) }}</template>
        </el-table-column>
        <el-table-column label="实际结束" width="160">
          <template #default="{ row }">{{ formatDateTime(row.actualEnd) }}</template>
        </el-table-column>
        <el-table-column prop="workHours" label="作业时长(h)" width="110" />
        <el-table-column prop="workArea" label="作业面积(亩)" width="110" />
        <el-table-column prop="fuelCost" label="燃油费(元)" width="110" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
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

    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" title="新增作业记录" width="580px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="110px">
        <el-form-item label="农机ID" prop="machineId">
          <el-input-number v-model="form.machineId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="预约ID">
          <el-input-number v-model="form.reservationId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="农户ID">
          <el-input-number v-model="form.farmerId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="实际开始" prop="actualStart">
          <el-date-picker
            v-model="form.actualStart"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="实际结束" prop="actualEnd">
          <el-date-picker
            v-model="form.actualEnd"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="作业时长(h)">
          <el-input-number v-model="form.workHours" :precision="2" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="作业面积(亩)">
          <el-input-number v-model="form.workArea" :precision="2" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="燃油费(元)">
          <el-input-number v-model="form.fuelCost" :precision="2" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getWorkRecordPage, createWorkRecord, getStatistics } from '@/api/workRecord'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const stats = ref({})

const query = reactive({ page: 1, size: 10, machineId: null })
const form = reactive({
  machineId: null, reservationId: null, farmerId: null,
  actualStart: null, actualEnd: null,
  workHours: null, workArea: null, fuelCost: null, remark: ''
})

const formRules = {
  machineId: [{ required: true, message: '请输入农机ID', trigger: 'blur' }],
  actualStart: [{ required: true, message: '请选择实际开始时间', trigger: 'change' }],
  actualEnd: [{ required: true, message: '请选择实际结束时间', trigger: 'change' }]
}

function formatDateTime(dt) {
  if (!dt) return ''
  return dt.replace('T', ' ').slice(0, 16)
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.machineId) params.machineId = query.machineId
    const res = await getWorkRecordPage(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

async function loadStats() {
  try {
    const res = await getStatistics()
    stats.value = res.data || {}
  } catch {}
}

function resetQuery() {
  query.machineId = null
  query.page = 1
  loadData()
}

function openDialog() {
  Object.assign(form, {
    machineId: null, reservationId: null, farmerId: null,
    actualStart: null, actualEnd: null,
    workHours: null, workArea: null, fuelCost: null, remark: ''
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await createWorkRecord(form)
    ElMessage.success('作业记录提交成功')
    dialogVisible.value = false
    loadData()
    loadStats()
  } finally { submitLoading.value = false }
}

loadData()
loadStats()
</script>

<style scoped>
.stat-mini-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stat-num {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}
.stat-desc {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.search-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 0;
}
</style>
