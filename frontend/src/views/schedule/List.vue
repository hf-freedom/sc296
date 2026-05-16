<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>面试排期管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            安排面试
          </el-button>
        </div>
      </template>

      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="候选人">
          <el-input v-model="queryForm.candidateName" placeholder="请输入候选人姓名" clearable />
        </el-form-item>
        <el-form-item label="面试官">
          <el-input v-model="queryForm.interviewerName" placeholder="请输入面试官姓名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="已安排" value="SCHEDULED" />
            <el-option label="已确认" value="CONFIRMED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column type="expand">
          <template #default="scope">
            <div class="stage-expand">
              <h4>
                <el-icon><Odometer /></el-icon>
                {{ scope.row.candidateName }} - 面试阶段进度
              </h4>
              <el-steps :active="getCurrentStageIndex(scope.row.stages)" finish-status="success" align-center>
                <el-step
                  v-for="(stage, index) in scope.row.stages"
                  :key="stage.id"
                  :title="stage.stageName"
                  :description="getStageStatusText(stage.status)"
                  :status="getStepStatus(stage.status)"
                />
              </el-steps>
              
              <div v-if="isFlowBlocked(scope.row.stages)" class="blocked-alert">
                <el-alert title="流程已拦截" type="error" :closable="false">
                  <template #default>
                    <p>原因：{{ getBlockedStage(scope.row.stages)?.stageName }} 未通过</p>
                    <p>后续面试阶段已冻结，无法继续安排</p>
                  </template>
                </el-alert>
              </div>

              <div v-else class="next-stage-hint">
                <el-alert title="流程正常进行中" type="success" :closable="false">
                  <template #default>
                    <p>下一可安排阶段：<strong>{{ getNextStageName(scope.row.stages) || '已完成所有面试' }}</strong></p>
                    <p v-if="getNextStageName(scope.row.stages)">可点击「安排面试」按钮进行下一阶段排期</p>
                  </template>
                </el-alert>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="candidateName" label="候选人" width="120" />
        <el-table-column prop="positionName" label="应聘岗位" />
        <el-table-column prop="stageName" label="面试阶段" width="120" />
        <el-table-column prop="interviewerIds" label="面试官" width="150" />
        <el-table-column prop="meetingRoomName" label="会议室" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="面试结果" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.result" :type="getResultType(scope.row.result)" size="small">
              {{ getResultText(scope.row.result) }}
            </el-tag>
            <span v-else class="no-result">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="400" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'SCHEDULED'"
              link
              type="success"
              @click="handleConfirm(scope.row.id)"
            >
              确认
            </el-button>
            <el-button
              v-if="scope.row.status !== 'CANCELLED' && scope.row.status !== 'COMPLETED'"
              link
              type="primary"
              @click="handleReschedule(scope.row.id, scope.row)"
            >
              改期
            </el-button>
            <el-button
              v-if="scope.row.status === 'COMPLETED' && !scope.row.result"
              link
              type="warning"
              @click="handleEvaluate(scope.row.id)"
            >
              评价
            </el-button>
            <el-button
              v-if="scope.row.status !== 'CANCELLED'"
              link
              type="danger"
              @click="handleCancel(scope.row.id)"
            >
              取消
            </el-button>
            <el-button
              v-if="scope.row.result"
              link
              type="primary"
              @click="handleViewEvaluation(scope.row)"
            >
              查看评价
            </el-button>
            <el-button
              v-if="scope.row.result === 'PASS' && !isLastStage(scope.row) && hasNextPendingStage(scope.row.stages)"
              link
              type="success"
              @click="handleArrangeNext(scope.row)"
            >
              安排下一轮
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="evaluationDialogVisible" title="面试评价" width="600px">
      <el-alert
        title="重要提示"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <p>• 选择「不通过」将自动阻止后续面试阶段的安排</p>
        <p>• 选择「通过」将自动解锁下一阶段面试安排</p>
        <p>• 选择「待定」将保持当前流程状态</p>
      </el-alert>
      <el-form :model="evaluationForm" label-width="100px">
        <el-form-item label="面试结果">
          <el-radio-group v-model="evaluationForm.result">
            <el-radio label="PASS">通过</el-radio>
            <el-radio label="FAIL">不通过</el-radio>
            <el-radio label="PENDING">待定</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="evaluationForm.score" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="evaluationForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入面试评价"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluation">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="viewEvaluationVisible" title="查看面试评价" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="面试结果">
          <el-tag :type="getResultType(currentEvaluation.result)">
            {{ getResultText(currentEvaluation.result) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评分">
          <el-rate :model-value="currentEvaluation.score" disabled />
        </el-descriptions-item>
        <el-descriptions-item label="评价内容">
          {{ currentEvaluation.comment }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="viewEvaluationVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rescheduleDialogVisible" title="面试改期" width="700px">
      <el-alert title="改期操作说明" type="info" :closable="false" style="margin-bottom: 20px">
        <p>1. 改期将先释放原占用的面试官和会议室资源</p>
        <p>2. 成功释放后将锁定新的面试官和会议室资源</p>
        <p>3. 改期成功后将展示完整的资源变更明细</p>
      </el-alert>
      <el-form :model="rescheduleForm" label-width="100px">
        <el-form-item label="面试官" prop="interviewerIds">
          <el-select v-model="rescheduleForm.interviewerIds" multiple placeholder="请选择面试官" style="width: 100%">
            <el-option
              v-for="item in interviewerList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="会议室" prop="meetingRoomId">
          <el-select v-model="rescheduleForm.meetingRoomId" placeholder="请选择会议室" clearable style="width: 100%">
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
                v-model="rescheduleForm.startTime"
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
                v-model="rescheduleForm.endTime"
                type="datetime"
                placeholder="请选择结束时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="rescheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRescheduleSubmit" :loading="loading">确认改期</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resourceResultVisible" title="改期资源操作结果" width="650px">
      <el-result
        :icon="resourceResult.success ? 'success' : 'error'"
        :title="resourceResult.success ? '改期成功' : '改期失败'"
        sub-title="资源变更详情如下"
      />
      <div class="resource-result-container">
        <div class="resource-section release">
          <div class="section-header">
            <el-icon color="#E6A23C"><Remove /></el-icon>
            <span>已释放资源</span>
          </div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="面试官">
              <el-tag v-for="item in resourceResult.releaseInterviewers" :key="item" type="warning" size="small" style="margin-right: 5px">
                {{ item }}
              </el-tag>
              <span v-if="resourceResult.releaseInterviewers.length === 0" class="no-data">无</span>
            </el-descriptions-item>
            <el-descriptions-item label="会议室">
              <el-tag v-if="resourceResult.releaseMeetingRoom" type="warning" size="small">
                {{ resourceResult.releaseMeetingRoom }}
              </el-tag>
              <span v-if="!resourceResult.releaseMeetingRoom" class="no-data">无</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="resource-section lock">
          <div class="section-header">
            <el-icon color="#67C23A"><Plus /></el-icon>
            <span>新锁定资源</span>
          </div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="面试官">
              <el-tag v-for="item in resourceResult.lockInterviewers" :key="item" type="success" size="small" style="margin-right: 5px">
                {{ item }}
              </el-tag>
              <span v-if="resourceResult.lockInterviewers.length === 0" class="no-data">无</span>
            </el-descriptions-item>
            <el-descriptions-item label="会议室">
              <el-tag v-if="resourceResult.lockMeetingRoom" type="success" size="small">
                {{ resourceResult.lockMeetingRoom }}
              </el-tag>
              <span v-if="!resourceResult.lockMeetingRoom" class="no-data">无</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="resourceResultVisible = false">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Odometer, Plus, Remove, Refresh } from '@element-plus/icons-vue'
import {
  getScheduleList,
  cancelSchedule,
  confirmSchedule,
  submitEvaluation as submitEvaluationApi,
  reschedule,
  getSchedule
} from '@/api/schedule'
import { getInterviewerList } from '@/api/interviewer'
import { getMeetingRoomList } from '@/api/meetingRoom'

const router = useRouter()
const evaluationDialogVisible = ref(false)
const viewEvaluationVisible = ref(false)
const rescheduleDialogVisible = ref(false)
const resourceResultVisible = ref(false)
const currentEvaluationId = ref(null)
const currentRescheduleId = ref(null)
const currentEvaluation = reactive({ result: '', score: 0, comment: '' })
const rescheduleForm = reactive({
  startTime: null,
  endTime: null,
  interviewerIds: [],
  meetingRoomId: null
})
const resourceResult = reactive({
  releaseInterviewers: [],
  releaseMeetingRoom: '',
  lockInterviewers: [],
  lockMeetingRoom: '',
  success: false
})

const queryForm = reactive({
  candidateName: '',
  interviewerName: '',
  status: null
})

const interviewerList = ref([])
const meetingRoomList = ref([])
const loading = ref(false)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const evaluationForm = reactive({
  result: '',
  score: 0,
  comment: ''
})

const getStatusType = (status) => {
  const typeMap = {
    SCHEDULED: 'info',
    CONFIRMED: 'primary',
    COMPLETED: 'success',
    CANCELLED: 'danger',
    RESCHEDULED: 'warning'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    SCHEDULED: '已安排',
    CONFIRMED: '已确认',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    RESCHEDULED: '已改期'
  }
  return textMap[status] || '未知'
}

const getResultType = (result) => {
  const typeMap = {
    PASS: 'success',
    FAIL: 'danger',
    PENDING: 'warning'
  }
  return typeMap[result] || 'info'
}

const getResultText = (result) => {
  const textMap = {
    PASS: '通过',
    FAIL: '不通过',
    PENDING: '待定'
  }
  return textMap[result] || '未知'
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

const getStepStatus = (status) => {
  if (status === 'PASSED') return 'finish'
  if (status === 'FAILED' || status === 'CANCELLED') return 'error'
  return 'process'
}

const getCurrentStageIndex = (stages) => {
  if (!stages || stages.length === 0) return 0
  const idx = stages.findIndex(s => 
    s.status === 'PENDING' || s.status === 'SCHEDULED' || s.status === 'IN_PROGRESS'
  )
  return idx >= 0 ? idx : stages.length
}

const isFlowBlocked = (stages) => {
  if (!stages || stages.length === 0) return false
  return stages.some(s => s.status === 'FAILED')
}

const getBlockedStage = (stages) => {
  if (!stages) return null
  return stages.find(s => s.status === 'FAILED')
}

const getNextStageName = (stages) => {
  if (!stages || stages.length === 0) return ''
  const nextStage = stages.find(s => s.status === 'PENDING')
  return nextStage ? nextStage.stageName : ''
}

const hasNextPendingStage = (stages) => {
  if (!stages || stages.length === 0) return false
  return stages.some(s => s.status === 'PENDING')
}

const isLastStage = (row) => {
  if (!row.stages || row.stages.length === 0) return true
  const currentStage = row.stages.find(s => s.id === row.stageId)
  if (!currentStage) return false
  return currentStage.stageOrder === row.stages.length
}

const fetchList = async () => {
  const res = await getScheduleList({
    ...queryForm,
    page: pagination.page,
    pageSize: pagination.pageSize
  })
  tableData.value = res.data?.list || res.data || []
  pagination.total = res.data?.total || 0
}

const handleQuery = () => {
  pagination.page = 1
  fetchList()
}

const handleReset = () => {
  queryForm.candidateName = ''
  queryForm.interviewerName = ''
  queryForm.status = null
  handleQuery()
}

const handleAdd = () => {
  router.push('/schedules/add')
}

const handleArrangeNext = (row) => {
  router.push({
    path: '/schedules/add',
    query: {
      candidateId: row.candidateId,
      positionId: row.positionId
    }
  })
}

const handleConfirm = async (id) => {
  try {
    await ElMessageBox.confirm('确认该面试安排吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await confirmSchedule(id)
    ElMessage.success('确认成功')
    fetchList()
  } catch {
  }
}

const handleReschedule = async (id, row) => {
  currentRescheduleId.value = id
  rescheduleForm.startTime = row.startTime
  rescheduleForm.endTime = row.endTime
  rescheduleForm.interviewerIds = [...(row.interviewerIds || [])]
  rescheduleForm.meetingRoomId = row.meetingRoomId || null
  await Promise.all([
    fetchInterviewerList(),
    fetchMeetingRoomList()
  ])
  rescheduleDialogVisible.value = true
}

const handleRescheduleSubmit = async () => {
  if (!rescheduleForm.startTime || !rescheduleForm.endTime) {
    ElMessage.warning('请选择完整的时间范围')
    return
  }
  if (rescheduleForm.interviewerIds.length === 0) {
    ElMessage.warning('请至少选择一位面试官')
    return
  }
  
  loading.value = true
  try {
    const originalRow = tableData.value.find(r => r.id === currentRescheduleId.value)
    
    const res = await reschedule(currentRescheduleId.value, rescheduleForm)
    
    const newInterviewerNames = rescheduleForm.interviewerIds.map(id => {
      const interviewer = interviewerList.value.find(i => i.id === id)
      return interviewer ? interviewer.name : id
    })
    
    const newMeetingRoomName = rescheduleForm.meetingRoomId ? 
      meetingRoomList.value.find(m => m.id === rescheduleForm.meetingRoomId)?.name || '' : ''
    
    resourceResult.releaseInterviewers = originalRow?.interviewerNames || []
    resourceResult.releaseMeetingRoom = originalRow?.meetingRoomName || ''
    resourceResult.lockInterviewers = newInterviewerNames
    resourceResult.lockMeetingRoom = newMeetingRoomName
    resourceResult.success = true
    
    rescheduleDialogVisible.value = false
    resourceResultVisible.value = true
    
    fetchList()
  } catch (error) {
    resourceResult.success = false
    resourceResultVisible.value = true
  } finally {
    loading.value = false
  }
}

const fetchInterviewerList = async () => {
  const res = await getInterviewerList({ page: 1, pageSize: 100 })
  interviewerList.value = res.data || []
}

const fetchMeetingRoomList = async () => {
  const res = await getMeetingRoomList({ page: 1, pageSize: 100 })
  meetingRoomList.value = res.data || []
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该面试吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelSchedule(id)
    ElMessage.success('取消成功')
    fetchList()
  } catch {
  }
}

const handleEvaluate = (id) => {
  currentEvaluationId.value = id
  evaluationForm.result = ''
  evaluationForm.score = 0
  evaluationForm.comment = ''
  evaluationDialogVisible.value = true
}

const handleViewEvaluation = (row) => {
  Object.assign(currentEvaluation, {
    result: row.result,
    score: row.evaluationScore,
    comment: row.evaluationComment
  })
  viewEvaluationVisible.value = true
}

const submitEvaluation = async () => {
  if (!evaluationForm.result) {
    ElMessage.warning('请选择面试结果')
    return
  }
  
  await submitEvaluationApi(currentEvaluationId.value, evaluationForm)
  evaluationDialogVisible.value = false
  
  if (evaluationForm.result === 'FAIL') {
    ElMessage({
      type: 'warning',
      message: '已提交「不通过」结果，该候选人面试流程已终止，后续阶段无法继续安排',
      duration: 5000,
      showClose: true
    })
  } else if (evaluationForm.result === 'PASS') {
    ElMessage({
      type: 'success',
      message: '已提交「通过」结果，可继续安排下一阶段面试',
      duration: 3000
    })
  } else {
    ElMessage.success('提交成功')
  }
  
  fetchList()
}

onMounted(() => {
  fetchList()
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
.search-form {
  margin-bottom: 20px;
}
.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
.stage-expand {
  padding: 10px 0;
}
.stage-expand h4 {
  margin: 0 0 15px 0;
  font-size: 15px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}
.blocked-alert, .next-stage-hint {
  margin-top: 20px;
}
.blocked-alert p, .next-stage-hint p {
  margin: 5px 0;
  font-size: 13px;
}
.no-result {
  color: #909399;
  font-size: 13px;
}
.resource-result-container {
  margin-top: 10px;
}
.resource-section {
  margin-bottom: 25px;
}
.resource-section .section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 12px;
  padding: 8px 12px;
  border-radius: 4px;
}
.resource-section.release .section-header {
  background: #fdf6ec;
  color: #e6a23c;
}
.resource-section.lock .section-header {
  background: #f0f9eb;
  color: #67c23a;
}
.no-data {
  color: #909399;
  font-size: 13px;
}
</style>
