<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="board-header">
          <span class="title">调度看板</span>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width:160px"
            @change="loadBoard"
          />
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="预约ID" width="80" />
        <el-table-column prop="machineId" label="农机ID" width="80" />
        <el-table-column prop="farmerId" label="农户ID" width="80" />
        <el-table-column prop="workType" label="作业类型" width="100" />
        <el-table-column prop="workLocation" label="作业地点" show-overflow-tooltip />
        <el-table-column label="开始时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>

      <el-empty v-if="!tableData.length && !loading" description="当日暂无预约" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBoard } from '@/api/reservation'

const loading = ref(false)
const tableData = ref([])

const today = new Date()
const selectedDate = ref(today.toISOString().split('T')[0])

const statusMap = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  WORKING: { label: '作业中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'info' }
}

function getStatusLabel(s) { return statusMap[s]?.label || s }
function getStatusType(s) { return statusMap[s]?.type || '' }
function formatDateTime(dt) {
  if (!dt) return ''
  return dt.replace('T', ' ').slice(0, 16)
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
.title {
  font-weight: 600;
  font-size: 16px;
}
</style>
