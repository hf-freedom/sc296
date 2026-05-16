<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>{{ isEdit ? '编辑候选人' : '新增候选人' }}</span>
          <div></div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="candidate-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio label="male">男</el-radio>
                <el-radio label="female">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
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
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作年限" prop="workYears">
              <el-input-number v-model="form.workYears" :min="0" :max="50" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最高学历" prop="education">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="大专" value="college" />
                <el-option label="本科" value="bachelor" />
                <el-option label="硕士" value="master" />
                <el-option label="博士" value="doctor" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业院校" prop="school">
              <el-input v-model="form.school" placeholder="请输入毕业院校" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="期望薪资" prop="expectedSalary">
          <el-input v-model="form.expectedSalary" placeholder="请输入期望薪资" />
        </el-form-item>

        <el-form-item label="个人简介" prop="resume">
          <el-input
            v-model="form.resume"
            type="textarea"
            :rows="4"
            placeholder="请输入个人简介"
          />
        </el-form-item>

        <div v-if="previewStages.length > 0" class="section-title">
          <el-icon><Calendar /></el-icon>
          面试阶段预览（按岗位自动生成）
        </div>
        <el-alert
          v-if="previewStages.length > 0"
          title="该岗位包含以下面试阶段，候选人入职后将自动进入流程："
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <el-steps :active="0" finish-status="wait" direction="vertical">
            <el-step
              v-for="(stage, index) in previewStages"
              :key="index"
              :title="stage"
              description="待安排"
            />
          </el-steps>
        </el-alert>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            提交
          </el-button>
          <el-button @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="successDialogVisible" title="候选人创建成功" width="600px" :close-on-click-modal="false">
      <el-result
        icon="success"
        title="候选人已成功进入面试流程"
        sub-title="系统已自动为该候选人生成以下面试阶段"
      />

      <div class="stages-container">
        <div class="section-title">面试阶段记录</div>
        <el-timeline>
          <el-timeline-item
            v-for="(stage, index) in generatedStages"
            :key="stage.id"
            :timestamp="stage.createdAt"
            placement="top"
            :type="getStageType(stage.status)"
          >
            <template #dot>
              <el-icon :size="20" :color="getStageColor(stage.status)">
                <Clock />
              </el-icon>
            </template>
            <div class="stage-content">
              <h4>{{ stage.stageName }}</h4>
              <el-tag size="small" :type="getStageType(stage.status)">
                {{ getStageStatusText(stage.status) }}
              </el-tag>
              <div class="stage-meta">
                <span>阶段顺序：第 {{ index + 1 }} 阶段</span>
                <span v-if="stage.completedAt">完成时间：{{ stage.completedAt }}</span>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <template #footer>
        <el-button @click="handleViewDetail">查看详情</el-button>
        <el-button type="primary" @click="handleContinue">继续添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Clock } from '@element-plus/icons-vue'
import { getCandidate, createCandidate, updateCandidate, getCandidateStages } from '@/api/candidate'
import { getPositionList, getPosition } from '@/api/position'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const successDialogVisible = ref(false)
const generatedStages = ref([])
const createdCandidateId = ref('')

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  name: '',
  gender: 'male',
  phone: '',
  email: '',
  positionId: null,
  workYears: 0,
  education: '',
  school: '',
  expectedSalary: '',
  resume: ''
})

const positionList = ref([])
const previewStages = ref([])

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  positionId: [{ required: true, message: '请选择岗位', trigger: 'change' }]
}

const fetchPositionList = async () => {
  const res = await getPositionList({ page: 1, pageSize: 100 })
  positionList.value = res.data?.list || res.data || []
}

const handlePositionChange = async (positionId) => {
  if (positionId) {
    const res = await getPosition(positionId)
    const position = res.data
    previewStages.value = position?.interviewStageNames || ['初面', '复面', '终面']
  } else {
    previewStages.value = []
  }
}

const fetchDetail = async () => {
  const res = await getCandidate(route.params.id)
  Object.assign(form, res.data)
  if (res.data.positionId) {
    handlePositionChange(res.data.positionId)
  }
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

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isEdit.value) {
      await updateCandidate(route.params.id, form)
      ElMessage.success('更新成功')
      handleBack()
    } else {
      const res = await createCandidate(form)
      createdCandidateId.value = res.data?.id
      
      const stagesRes = await getCandidateStages(createdCandidateId.value)
      generatedStages.value = stagesRes.data || []
      
      successDialogVisible.value = true
    }
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/candidates')
}

const handleViewDetail = () => {
  successDialogVisible.value = false
  router.push(`/candidates/${createdCandidateId.value}`)
}

const handleContinue = () => {
  successDialogVisible.value = false
  formRef.value?.resetFields()
  previewStages.value = []
  generatedStages.value = []
}

onMounted(() => {
  fetchPositionList()
  if (isEdit.value) {
    fetchDetail()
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
.candidate-form {
  max-width: 800px;
}
.section-title {
  margin: 20px 0 10px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}
.stages-container {
  padding: 0 20px;
}
.stage-content h4 {
  margin: 0 0 8px;
  font-size: 15px;
  color: #303133;
}
.stage-meta {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
</style>
