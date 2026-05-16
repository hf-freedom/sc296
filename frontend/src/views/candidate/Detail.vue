<template>
  <div class="page-container">
    <el-card class="page-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>候选人详情</span>
          <div>
            <el-button type="primary" @click="handleEdit">编辑</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ detail.gender === 'male' ? '男' : detail.gender === 'female' ? '女' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail.email }}</el-descriptions-item>
        <el-descriptions-item label="应聘岗位">{{ detail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">
            {{ getStatusText(detail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工作年限">{{ detail.workYears || 0 }}年</el-descriptions-item>
        <el-descriptions-item label="最高学历">
          {{ getEducationText(detail.education) }}
        </el-descriptions-item>
        <el-descriptions-item label="毕业院校">{{ detail.school || '-' }}</el-descriptions-item>
        <el-descriptions-item label="期望薪资">{{ detail.expectedSalary || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(detail.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(detail.updatedAt) }}</el-descriptions-item>
        <el-descriptions-item label="个人简介" :span="2">
          {{ detail.resume || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="section-title">
        <el-icon><Odometer /></el-icon>
        面试阶段进度
      </div>
      <el-steps :active="currentStageIndex" finish-status="success" align-center style="margin: 20px 0">
        <el-step
          v-for="(stage, index) in stages"
          :key="stage.id"
          :title="stage.stageName"
          :description="getStageStatusText(stage.status)"
          :status="getStepStatus(stage.status)"
        />
      </el-steps>

      <div class="section-title">
        <el-icon><Timer /></el-icon>
        面试阶段详细记录
      </div>
      <el-timeline style="padding: 20px">
        <el-timeline-item
          v-for="(stage, index) in stages"
          :key="stage.id"
          :timestamp="formatDate(stage.completedAt || stage.updatedAt)"
          placement="top"
          :type="getStageType(stage.status)"
          :color="getStageColor(stage.status)"
        >
          <template #dot>
            <el-icon :size="20" :color="getStageColor(stage.status)">
              <component :is="getStageIcon(stage.status)" />
            </el-icon>
          </template>
          <div class="stage-content">
            <div class="stage-header">
              <h4>{{ stage.stageName }}</h4>
              <el-tag size="small" :type="getStageType(stage.status)">
                {{ getStageStatusText(stage.status) }}
              </el-tag>
            </div>
            <div class="stage-meta">
              <span>阶段顺序：第 {{ index + 1 }} 阶段</span>
            </div>
            <div v-if="stage.interviewId" class="stage-interview">
              <span>面试安排：已安排</span>
            </div>
            <div v-if="stage.feedback" class="stage-feedback">
              <span>评价：{{ stage.feedback }}</span>
              <span v-if="stage.rating">评分：{{ stage.rating }}分</span>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>

      <div class="section-title">面试安排记录</div>
      <el-table :data="interviewRecords" border stripe style="width: 100%; margin-top: 10px">
        <el-table-column prop="stageName" label="面试阶段" />
        <el-table-column prop="interviewerIds" label="面试官" />
        <el-table-column prop="meetingRoomName" label="会议室" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getRecordStatusType(scope.row.status)">
              {{ getRecordStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="面试结果" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Odometer, Timer, Clock, CircleCheck, VideoPlay, CircleClose } from '@element-plus/icons-vue'
import { getCandidate, getCandidateStages } from '@/api/candidate'

const router = useRouter()
const route = useRoute()
const loading = ref(false)

const detail = reactive({
  name: '',
  gender: '',
  phone: '',
  email: '',
  positionName: '',
  status: '',
  workYears: 0,
  education: '',
  school: '',
  expectedSalary: '',
  resume: '',
  createdAt: '',
  updatedAt: ''
})

const stages = ref([])
const interviewRecords = ref([])

const currentStageIndex = computed(() => {
  const idx = stages.value.findIndex(s => 
    s.status === 'PENDING' || s.status === 'SCHEDULED' || s.status === 'IN_PROGRESS'
  )
  return idx >= 0 ? idx : stages.value.length
})

const getStatusType = (status) => {
  const typeMap = {
    PENDING: 'info',
    IN_PROGRESS: 'warning',
    PASSED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    PENDING: '待面试',
    IN_PROGRESS: '面试中',
    PASSED: '已通过',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return textMap[status] || '未知'
}

const getEducationText = (education) => {
  const textMap = {
    college: '大专',
    bachelor: '本科',
    master: '硕士',
    doctor: '博士'
  }
  return textMap[education] || '-'
}

const getStageType = (status) => {
  const typeMap = {
    PENDING: 'info',
    SCHEDULED: 'primary',
    IN_PROGRESS: 'warning',
    PASSED: 'success',
    FAILED: 'danger',
    CANCELLED: 'info'
  }
  return typeMap[status] || 'info'
}

const getStageColor = (status) => {
  const colorMap = {
    PENDING: '#909399',
    SCHEDULED: '#409EFF',
    IN_PROGRESS: '#E6A23C',
    PASSED: '#67C23A',
    FAILED: '#F56C6C',
    CANCELLED: '#909399'
  }
  return colorMap[status] || '#909399'
}

const getStageStatusText = (status) => {
  const textMap = {
    PENDING: '待安排',
    SCHEDULED: '已安排',
    IN_PROGRESS: '进行中',
    PASSED: '已通过',
    FAILED: '未通过',
    CANCELLED: '已取消'
  }
  return textMap[status] || '未知'
}

const getStageIcon = (status) => {
  const iconMap = {
    PENDING: Clock,
    SCHEDULED: VideoPlay,
    IN_PROGRESS: Timer,
    PASSED: CircleCheck,
    FAILED: CircleClose,
    CANCELLED: CircleClose
  }
  return iconMap[status] || Clock
}

const getStepStatus = (status) => {
  if (status === 'PASSED') return 'finish'
  if (status === 'FAILED' || status === 'CANCELLED') return 'error'
  return 'process'
}

const getRecordStatusType = (status) => {
  const typeMap = {
    SCHEDULED: 'info',
    CONFIRMED: 'primary',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  }
  return typeMap[status] || 'info'
}

const getRecordStatusText = (status) => {
  const textMap = {
    SCHEDULED: '已安排',
    CONFIRMED: '已确认',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return textMap[status] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 19)
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getCandidate(route.params.id)
    Object.assign(detail, res.data)
    
    const stagesRes = await getCandidateStages(route.params.id)
    stages.value = stagesRes.data || []
    
    interviewRecords.value = res.data?.interviewRecords || []
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/candidates')
}

const handleEdit = () => {
  router.push(`/candidates/${route.params.id}/edit`)
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.page-container {
  height: 100%;
}
.page-card {
  height: 100%;
  overflow-y: auto;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.section-title {
  margin: 30px 0 10px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}
.stage-content {
  padding: 5px 0;
}
.stage-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.stage-header h4 {
  margin: 0;
  font-size: 15px;
  color: #303133;
}
.stage-meta, .stage-interview, .stage-feedback {
  font-size: 13px;
  color: #909399;
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 4px;
}
.stage-feedback {
  color: #606266;
}
</style>
