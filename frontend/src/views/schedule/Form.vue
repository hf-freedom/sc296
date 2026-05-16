<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>{{ isEdit ? '修改面试' : '安排面试' }}</span>
          <div></div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="schedule-form"
      >
        <el-form-item label="候选人" prop="candidateId">
          <el-select v-model="form.candidateId" placeholder="请选择候选人" style="width: 100%" @change="handleCandidateChange">
            <el-option
              v-for="item in candidateList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="应聘岗位" prop="positionId">
          <el-select v-model="form.positionId" placeholder="请选择岗位" style="width: 100%" @change="handlePositionChange">
            <el-option
              v-for="item in positionList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="当前阶段" v-if="currentStage">
          <el-tag type="info">{{ currentStage }}</el-tag>
        </el-form-item>

        <el-form-item label="面试官" prop="interviewerIds">
          <el-select v-model="form.interviewerIds" multiple placeholder="请选择面试官" style="width: 100%">
            <el-option
              v-for="item in interviewerList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="会议室" prop="meetingRoomId">
          <el-select v-model="form.meetingRoomId" placeholder="请选择会议室" clearable style="width: 100%">
            <el-option
              v-for="item in meetingRoomList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="请选择开始时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="请选择结束时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            提交
          </el-button>
          <el-button @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createSchedule } from '@/api/schedule'
import { getCandidateList, getCandidateStages } from '@/api/candidate'
import { getInterviewerList } from '@/api/interviewer'
import { getMeetingRoomList } from '@/api/meetingRoom'
import { getPositionList } from '@/api/position'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)

const isEdit = computed(() => !!route.params.id)

const candidateList = ref([])
const interviewerList = ref([])
const meetingRoomList = ref([])
const positionList = ref([])
const stages = ref([])

const currentStage = computed(() => {
  if (!stages.value || stages.value.length === 0) return ''
  const pending = stages.value.find(s => s.status === 'PENDING')
  if (pending) return pending.stageName
  return ''
})

const form = reactive({
  candidateId: null,
  positionId: null,
  interviewerIds: [],
  meetingRoomId: null,
  startTime: null,
  endTime: null
})

const rules = {
  candidateId: [{ required: true, message: '请选择候选人', trigger: 'change' }],
  positionId: [{ required: true, message: '请选择岗位', trigger: 'change' }],
  interviewerIds: [{ required: true, message: '请选择面试官', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const fetchCandidateList = async () => {
  const res = await getCandidateList({ page: 1, pageSize: 100 })
  candidateList.value = res.data || []
}

const fetchInterviewerList = async () => {
  const res = await getInterviewerList({ page: 1, pageSize: 100 })
  interviewerList.value = res.data || []
}

const fetchMeetingRoomList = async () => {
  const res = await getMeetingRoomList({ page: 1, pageSize: 100 })
  meetingRoomList.value = res.data || []
}

const fetchPositionList = async () => {
  const res = await getPositionList({ page: 1, pageSize: 100 })
  positionList.value = res.data || []
}

const handleCandidateChange = async (candidateId) => {
  if (candidateId) {
    const res = await getCandidateStages(candidateId)
    stages.value = res.data || []
  } else {
    stages.value = []
  }
}

const handlePositionChange = () => {
  if (form.candidateId) {
    handleCandidateChange(form.candidateId)
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isEdit.value) {
      ElMessage.info('编辑功能开发中')
    } else {
      await createSchedule(form)
      ElMessage.success('面试安排成功')
      handleBack()
    }
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/schedules')
}

onMounted(() => {
  fetchCandidateList()
  fetchInterviewerList()
  fetchMeetingRoomList()
  fetchPositionList()
  
  if (route.query.candidateId) {
    form.candidateId = route.query.candidateId
    handleCandidateChange(route.query.candidateId)
  }
  if (route.query.positionId) {
    form.positionId = route.query.positionId
  }
})
</script>

<style scoped>
.page-container {
  height: 100%;
}
.page-card {
  height: 100%;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.schedule-form {
  max-width: 800px;
}
</style>
