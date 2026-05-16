<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>候选人管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增候选人
          </el-button>
        </div>
      </template>

      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="queryForm.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="应聘岗位">
          <el-select v-model="queryForm.positionId" placeholder="请选择岗位" clearable>
            <el-option label="全部" :value="null" />
            <el-option
              v-for="item in positionList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="positionName" label="应聘岗位" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleDetail(scope.row.id)">
              详情
            </el-button>
            <el-button link type="primary" @click="handleEdit(scope.row.id)">
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(scope.row.id)">
              删除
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCandidateList, deleteCandidate } from '@/api/candidate'
import { getPositionList } from '@/api/position'

const router = useRouter()

const queryForm = reactive({
  name: '',
  phone: '',
  positionId: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const positionList = ref([])

const getStatusType = (status) => {
  const typeMap = {
    pending: 'info',
    interviewing: 'warning',
    passed: 'success',
    rejected: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    pending: '待面试',
    interviewing: '面试中',
    passed: '已通过',
    rejected: '已拒绝'
  }
  return textMap[status] || '未知'
}

const fetchList = async () => {
  const res = await getCandidateList({
    ...queryForm,
    page: pagination.page,
    pageSize: pagination.pageSize
  })
  tableData.value = res.data?.list || []
  pagination.total = res.data?.total || 0
}

const fetchPositionList = async () => {
  const res = await getPositionList({ page: 1, pageSize: 100 })
  positionList.value = res.data?.list || []
}

const handleQuery = () => {
  pagination.page = 1
  fetchList()
}

const handleReset = () => {
  queryForm.name = ''
  queryForm.phone = ''
  queryForm.positionId = null
  handleQuery()
}

const handleAdd = () => {
  router.push('/candidates/add')
}

const handleDetail = (id) => {
  router.push(`/candidates/${id}`)
}

const handleEdit = (id) => {
  router.push(`/candidates/edit/${id}`)
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该候选人吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCandidate(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch {
  }
}

onMounted(() => {
  fetchList()
  fetchPositionList()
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
</style>
