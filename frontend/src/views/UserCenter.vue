<template>
  <div class="user-center">
    <h2>用户中心</h2>
    
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>用户信息</span>
        </div>
      </template>
      <el-form :inline="true" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="registerUser">注册/登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="userInfo" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>积分信息</span>
          <el-button type="primary" size="small" @click="settlePoints">手动结算冻结积分</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="可用积分">
          <el-tag type="success">{{ userInfo.availablePoints }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="冻结积分">
          <el-tag type="warning">{{ userInfo.frozenPoints }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总积分">{{ userInfo.totalPoints }}</el-descriptions-item>
        <el-descriptions-item label="等级">
          <el-tag type="warning">{{ getLevelLabel(userInfo.level) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="信用分">{{ userInfo.creditScore }}</el-descriptions-item>
        <el-descriptions-item label="完成任务数">{{ userInfo.completedTasks }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 15px; color: #909399; font-size: 12px;">
        💡 提示：审核通过后积分会先冻结，点击"手动结算冻结积分"模拟每天0点的定时结算，结算后积分变为可用。
      </div>
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>积分记录</span>
        </div>
      </template>
      <el-table :data="pointsRecords" style="width: 100%" border>
        <el-table-column prop="taskId" label="任务ID" width="150" />
        <el-table-column prop="points" label="积分" width="100">
          <template #default="scope">
            <span style="color: #67C23A; font-weight: bold;">+{{ scope.row.points }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" width="150" />
        <el-table-column prop="frozen" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.frozen ? 'warning' : 'success'">
              {{ scope.row.frozen ? '冻结中' : '已结算' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="settleTime" label="结算时间" width="180" />
      </el-table>
    </el-card>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的提交记录</span>
        </div>
      </template>
      <el-table :data="submissions" style="width: 100%" border>
        <el-table-column prop="taskId" label="任务ID" width="150" />
        <el-table-column prop="content" label="提交内容" />
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column prop="reviewStatus" label="审核状态" width="120">
          <template #default="scope">
            <el-tag :type="getReviewStatusTagType(scope.row.reviewStatus)">
              {{ getReviewStatusLabel(scope.row.reviewStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" label="审核意见" />
        <el-table-column label="操作" width="150" v-if="showResubmitBtn">
          <template #default="scope">
            <el-button size="small" type="primary" @click="resubmit(scope.row)" v-if="scope.row.reviewStatus === 'REJECTED'">
              重新提交
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const username = ref('')
const userInfo = ref(null)
const submissions = ref([])
const pointsRecords = ref([])

const getCurrentUserId = () => {
  return localStorage.getItem('userId') || 'default-user'
}

const settlePoints = async () => {
  try {
    const res = await api.post('/points/settle')
    if (res.data.code === 200) {
      ElMessage.success('积分结算成功！冻结积分已转为可用积分')
      fetchUserInfo()
      fetchPointsRecords()
    } else {
      ElMessage.error(res.data.message || '结算失败')
    }
  } catch (error) {
    ElMessage.error('结算失败')
  }
}

const getLevelLabel = (level) => {
  const labels = {
    BRONZE: '青铜',
    SILVER: '白银',
    GOLD: '黄金',
    PLATINUM: '铂金',
    DIAMOND: '钻石'
  }
  return labels[level] || level
}

const getReviewStatusLabel = (status) => {
  const labels = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return labels[status] || status
}

const getReviewStatusTagType = (status) => {
  const types = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  }
  return types[status] || ''
}

const showResubmitBtn = computed(() => {
  return submissions.value.some(s => s.reviewStatus === 'REJECTED')
})

const resubmit = (submission) => {
  ElMessage.info('请前往任务列表页重新提交')
}


const registerUser = async () => {
  if (!username.value.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  try {
    const res = await api.post('/users/register', { username: username.value })
    if (res.data.code === 200) {
      ElMessage.success('注册成功')
      localStorage.setItem('userId', res.data.data.id)
      userInfo.value = res.data.data
      fetchSubmissions()
      fetchPointsRecords()
    } else {
      ElMessage.error(res.data.message || '注册失败')
    }
  } catch (error) {
    ElMessage.error('注册失败')
  }
}

const fetchUserInfo = async () => {
  try {
    const userId = getCurrentUserId()
    const res = await api.get(`/users/${userId}`)
    if (res.data.data) {
      userInfo.value = res.data.data
      username.value = res.data.data.username
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const fetchSubmissions = async () => {
  try {
    const userId = getCurrentUserId()
    const res = await api.get(`/tasks/submissions/${userId}`)
    submissions.value = res.data.data
  } catch (error) {
    console.error('获取提交记录失败:', error)
  }
}

const fetchPointsRecords = async () => {
  try {
    const userId = getCurrentUserId()
    const res = await api.get(`/points/records/${userId}`)
    pointsRecords.value = res.data.data
  } catch (error) {
    console.error('获取积分记录失败:', error)
  }
}

onMounted(() => {
  if (localStorage.getItem('userId')) {
    fetchUserInfo()
    fetchSubmissions()
    fetchPointsRecords()
  }
})
</script>

<style scoped>
.user-center {
  text-align: left;
}
h2 {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
