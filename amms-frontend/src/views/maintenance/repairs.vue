<template>
  <div class="page-container">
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
          v-if="userStore.hasRole('ADMIN', 'ASSET_MANAGER')"
          type="primary" :icon="Plus" @click="openDialog()"
        >新增维修记录</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="农机" width="160">
          <template #default="{ row }">{{ row.machineName || row.machineId }}</template>
        </el-table-column>
        <el-table-column label="维修时间" width="155">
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
        <el-form-item label="农机" prop="machineId">
          <el-select v-model="form.machineId" placeholder="请选择农机" style="width:100%" filterable>
            <el-option v-for="m in allMachines" :key="m.id" :label="`${m.machineName}（${m.machineNo}）`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="维修时间" prop="repairTime">
          <el-date-picker v-model="form.repairTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getRepairPage, createRepair } from '@/api/maintenance'
import { getAllMachines } from '@/api/machine'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const allMachines = ref([])

const query = reactive({ page: 1, size: 10, machineId: null })
const form = reactive({ machineId: null, repairTime: null, repairContent: '', repairCost: 0, repairer: '', remark: '' })
const formRules = {
  machineId: [{ required: true, message: '请选择农机', trigger: 'change' }],
  repairContent: [{ required: true, message: '请填写维修内容', trigger: 'blur' }]
}

function formatDateTime(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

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

function resetQuery() { query.machineId = null; query.page = 1; loadData() }

function openDialog() {
  Object.assign(form, { machineId: null, repairTime: null, repairContent: '', repairCost: 0, repairer: '', remark: '' })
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

onMounted(async () => {
  const res = await getAllMachines()
  allMachines.value = res.data || []
  loadData()
})
</script>

<style scoped>
.search-card :deep(.el-card__body) {
  display: flex; align-items: center; justify-content: space-between; padding-bottom: 0;
}
</style>
