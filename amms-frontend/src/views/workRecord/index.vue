<template>
  <div class="page-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{padding:'16px 20px'}">
          <div class="stat-item">
            <span class="stat-num">{{ stats.monthCount || 0 }}</span>
            <span class="stat-desc">本月作业次数</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="农机">
          <el-select v-model="query.machineId" placeholder="全部农机" clearable style="width:200px" filterable>
            <el-option v-for="m in allMachines" :key="m.id" :label="m.machineName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button
          v-if="userStore.hasRole('ADMIN', 'DISPATCHER', 'OPERATOR')"
          type="primary" :icon="Plus" @click="openDialog()"
        >新增记录</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="农机" width="150">
          <template #default="{ row }">
            {{ machineMap[row.machineId] || row.machineId }}
          </template>
        </el-table-column>
        <el-table-column label="实际开始" width="155">
          <template #default="{ row }">{{ formatDateTime(row.actualStart) }}</template>
        </el-table-column>
        <el-table-column label="实际结束" width="155">
          <template #default="{ row }">{{ formatDateTime(row.actualEnd) }}</template>
        </el-table-column>
        <el-table-column prop="workHours" label="时长(h)" width="90" />
        <el-table-column prop="workArea" label="面积(亩)" width="90" />
        <el-table-column prop="fuelCost" label="油耗(元)" width="90" />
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
    <el-dialog v-model="dialogVisible" title="新增作业记录" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="110px">
        <el-form-item label="农机" prop="machineId">
          <el-select v-model="form.machineId" placeholder="请选择农机" style="width:100%" filterable>
            <el-option v-for="m in allMachines" :key="m.id" :label="`${m.machineName}（${m.machineNo}）`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="实际开始" prop="actualStart">
          <el-date-picker v-model="form.actualStart" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="实际结束" prop="actualEnd">
          <el-date-picker v-model="form.actualEnd" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getWorkRecordPage, createWorkRecord, getStatistics } from '@/api/workRecord'
import { getAllMachines } from '@/api/machine'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const stats = ref({})
const allMachines = ref([])

const query = reactive({ page: 1, size: 10, machineId: null })
const form = reactive({ machineId: null, actualStart: null, actualEnd: null, workArea: null, fuelCost: null, remark: '' })
const formRules = {
  machineId: [{ required: true, message: '请选择农机', trigger: 'change' }],
  actualStart: [{ required: true, message: '请选择实际开始时间', trigger: 'change' }],
  actualEnd: [{ required: true, message: '请选择实际结束时间', trigger: 'change' }]
}

const machineMap = computed(() => {
  const map = {}
  allMachines.value.forEach(m => { map[m.id] = m.machineName })
  return map
})

function formatDateTime(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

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
  try { const res = await getStatistics(); stats.value = res.data || {} } catch {}
}

function resetQuery() { query.machineId = null; query.page = 1; loadData() }

function openDialog() {
  Object.assign(form, { machineId: null, actualStart: null, actualEnd: null, workArea: null, fuelCost: null, remark: '' })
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

onMounted(async () => {
  const res = await getAllMachines()
  allMachines.value = res.data || []
  loadData()
  loadStats()
})
</script>

<style scoped>
.stat-item { display: flex; flex-direction: column; align-items: center; }
.stat-num { font-size: 28px; font-weight: bold; color: #303133; }
.stat-desc { font-size: 13px; color: #909399; margin-top: 4px; }
.search-card :deep(.el-card__body) {
  display: flex; align-items: center; justify-content: space-between; padding-bottom: 0;
}
</style>
