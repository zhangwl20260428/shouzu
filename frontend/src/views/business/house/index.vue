<template>
  <div class="house-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>房子管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增房子
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="小区名称">
          <el-input v-model="queryForm.communityName" placeholder="请输入小区名称" clearable />
        </el-form-item>
        <el-form-item label="房间号">
          <el-input v-model="queryForm.roomNumber" placeholder="请输入房间号" clearable />
        </el-form-item>
        <el-form-item label="出租类型">
          <el-select v-model="queryForm.rentType" placeholder="请选择出租类型" clearable>
            <el-option label="整租" :value="1" />
            <el-option label="合租" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="出租状态">
          <el-select v-model="queryForm.houseStatus" placeholder="请选择出租状态" clearable>
            <el-option label="未租" :value="0" />
            <el-option label="已租" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="缴费状态">
          <el-select v-model="queryForm.isPaid" placeholder="请选择缴费状态" clearable>
            <el-option label="未付" :value="0" />
            <el-option label="已付" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" @selection-change="handleSelectionChange" border>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="communityName" label="小区名称" min-width="120" />
        <el-table-column prop="buildingNumber" label="楼号" width="80" />
        <el-table-column prop="unitNumber" label="单元" width="80" />
        <el-table-column prop="roomNumber" label="房间号" width="100" />
        <el-table-column prop="rentType" label="出租类型" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.rentType === 1 ? 'primary' : 'success'">
              {{ scope.row.rentType === 1 ? '整租' : '合租' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="租金" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="chargeType" label="收费类型" width="100">
          <template #default="scope">
            <span>{{ getChargeTypeName(scope.row.chargeType) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="houseStatus" label="出租状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.houseStatus === 1 ? 'success' : 'warning'">
              {{ scope.row.houseStatus === 1 ? '已租' : '未租' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isPaid" label="缴费状态" width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.houseStatus === 1" :type="scope.row.isPaid === 1 ? 'success' : 'danger'">
              {{ scope.row.isPaid === 1 ? '已付' : '未付' }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="tenantName" label="租客" width="100" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="warning" link @click="handleAssignTenant(scope.row)">
              <el-icon><User /></el-icon>
              分配租客
            </el-button>
            <el-button 
              type="success" 
              link 
              @click="handleUpdatePayment(scope.row)"
              v-if="scope.row.houseStatus === 1"
            >
              <el-icon><Money /></el-icon>
              {{ scope.row.isPaid === 1 ? '标记未付' : '标记已付' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleClose">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="小区名称" prop="communityName">
              <el-input v-model="form.communityName" placeholder="请输入小区名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="楼号" prop="buildingNumber">
              <el-input v-model="form.buildingNumber" placeholder="请输入楼号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单元" prop="unitNumber">
              <el-input v-model="form.unitNumber" placeholder="请输入单元" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间号" prop="roomNumber">
              <el-input v-model="form.roomNumber" placeholder="请输入房间号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出租类型" prop="rentType">
              <el-select v-model="form.rentType" placeholder="请选择出租类型" style="width: 100%;">
                <el-option label="整租" :value="1" />
                <el-option label="合租" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租金价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="请输入租金价格" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收费类型" prop="chargeType">
              <el-select v-model="form.chargeType" placeholder="请选择收费类型" style="width: 100%;">
                <el-option label="月付" :value="1" />
                <el-option label="季付" :value="2" />
                <el-option label="半年付" :value="3" />
                <el-option label="年付" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出租日期" prop="rentDate">
              <el-date-picker
                v-model="form.rentDate"
                type="date"
                placeholder="请选择出租日期"
                value-format="YYYY-MM-DD"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="面积" prop="area">
          <el-input-number v-model="form.area" :min="0" :precision="2" placeholder="请输入面积" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="tenantDialogVisible" title="分配租客" width="500px">
      <el-form :model="tenantForm" label-width="100px">
        <el-form-item label="选择租客">
          <el-select v-model="tenantForm.tenantId" placeholder="请选择租客（清空则取消分配）" clearable style="width: 100%;">
            <el-option 
              v-for="tenant in tenantList" 
              :key="tenant.id" 
              :label="`${tenant.tenantName} - ${tenant.phone}`" 
              :value="tenant.id" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tenantDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveTenant" :loading="tenantSubmitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHouseList, getHouseById, addHouse, updateHouse, deleteHouse, assignTenant, updatePaymentStatus } from '@/api/house'
import { getAllTenants } from '@/api/tenant'

const loading = ref(false)
const submitLoading = ref(false)
const tenantSubmitLoading = ref(false)
const dialogVisible = ref(false)
const tenantDialogVisible = ref(false)
const isEdit = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const selectedIds = ref([])
const currentHouseId = ref(null)

const total = ref(0)
const tableData = ref([])
const tenantList = ref([])

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  communityName: '',
  roomNumber: '',
  rentType: null,
  houseStatus: null,
  isPaid: null
})

const form = reactive({
  id: null,
  communityName: '',
  buildingNumber: '',
  unitNumber: '',
  roomNumber: '',
  rentType: 1,
  price: 0,
  chargeType: 1,
  rentDate: null,
  area: null,
  remark: ''
})

const tenantForm = reactive({
  tenantId: null
})

const rules = {
  communityName: [{ required: true, message: '请输入小区名称', trigger: 'blur' }],
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  rentType: [{ required: true, message: '请选择出租类型', trigger: 'change' }],
  price: [{ required: true, message: '请输入租金价格', trigger: 'blur' }],
  chargeType: [{ required: true, message: '请选择收费类型', trigger: 'change' }]
}

const getChargeTypeName = (type) => {
  const typeMap = {
    1: '月付',
    2: '季付',
    3: '半年付',
    4: '年付'
  }
  return typeMap[type] || '未知'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getHouseList(queryForm)
    tableData.value = res.data.rows
    total.value = res.data.total
  } catch (error) {
    console.error('获取房子列表失败:', error)
  } finally {
    loading.value = false
  }
}

const getTenantList = async () => {
  try {
    const res = await getAllTenants()
    tenantList.value = res.data
  } catch (error) {
    console.error('获取租客列表失败:', error)
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  getList()
}

const handleReset = () => {
  queryForm.communityName = ''
  queryForm.roomNumber = ''
  queryForm.rentType = null
  queryForm.houseStatus = null
  queryForm.isPaid = null
  queryForm.pageNum = 1
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增房子'
  form.id = null
  form.communityName = ''
  form.buildingNumber = ''
  form.unitNumber = ''
  form.roomNumber = ''
  form.rentType = 1
  form.price = 0
  form.chargeType = 1
  form.rentDate = null
  form.area = null
  form.remark = ''
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑房子'
  try {
    const res = await getHouseById(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取房子信息失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该房子吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteHouse(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleAssignTenant = (row) => {
  currentHouseId.value = row.id
  tenantForm.tenantId = row.tenantId
  tenantDialogVisible.value = true
}

const handleSaveTenant = async () => {
  tenantSubmitLoading.value = true
  try {
    await assignTenant({
      houseId: currentHouseId.value,
      tenantId: tenantForm.tenantId
    })
    ElMessage.success('租客分配成功')
    tenantDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('分配租客失败:', error)
  } finally {
    tenantSubmitLoading.value = false
  }
}

const handleUpdatePayment = async (row) => {
  const newStatus = row.isPaid === 1 ? 0 : 1
  const message = newStatus === 1 ? '确定要标记为已付吗？' : '确定要标记为未付吗？'
  
  try {
    await ElMessageBox.confirm(message, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updatePaymentStatus(row.id, newStatus)
    ElMessage.success('状态更新成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新状态失败:', error)
    }
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateHouse(form)
      ElMessage.success('更新成功')
    } else {
      await addHouse(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleClose = () => {
  formRef.value?.resetFields()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

onMounted(() => {
  getList()
  getTenantList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
