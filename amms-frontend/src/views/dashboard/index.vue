<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon machine-icon">
              <el-icon size="32"><SetUp /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.machineTotal }}</div>
              <div class="stat-label">农机总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon reservation-icon">
              <el-icon size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.monthReservation }}</div>
              <div class="stat-label">本月预约数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon alert-icon">
              <el-icon size="32"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingAlerts }}</div>
              <div class="stat-label">待处理预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 折线图 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">近7天作业趋势</span>
          </template>
          <div ref="chartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 最近预约 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">最近预约</span>
          </template>
          <el-table :data="recentReservations" size="small" :show-header="false">
            <el-table-column prop="workType" label="作业类型" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="!recentReservations.length" class="empty-text">暂无预约数据</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getMachinePage } from '@/api/machine'
import { getReservationPage } from '@/api/reservation'
import { getAlertPage } from '@/api/maintenance'
import { getStatistics } from '@/api/workRecord'

const chartRef = ref(null)
let chartInstance = null

const stats = ref({
  machineTotal: 0,
  monthReservation: 0,
  pendingAlerts: 0
})
const recentReservations = ref([])

const statusMap = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  WORKING: { label: '作业中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'info' }
}

function getStatusLabel(status) {
  return statusMap[status]?.label || status
}
function getStatusType(status) {
  return statusMap[status]?.type || ''
}

async function loadStats() {
  try {
    const [machineRes, reservationRes, alertRes] = await Promise.all([
      getMachinePage({ page: 1, size: 1 }),
      getReservationPage({ page: 1, size: 1 }),
      getAlertPage({ page: 1, size: 1, status: 'PENDING' })
    ])
    stats.value.machineTotal = machineRes.data?.total || 0
    stats.value.monthReservation = reservationRes.data?.total || 0
    stats.value.pendingAlerts = alertRes.data?.total || 0
  } catch {}
}

async function loadRecentReservations() {
  try {
    const res = await getReservationPage({ page: 1, size: 5 })
    recentReservations.value = res.data?.records || []
  } catch {}
}

async function loadChart() {
  try {
    const res = await getStatistics()
    const dailyCount = res.data?.dailyCount || {}

    // 生成近7天日期
    const days = []
    const counts = []
    for (let i = 6; i >= 0; i--) {
      const d = new Date()
      d.setDate(d.getDate() - i)
      const dateStr = d.toISOString().split('T')[0]
      days.push(dateStr.slice(5))
      counts.push(dailyCount[dateStr] || 0)
    }

    await nextTick()
    if (chartRef.value) {
      chartInstance = echarts.init(chartRef.value)
      chartInstance.setOption({
        grid: { top: 20, right: 20, bottom: 30, left: 40 },
        xAxis: {
          type: 'category',
          data: days,
          axisLine: { lineStyle: { color: '#ddd' } }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          axisLine: { lineStyle: { color: '#ddd' } }
        },
        series: [{
          type: 'line',
          data: counts,
          smooth: true,
          lineStyle: { color: '#2d8a5e', width: 2 },
          areaStyle: {
            color: {
              type: 'linear',
              x: 0, y: 0, x2: 0, y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(45,138,94,0.3)' },
                { offset: 1, color: 'rgba(45,138,94,0.05)' }
              ]
            }
          },
          itemStyle: { color: '#2d8a5e' }
        }],
        tooltip: { trigger: 'axis' }
      })
    }
  } catch {}
}

onMounted(async () => {
  await Promise.all([loadStats(), loadRecentReservations(), loadChart()])
  window.addEventListener('resize', () => chartInstance?.resize())
})
</script>

<style scoped>
.stat-row .stat-card {
  cursor: default;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.machine-icon { background: linear-gradient(135deg, #2d8a5e, #1a5f3f); }
.reservation-icon { background: linear-gradient(135deg, #409eff, #2476d6); }
.alert-icon { background: linear-gradient(135deg, #e6a23c, #c87d22); }

.stat-info .stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stat-info .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 6px;
}

.card-title {
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 300px;
}

.empty-text {
  text-align: center;
  color: #909399;
  padding: 20px;
  font-size: 14px;
}
</style>
