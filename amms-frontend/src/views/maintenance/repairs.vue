<template>
  <div class="page-container">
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
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增维修记录</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="machineId" label="农机ID" width="80" />
        <el-table-column prop="alertId" label="关联预警" width="90" />
        <el-table-column label="维修时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.repairTime) }}</template>
        </el-table-column>
        <el-table-column prop="repairContent" label="维修内容" show-overflow-tooltip />
        <el-table-column prop="repairCost" label="费用(元)" width="100" />
        <el-table-column prop="repairer" label="维修人员" width="100" />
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
    <el-dialog v-model="dialogVisible" title="新增维修记录" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="农机ID" prop="machineId">
          <el-input-number v-model="form.machineId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="关联预警ID">
          <el-input-number v-model="form.alertId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="维修时间" prop="repairTime">
          <el-date-picker
            v-model="form.repairTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="维修内容" prop="repairContent">
          <el-input v-model="form.repairContent" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="维修费用(元)">
          <el-input-number v-model="form.repairCost" :precision="2" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="维修人员">
          <el-input v-model="form.repairer" />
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
import { getRepairPage, createRepair } from '@/api/maintenance'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)

const query = reactive({ page: 1, size: 10, machineId: null })
const form = reactive({
  machineId: null, alertId: null, repairTime: null,
  repairContent: '', repairCost: 0, repairer: '', remark: ''
})

const formRules = {
  machineId: [{ required: true, message: '请输入农机ID', trigger: 'blur' }],
  repairContent: [{ required: true, message: '请填写维修内容', trigger: 'blur' }]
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
    const res = await getRepairPage(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function resetQuery() {
  query.machineId = null
  query.page = 1
  loadData()
}

function openDialog() {
  Object.assign(form, {
    machineId: null, alertId: null, repairTime: null,
    repairContent: '', repairCost: 0, repairer: '', remark: ''
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await createRepair(form)
    ElMessage.success('维修记录创建成功')
    dialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

loadData()
</script>

<style scoped>
.search-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 0;
}
</style>
