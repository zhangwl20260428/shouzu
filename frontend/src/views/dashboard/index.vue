<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
              <div class="stat-label">总房子数</div>
            </div>
            <div class="stat-icon total">
              <el-icon size="40"><OfficeBuilding /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ statistics.unrentedCount || 0 }}</div>
              <div class="stat-label">未出租</div>
            </div>
            <div class="stat-icon unrented">
              <el-icon size="40"><House /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalCount - statistics.unrentedCount || 0 }}</div>
              <div class="stat-label">已出租</div>
            </div>
            <div class="stat-icon rented">
              <el-icon size="40"><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value unpaid">{{ statistics.unpaidCount || 0 }}</div>
              <div class="stat-label">未收租金</div>
            </div>
            <div class="stat-icon unpaid">
              <el-icon size="40"><Warning /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="quick-action" @click="goToPage('/business/house')">
                <el-icon size="36" class="action-icon"><House /></el-icon>
                <span class="action-text">房子管理</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-action" @click="goToPage('/business/tenant')">
                <el-icon size="36" class="action-icon"><User /></el-icon>
                <span class="action-text">租客管理</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-action" @click="goToPage('/system/user')">
                <el-icon size="36" class="action-icon"><UserFilled /></el-icon>
                <span class="action-text">用户管理</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-action" @click="goToPage('/system/role')">
                <el-icon size="36" class="action-icon"><Setting /></el-icon>
                <span class="action-text">角色管理</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px" v-if="statistics.unpaidCount > 0">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span style="color: #f56c6c"><el-icon><Warning /></el-icon> 租金未收提醒</span>
          </template>
          <el-alert
            title="当前有"
            :description="`${statistics.unpaidCount} 套房子的租金尚未收取，请及时处理！`"
            type="warning"
            show-icon
            :closable="false"
          >
            <template #default>
              <el-button type="primary" size="small" @click="goToPage('/business/house?isPaid=0')">
                查看详情
              </el-button>
            </template>
          </el-alert>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHouseStatistics } from '@/api/house'

const router = useRouter()

const statistics = reactive({
  totalCount: 0,
  unrentedCount: 0,
  unpaidCount: 0
})

const fetchStatistics = async () => {
  try {
    const res = await getHouseStatistics()
    Object.assign(statistics, res.data)
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const goToPage = (path) => {
  router.push(path)
}

onMounted(() => {
  fetchStatistics()
})
</script>

<style scoped>
.stat-card {
  margin-bottom: 0;
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  text-align: left;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
}

.stat-value.unpaid {
  color: #f56c6c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-icon.total {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.stat-icon.unrented {
  background: linear-gradient(135deg, #e6a23c, #f5d186);
}

.stat-icon.rented {
  background: linear-gradient(135deg, #67c23a, #95d475);
}

.stat-icon.unpaid {
  background: linear-gradient(135deg, #f56c6c, #f9a7a7);
}

.quick-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.quick-action:hover {
  background-color: #f5f7fa;
}

.action-icon {
  color: #409eff;
  margin-bottom: 10px;
}

.action-text {
  font-size: 14px;
  color: #606266;
}
</style>
