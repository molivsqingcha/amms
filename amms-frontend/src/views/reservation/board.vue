<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="board-header">
          <span class="title">调度看板</span>
          <div class="header-actions">
            <el-button-group>
              <el-button size="small" @click="selectToday">今天</el-button>
              <el-button size="small" @click="selectThisWeek">本周</el-button>
            </el-button-group>
            <el-date-picker
              v-model="selectedDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width:160px;margin-left:10px"
              @change="loadBoard"
            />
          </div>
        </div>
      </template>

      <!-- 状态统计 -->
      <el-row :gutter="12" style="margin-bottom:16px">
        <el-col :span="4" v-for="(count, status) in statusCount" :key="status">
          <el-card shadow="never" :body-style="{padding:'10px',textAlign:'center'}">
            <div style="font-size:22px;font-weight:bold;color:#303133">{{ count }}</div>
            <el-tag :type="getStatusType(status)" size="small" style="margin-top:4px">{{ getStatusLabel(status) }}</el-tag>
          </el-card>
        </el-col>
      </el-row>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="预约ID" width="80" />
        <el-table-column label="农机" width="160">
          <template #default="{ row }">{{ row.machineName || row.machineId }}</template>
        </el-table-column>
        <el-table-column prop="workType" label="作业类型" width="90" />
        <el-table-column prop="workLocation" label="作业地点" show-overflow-tooltip />
        <el-table-column label="开始时间" width="155">
          <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="155">
          <template #default="{ row }">{{ formatDateTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>

      <el-empty v-if="!tableData.length && !loading" description="当日暂无预约" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getBoard } from '@/api/reservation'

const loading = ref(false)
const tableData = ref([])
const today = new Date().toISOString().split('T')[0]
const selectedDate = ref(today)

const statusMap = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  WORKING: { label: '作业中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'info' }
}

const statusCount = computed(() => {
  const count = {}
  tableData.value.forEach(r => { count[r.status] = (count[r.status] || 0) + 1 })
  return count
})

function getStatusLabel(s) { return statusMap[s]?.label || s }
function getStatusType(s) { return statusMap[s]?.type || '' }
function formatDateTime(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

function selectToday() { selectedDate.value = today; loadBoard() }
function selectThisWeek() {
  const d = new Date()
  d.setDate(d.getDate() - d.getDay() + 1)
  selectedDate.value = d.toISOString().split('T')[0]
  loadBoard()
}

async function loadBoard() {
  loading.value = true
  try {
    const res = await getBoard(selectedDate.value)
    tableData.value = res.data || []
  } finally { loading.value = false }
}

onMounted(() => loadBoard())
</script>

<style scoped>
.board-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.header-actions {
  display: flex;
  align-items: center;
}
.title {
  font-weight: 600;
  font-size: 16px;
}
</style>
