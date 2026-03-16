<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <el-form inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width:140px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="作业中" value="WORKING" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div>
        <!-- 仅调度员和管理员可创建预约 -->
        <el-button
          v-if="userStore.hasRole('DISPATCHER')"
          type="primary" :icon="Plus" @click="openDialog()"
        >新增预约</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="农机" width="160">
          <template #default="{ row }">
            <span>{{ row.machineName || row.machineId }}</span>
          </template>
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
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <!-- 审批通过/拒绝：调度员+管理员 -->
            <template v-if="userStore.hasRole('ADMIN', 'ASSET_MANAGER')">
              <el-button v-if="row.status === 'PENDING'" type="success" link size="small" @click="handleApprove(row)">审批通过</el-button>
              <el-button v-if="row.status === 'PENDING'" type="danger" link size="small" @click="openRejectDialog(row)">拒绝</el-button>
            </template>
            <!-- 标记完成：机手+调度员+管理员 -->
            <el-button
              v-if="row.status === 'WORKING' && userStore.hasRole('ADMIN', 'DISPATCHER', 'OPERATOR')"
              type="primary" link size="small"
              @click="handleComplete(row)"
            >完成</el-button>
            <!-- 拒绝原因展示 -->
            <el-tooltip v-if="row.status === 'REJECTED' && row.rejectReason" :content="row.rejectReason" placement="top">
              <el-button type="info" link size="small">原因</el-button>
            </el-tooltip>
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

    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" title="新增预约" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="农机" prop="machineId">
          <el-select v-model="form.machineId" placeholder="请选择农机" style="width:100%" filterable>
            <el-option
              v-for="m in machineList"
              :key="m.id"
              :label="`${m.machineName}（${m.machineNo}）`"
              :value="m.id"
              :disabled="m.status === 'MAINTENANCE'"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="作业类型" prop="workType">
          <el-select v-model="form.workType" placeholder="请选择" style="width:100%">
            <el-option
              v-for="item in workTypeOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="作业地点" prop="workLocation">
          <el-input v-model="form.workLocation" placeholder="请输入作业地点" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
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

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝预约" width="400px">
      <el-form>
        <el-form-item label="拒绝原因" required>
          <el-input v-model="rejectReason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitLoading" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getReservationPage, createReservation, approveReservation, rejectReservation, completeReservation } from '@/api/reservation'
import { getAllMachines } from '@/api/machine'
import { getDictOptions } from '@/api/dict'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const machineList = ref([])
const workTypeOptions = ref([])
const defaultWorkTypeOptions = ['耕地', '播种', '插秧', '收割', '植保', '其他']
const dialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const rejectId = ref(null)
const formRef = ref(null)

const query = reactive({ page: 1, size: 10, status: '' })
const form = reactive({ machineId: null, workType: '', workLocation: '', startTime: null, endTime: null, remark: '' })

const validateStartTime = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择开始时间'))
    return
  }
  const start = new Date(value)
  if (Number.isNaN(start.getTime())) {
    callback(new Error('开始时间格式不正确'))
    return
  }
  if (start.getTime() < Date.now()) {
    callback(new Error('开始时间不能早于当前时间'))
    return
  }
  callback()
}

const validateEndTime = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择结束时间'))
    return
  }
  if (!form.startTime) {
    callback()
    return
  }
  const start = new Date(form.startTime)
  const endTime = new Date(value)
  if (Number.isNaN(start.getTime()) || Number.isNaN(endTime.getTime())) {
    callback(new Error('时间格式不正确'))
    return
  }
  if (endTime.getTime() <= start.getTime()) {
    callback(new Error('结束时间必须晚于开始时间'))
    return
  }
  callback()
}

const formRules = {
  machineId: [{ required: true, message: '请选择农机', trigger: 'change' }],
  workType: [{ required: true, message: '请选择作业类型', trigger: 'change' }],
  workLocation: [{ required: true, message: '请输入作业地点', trigger: 'blur' }],
  startTime: [{ validator: validateStartTime, trigger: 'change' }],
  endTime: [{ validator: validateEndTime, trigger: 'change' }]
}

const statusMap = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  WORKING: { label: '作业中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'info' }
}

function getStatusLabel(s) { return statusMap[s]?.label || s }
function getStatusType(s) { return statusMap[s]?.type || '' }
function formatDateTime(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

async function loadData() {
  loading.value = true
  try {
    const res = await getReservationPage(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function resetQuery() { query.status = ''; query.page = 1; loadData() }

async function loadWorkTypeOptions() {
  try {
    const res = await getDictOptions('WORK_TYPE')
    const values = (res.data || []).map(item => item.itemValue).filter(Boolean)
    workTypeOptions.value = values.length > 0 ? values : defaultWorkTypeOptions
  } catch {
    workTypeOptions.value = defaultWorkTypeOptions
  }
}

function openDialog() {
  Object.assign(form, { machineId: null, workType: '', workLocation: '', startTime: null, endTime: null, remark: '' })
  getAllMachines().then(res => { machineList.value = res.data || [] })
  loadWorkTypeOptions()
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await createReservation(form)
    ElMessage.success('预约创建成功，等待审批')
    dialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

async function handleApprove(row) {
  try {
    await approveReservation(row.id)
    ElMessage.success('审批通过')
    loadData()
  } catch {}
}

function openRejectDialog(row) { rejectId.value = row.id; rejectReason.value = ''; rejectDialogVisible.value = true }

async function confirmReject() {
  if (!rejectReason.value.trim()) { ElMessage.warning('请填写拒绝原因'); return }
  submitLoading.value = true
  try {
    await rejectReservation(rejectId.value, rejectReason.value)
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

async function handleComplete(row) {
  try {
    await ElMessageBox.confirm('确认将该预约标记为完成？', '提示', { type: 'warning' })
    await completeReservation(row.id)
    ElMessage.success('已标记为完成')
    loadData()
  } catch {}
}

onMounted(() => {
  loadData()
  loadWorkTypeOptions()
})
</script>

<style scoped>
.search-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 0;
}
</style>
