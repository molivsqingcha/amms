<template>
  <div class="page-container">
    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '16px 20px' }">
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
          <el-select v-model="query.machineId" placeholder="全部农机" clearable style="width: 220px" filterable>
            <el-option v-for="machine in allMachines" :key="machine.id" :label="machine.machineName" :value="machine.id" />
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
          type="primary"
          :icon="Plus"
          @click="openDialog"
        >
          新增记录
        </el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="农机" width="160">
          <template #default="{ row }">
            {{ machineMap[row.machineId] || row.machineName || row.machineId }}
          </template>
        </el-table-column>
        <el-table-column label="实际开始" width="165">
          <template #default="{ row }">{{ formatDateTime(row.actualStart) }}</template>
        </el-table-column>
        <el-table-column label="实际结束" width="165">
          <template #default="{ row }">{{ formatDateTime(row.actualEnd) }}</template>
        </el-table-column>
        <el-table-column prop="workHours" label="时长(h)" width="100" />
        <el-table-column prop="workArea" label="面积(亩)" width="100" />
        <el-table-column prop="fuelCost" label="油费(元)" width="100" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增作业记录" width="620px" destroy-on-close>
      <el-alert
        v-if="eligibleReservations.length === 0"
        title="暂无可选的已通过预约，请先完成预约审批。"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px">
        <el-form-item label="已通过预约" prop="reservationId">
          <el-select
            v-model="form.reservationId"
            placeholder="请选择已通过预约"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="reservation in eligibleReservations"
              :key="reservation.id"
              :label="formatReservationOption(reservation)"
              :value="reservation.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关联农机">
          <el-input :model-value="selectedReservation?.machineName || '-'" readonly />
        </el-form-item>
        <el-form-item label="作业类型">
          <el-input :model-value="selectedReservation?.workType || '-'" readonly />
        </el-form-item>
        <el-form-item label="预约时间段">
          <el-input :model-value="selectedReservationTimeRange" readonly />
        </el-form-item>
        <el-form-item label="实际开始" prop="actualStart">
          <el-date-picker
            v-model="form.actualStart"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="实际结束" prop="actualEnd">
          <el-date-picker
            v-model="form.actualEnd"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="作业面积(亩)">
          <el-input-number v-model="form.workArea" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="燃油费(元)">
          <el-input-number v-model="form.fuelCost" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submitLoading"
          :disabled="eligibleReservations.length === 0"
          @click="handleSubmit"
        >
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getAllMachines } from '@/api/machine'
import { getEligibleReservationsForWork } from '@/api/reservation'
import { createWorkRecord, getStatistics, getWorkRecordPage } from '@/api/workRecord'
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
const eligibleReservations = ref([])

const query = reactive({ page: 1, size: 10, machineId: null })
const form = reactive({
  reservationId: null,
  actualStart: null,
  actualEnd: null,
  workArea: null,
  fuelCost: null,
  remark: ''
})

const formRules = {
  reservationId: [{ required: true, message: '请选择已通过预约', trigger: 'change' }],
  actualStart: [{ required: true, message: '请选择实际开始时间', trigger: 'change' }],
  actualEnd: [{ required: true, message: '请选择实际结束时间', trigger: 'change' }]
}

const machineMap = computed(() => {
  const map = {}
  allMachines.value.forEach(machine => { map[machine.id] = machine.machineName })
  return map
})

const selectedReservation = computed(() => {
  return eligibleReservations.value.find(item => item.id === form.reservationId) || null
})

const selectedReservationTimeRange = computed(() => {
  if (!selectedReservation.value) {
    return '-'
  }
  const start = formatDateTime(selectedReservation.value.startTime)
  const end = formatDateTime(selectedReservation.value.endTime)
  return `${start} ~ ${end}`
})

function formatDateTime(dateTimeValue) {
  return dateTimeValue ? String(dateTimeValue).replace('T', ' ').slice(0, 16) : ''
}

function formatReservationOption(reservation) {
  const start = formatDateTime(reservation.startTime)
  const end = formatDateTime(reservation.endTime)
  const machineName = reservation.machineName || `农机ID:${reservation.machineId}`
  const workType = reservation.workType || '未填写作业类型'
  return `预约#${reservation.id} | ${machineName} | ${workType} | ${start} ~ ${end}`
}

async function loadAllMachines() {
  const response = await getAllMachines()
  allMachines.value = response.data || []
}

async function loadEligibleReservations() {
  const response = await getEligibleReservationsForWork()
  eligibleReservations.value = response.data || []
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.machineId) {
      params.machineId = query.machineId
    }
    const response = await getWorkRecordPage(params)
    tableData.value = response.data?.records || []
    total.value = response.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  const response = await getStatistics()
  stats.value = response.data || {}
}

function resetQuery() {
  query.machineId = null
  query.page = 1
  loadData()
}

async function openDialog() {
  Object.assign(form, {
    reservationId: null,
    actualStart: null,
    actualEnd: null,
    workArea: null,
    fuelCost: null,
    remark: ''
  })
  await loadEligibleReservations()
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (eligibleReservations.value.length === 0) {
    ElMessage.warning('暂无可用预约')
    return
  }

  submitLoading.value = true
  try {
    await createWorkRecord({
      reservationId: form.reservationId,
      actualStart: form.actualStart,
      actualEnd: form.actualEnd,
      workArea: form.workArea,
      fuelCost: form.fuelCost,
      remark: form.remark
    })
    ElMessage.success('作业记录提交成功')
    dialogVisible.value = false
    await Promise.all([loadData(), loadStats()])
  } finally {
    submitLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadAllMachines(), loadData(), loadStats()])
})
</script>

<style scoped>
.stat-item {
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
