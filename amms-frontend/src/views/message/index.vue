<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title">消息中心</span>
          <el-tag type="danger" v-if="unreadCount > 0">{{ unreadCount }} 条未读</el-tag>
        </div>
      </template>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        :row-class-name="getRowClass"
        @row-click="handleRowClick"
        style="cursor:pointer"
      >
        <el-table-column label="" width="8">
          <template #default="{ row }">
            <div v-if="row.isRead === 0" class="unread-dot"></div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题">
          <template #default="{ row }">
            <span :class="{ 'unread-title': row.isRead === 0 }">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="relType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" v-if="row.relType">{{ row.relType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isRead === 0 ? 'danger' : 'info'" size="small">
              {{ row.isRead === 0 ? '未读' : '已读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.isRead === 0"
              type="primary" link size="small"
              @click.stop="handleMarkRead(row)"
            >标记已读</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMessagePage, markRead } from '@/api/message'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const unreadCount = computed(() => userStore.unreadCount)

const query = reactive({ page: 1, size: 10 })

function formatDateTime(dt) {
  if (!dt) return ''
  return dt.replace('T', ' ').slice(0, 16)
}

function getRowClass({ row }) {
  return row.isRead === 0 ? 'unread-row' : ''
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMessagePage(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

async function loadUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch {}
}

async function handleMarkRead(row) {
  try {
    await markRead(row.id)
    row.isRead = 1
    userStore.unreadCount = Math.max(0, userStore.unreadCount - 1)
    ElMessage.success('已标记为已读')
  } catch {}
}

function handleRowClick(row) {
  if (row.isRead === 0) {
    handleMarkRead(row)
  }
}

loadData()
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
.title {
  font-weight: 600;
  font-size: 16px;
}
.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #f56c6c;
}
.unread-title {
  font-weight: 600;
  color: #303133;
}
:deep(.unread-row) {
  background-color: #fff8f0 !important;
}
</style>
