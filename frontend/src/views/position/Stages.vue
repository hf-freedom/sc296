<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>面试阶段配置</span>
          <div></div>
        </div>
      </template>

      <div class="stages-container">
        <div v-for="(stage, index) in stages" :key="index" class="stage-item">
          <div class="stage-header">
            <span class="stage-order">第 {{ index + 1 }} 阶段</span>
            <el-button link type="danger" :disabled="stages.length <= 1" @click="removeStage(index)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
          <el-form :model="stage" label-width="100px" class="stage-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="阶段名称">
                  <el-input v-model="stage.name" placeholder="如：初试、复试、HR面等" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="面试类型">
                  <el-select v-model="stage.type" placeholder="请选择面试类型" style="width: 100%">
                    <el-option label="技术面试" value="technical" />
                    <el-option label="综合面试" value="comprehensive" />
                    <el-option label="HR面试" value="hr" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="阶段说明">
              <el-input
                v-model="stage.description"
                type="textarea"
                :rows="2"
                placeholder="请输入阶段说明"
              />
            </el-form-item>
          </el-form>
        </div>

        <el-button type="primary" plain @click="addStage" class="add-btn">
          <el-icon><Plus /></el-icon>
          添加阶段
        </el-button>
      </div>

      <div class="action-buttons">
        <el-button type="primary" @click="handleSave" :loading="loading">
          保存配置
        </el-button>
        <el-button @click="handleBack">取消</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPositionStages, updatePositionStages } from '@/api/position'

const router = useRouter()
const route = useRoute()
const loading = ref(false)

const stages = reactive([
  { name: '初试', type: 'technical', description: '基础技术能力考察' },
  { name: '复试', type: 'comprehensive', description: '综合能力考察' },
  { name: 'HR面', type: 'hr', description: '薪资及入职沟通' }
])

const addStage = () => {
  stages.push({ name: '', type: '', description: '' })
}

const removeStage = (index) => {
  stages.splice(index, 1)
}

const fetchStages = async () => {
  try {
    const res = await getPositionStages(route.params.id)
    if (res.data && res.data.length > 0) {
      stages.splice(0, stages.length, ...res.data)
    }
  } catch {
  }
}

const handleSave = async () => {
  const valid = stages.every(s => s.name && s.type)
  if (!valid) {
    ElMessage.warning('请完善所有阶段信息')
    return
  }

  loading.value = true
  try {
    await updatePositionStages(route.params.id, stages)
    ElMessage.success('保存成功')
    handleBack()
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/positions')
}

onMounted(() => {
  fetchStages()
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
.stages-container {
  max-width: 900px;
}
.stage-item {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
  margin-bottom: 20px;
  background: #fafafa;
}
.stage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #dcdfe6;
}
.stage-order {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}
.stage-form {
  margin-bottom: 0;
}
.add-btn {
  width: 100%;
  border: 1px dashed #dcdfe6;
}
.action-buttons {
  margin-top: 30px;
  text-align: center;
}
</style>
