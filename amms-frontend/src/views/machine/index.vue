<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form inline>
        <el-form-item label="农机名称">
          <el-input v-model="query.machineName" placeholder="请输入农机名称" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width:140px">
            <el-option label="空闲" value="IDLE" />
            <el-option label="作业中" value="WORKING" />
            <el-option label="维修中" value="MAINTENANCE" />
            <el-option label="已报废" value="SCRAPPED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="search-actions">
        <el-button v-if="canEdit" type="primary" :icon="Plus" @click="openDialog()">新增农机</el-button>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="machineNo" label="编号" width="100" />
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="row.imageUrl"
              :preview-src-list="[row.imageUrl]"
              fit="cover"
              style="width:40px;height:40px;border-radius:4px"
            />
            <el-icon v-else size="24" color="#ddd"><Picture /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="machineName" label="农机名称" />
        <el-table-column prop="machineType" label="类型" width="100" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="totalHours" label="累计时长(h)" width="120" />
        <el-table-column prop="maintainThreshold" label="维护阈值(h)" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getMachineStatusType(row.status)">
              {{ getMachineStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="openDialog(row, true)">查看</el-button>
            <el-popconfirm
              v-if="canEdit && row.status !== 'SCRAPPED'"
              title="确定报废该农机？"
              @confirm="handleScrap(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small">报废</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm
              v-if="userStore.isAdmin"
              title="确定删除该农机？删除后不可恢复！"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top:16px;justify-content:flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="620px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="农机名称" prop="machineName">
              <el-input v-model="form.machineName" :disabled="viewOnly" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="农机类型" prop="machineType">
              <el-select v-model="form.machineType" placeholder="请选择" :disabled="viewOnly" style="width:100%">
                <el-option
                  v-for="item in machineTypeOptions"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="form.brand" :disabled="viewOnly" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号">
              <el-input v-model="form.model" :disabled="viewOnly" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购买日期">
              <el-date-picker
                v-model="form.purchaseDate"
                type="date"
                value-format="YYYY-MM-DD"
                :disabled="viewOnly"
                style="width:100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维护阈值(h)">
              <el-input-number v-model="form.maintainThreshold" :min="1" :disabled="viewOnly" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作员">
              <el-select
                v-model="form.operatorId"
                placeholder="未指定时允许全部操作员"
                :disabled="viewOnly"
                clearable
                filterable
                style="width:100%"
              >
                <el-option
                  v-for="operator in operatorOptions"
                  :key="operator.id"
                  :label="operator.realName || operator.username"
                  :value="operator.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="农机图片">
              <el-upload
                :http-request="handleImageUpload"
                :show-file-list="false"
                accept="image/*"
                :disabled="viewOnly"
              >
                <el-image
                  v-if="form.imageUrl"
                  :src="form.imageUrl"
                  fit="cover"
                  style="width:100px;height:100px;border-radius:8px;cursor:pointer"
                />
                <el-button v-else type="primary" plain :icon="Upload" :disabled="viewOnly">
                  上传图片
                </el-button>
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" :disabled="viewOnly" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ viewOnly ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!viewOnly" type="primary" :loading="submitLoading" @click="handleSubmit">
          确认
        </el-button>
      </template>
    </el-dialog>

    <!-- 报废对话框 -->
    <el-dialog v-model="scrapDialogVisible" title="农机报废" width="400px">
      <el-form>
        <el-form-item label="报废原因" required>
          <el-input v-model="scrapReason" type="textarea" :rows="3" placeholder="请输入报废原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scrapDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitLoading" @click="confirmScrap">确认报废</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Upload, Picture } from '@element-plus/icons-vue'
import { getMachinePage, createMachine, updateMachine, scrapMachine, deleteMachine, uploadMachineImage, getOperatorOptions } from '@/api/machine'
import { getDictOptions } from '@/api/dict'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const canEdit = computed(() => userStore.hasRole('ADMIN', 'ASSET_MANAGER'))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const scrapDialogVisible = ref(false)
const submitLoading = ref(false)
const viewOnly = ref(false)
const scrapReason = ref('')
const scrapId = ref(null)
const formRef = ref(null)
const operatorOptions = ref([])
const machineTypeOptions = ref([])
const defaultMachineTypeOptions = ['拖拉机', '收割机', '插秧机', '播种机', '其他']

const query = reactive({
  page: 1,
  size: 10,
  machineName: '',
  status: ''
})

const form = reactive({
  id: null,
  machineName: '',
  machineType: '',
  brand: '',
  model: '',
  purchaseDate: null,
  maintainThreshold: 200,
  imageUrl: '',
  operatorId: null,
  remark: ''
})

const formRules = {
  machineName: [{ required: true, message: '请输入农机名称', trigger: 'blur' }],
  machineType: [{ required: true, message: '请选择农机类型', trigger: 'change' }],
  brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }]
}

