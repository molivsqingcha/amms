<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已处理" value="HANDLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="农机" width="160">
          <template #default="{ row }">{{ row.machineName || row.machineId }}</template>
        </el-table-column>
        <el-table-column label="预警类型" width="130">
          <template #default="{ row }">
            <el-tag type="warning">{{ row.alertType === 'HOUR_THRESHOLD' ? '时长阈值预警' : row.alertType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="triggerHours" label="触发时长(h)" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PENDING' ? 'danger' : 'success'">
              {{ row.status === 'PENDING' ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="处理时间" width="155">
          <template #default="{ row }">{{ formatDateTime(row.handleTime) }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="155">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING' && userStore.hasRole('ADMIN', 'ASSET_MANAGER')"
              type="primary" link size="small"
              @click="openHandleDialog(row)"
            >处理</el-button>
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

    <!-- 处理对话框 -->
    <el-dialog v-model="handleDialogVisible" title="处理预警" width="500px" destroy-on-close>
      <el-form :model="handleForm" label-width="110px">
        <el-form-item label="处理说明">
          <el-input v-model="handleForm.remark" type="textarea" :rows="3" placeholder="请填写处理说明" />
        </el-form-item>
        <el-divider>同时创建维修记录（可选）</el-divider>
        <el-form-item label="创建维修记录">
          <el-switch v-model="handleForm.createRepair" />
        </el-form-item>
        <template v-if="handleForm.createRepair">
          <el-form-item label="维修内容">
            <el-input v-model="handleForm.repairContent" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="维修费用(元)">
            <el-input-number v-model="handleForm.repairCost" :precision="2" :min="0" style="width:100%" />
          </el-form-item>
          <el-form-item label="维修人员">
            <el-input v-model="handleForm.repairer" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="confirmHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getAlertPage, handleAlert } from '@/api/maintenance'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const handleDialogVisible = ref(false)
const currentAlertId = ref(null)

const query = reactive({ page: 1, size: 10, status: '' })
const handleForm = reactive({ remark: '', createRepair: false, repairContent: '', repairCost: 0, repairer: '' })

function formatDateTime(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

async function loadData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status) params.status = query.status
    const res = await getAlertPage(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function resetQuery() { query.status = ''; query.page = 1; loadData() }

function openHandleDialog(row) {
  currentAlertId.value = row.id
  Object.assign(handleForm, { remark: '', createRepair: false, repairContent: '', repairCost: 0, repairer: '' })
  handleDialogVisible.value = true
}

async function confirmHandle() {
  submitLoading.value = true
  try {
    await handleAlert(currentAlertId.value, handleForm)
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.search-card :deep(.el-card__body) { padding-bottom: 0; }
</style>
