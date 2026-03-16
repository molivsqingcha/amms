<template>
  <div class="page-container">
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="配件名称">
          <el-input v-model="query.partsName" placeholder="配件名称" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增配件</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="partsName" label="配件名称" />
        <el-table-column prop="spec" label="规格" width="120" />
        <el-table-column prop="unit" label="单位" width="70" />
        <el-table-column prop="stock" label="库存" width="80">
          <template #default="{ row }">
            <el-tag :type="row.stock <= 5 ? 'danger' : ''">{{ row.stock }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="unitPrice" label="单价(元)" width="100" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="success" link size="small" @click="openStockDialog(row, 'IN')">入库</el-button>
            <el-button type="warning" link size="small" @click="openStockDialog(row, 'OUT')">出库</el-button>
            <el-popconfirm title="确定删除此配件？" @confirm="handleDelete(row.id)">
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
        layout="total, sizes, prev, pager, next"
        style="margin-top:16px;justify-content:flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑配件' : '新增配件'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="配件名称" prop="partsName">
          <el-input v-model="form.partsName" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.spec" />
        </el-form-item>
        <el-form-item label="单位">
          <el-select v-model="form.unit" placeholder="请选择" style="width:100%">
            <el-option v-for="item in unitOptions" :key="item.itemValue" :label="item.itemValue" :value="item.itemValue" />
          </el-select>
        </el-form-item>
        <el-form-item label="单价(元)">
          <el-input-number v-model="form.unitPrice" :precision="2" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 入库/出库对话框 -->
    <el-dialog
      v-model="stockDialogVisible"
      :title="stockType === 'IN' ? '配件入库' : '配件出库'"
      width="400px"
    >
      <el-form label-width="90px">
        <el-form-item label="数量" required>
          <el-input-number v-model="stockQuantity" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="stockRemark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button
          :type="stockType === 'IN' ? 'success' : 'warning'"
          :loading="submitLoading"
          @click="confirmStock"
        >
          确认{{ stockType === 'IN' ? '入库' : '出库' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getPartsPage, createParts, updateParts, deleteParts, stockIn, stockOut } from '@/api/parts'
import { getDictOptions } from '@/api/dict'

const unitOptions = ref([])
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const stockDialogVisible = ref(false)
const stockType = ref('IN')
const stockQuantity = ref(1)
const stockRemark = ref('')
const currentPartsId = ref(null)
const formRef = ref(null)

const query = reactive({ page: 1, size: 10, partsName: '' })
const form = reactive({
  id: null, partsName: '', spec: '', unit: '', unitPrice: 0, remark: ''
})

const formRules = {
  partsName: [{ required: true, message: '请输入配件名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getPartsPage(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function resetQuery() {
  query.partsName = ''
  query.page = 1
  loadData()
}

function openDialog(row = null) {
  if (row) {
    Object.assign(form, {
      id: row.id, partsName: row.partsName, spec: row.spec,
      unit: row.unit, unitPrice: row.unitPrice, remark: row.remark || ''
    })
  } else {
    Object.assign(form, { id: null, partsName: '', spec: '', unit: '', unitPrice: 0, remark: '' })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateParts(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createParts(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

async function handleDelete(id) {
  try {
    await deleteParts(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

function openStockDialog(row, type) {
  currentPartsId.value = row.id
  stockType.value = type
  stockQuantity.value = 1
  stockRemark.value = ''
  stockDialogVisible.value = true
}

async function confirmStock() {
  submitLoading.value = true
  try {
    const params = { quantity: stockQuantity.value, remark: stockRemark.value }
    if (stockType.value === 'IN') {
      await stockIn(currentPartsId.value, params)
    } else {
      await stockOut(currentPartsId.value, params)
    }
    ElMessage.success(stockType.value === 'IN' ? '入库成功' : '出库成功')
    stockDialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

async function loadUnitOptions() {
  const res = await getDictOptions('PARTS_UNIT')
  unitOptions.value = res.data || []
}

onMounted(loadUnitOptions)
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