const dialogTitle = computed(() => {
  if (viewOnly.value) return '查看农机'
  return form.id ? '编辑农机' : '新增农机'
})

const statusConfig = {
  IDLE: { label: '空闲', type: '' },
  WORKING: { label: '作业中', type: 'success' },
  MAINTENANCE: { label: '维修中', type: 'warning' },
  SCRAPPED: { label: '已报废', type: 'danger' }
}

function getMachineStatusLabel(status) { return statusConfig[status]?.label || status }
function getMachineStatusType(status) { return statusConfig[status]?.type || '' }

async function loadOperatorOptions() {
  if (!canEdit.value) {
    operatorOptions.value = []
    return
  }
  try {
    const res = await getOperatorOptions()
    operatorOptions.value = res.data || []
  } catch {
    operatorOptions.value = []
  }
}

async function loadMachineTypeOptions() {
  try {
    const res = await getDictOptions('MACHINE_TYPE')
    const values = (res.data || []).map(item => item.itemValue).filter(Boolean)
    machineTypeOptions.value = values.length > 0 ? values : defaultMachineTypeOptions
  } catch {
    machineTypeOptions.value = defaultMachineTypeOptions
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMachinePage(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.machineName = ''
  query.status = ''
  query.page = 1
  loadData()
}

function openDialog(row = null, isView = false) {
  viewOnly.value = isView
  if (row) {
    Object.assign(form, {
      id: row.id,
      machineName: row.machineName,
      machineType: row.machineType,
      brand: row.brand,
      model: row.model,
      purchaseDate: row.purchaseDate,
      maintainThreshold: row.maintainThreshold || 200,
      imageUrl: row.imageUrl || '',
      operatorId: row.operatorId || null,
      remark: row.remark || ''
    })
  } else {
    Object.assign(form, {
      id: null, machineName: '', machineType: '', brand: '',
      model: '', purchaseDate: null, maintainThreshold: 200, imageUrl: '', operatorId: null, remark: ''
    })
  }
  if (canEdit.value) {
    loadOperatorOptions()
  }
  loadMachineTypeOptions()
  dialogVisible.value = true
}

async function handleImageUpload({ file }) {
  try {
    const res = await uploadMachineImage(file)
    form.imageUrl = res.data
    ElMessage.success('图片上传成功')
  } catch {}
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateMachine(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createMachine(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

function handleScrap(row) {
  scrapId.value = row.id
  scrapReason.value = ''
  scrapDialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await deleteMachine(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

async function confirmScrap() {
  if (!scrapReason.value.trim()) {
    ElMessage.warning('请填写报废原因')
    return
  }
  submitLoading.value = true
  try {
    await scrapMachine(scrapId.value, scrapReason.value)
    ElMessage.success('报废成功')
    scrapDialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

loadData()
loadMachineTypeOptions()
</script>

<style scoped>
.page-container { }
.search-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 0;
}
</style>
