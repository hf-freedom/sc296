<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>岗位管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增岗位
          </el-button>
        </div>
      </template>

      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="岗位名称">
          <el-input v-model="queryForm.name" placeholder="请输入岗位名称" clearable />
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="queryForm.department" placeholder="请输入部门" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="name" label="岗位名称" />
        <el-table-column prop="department" label="所属部门" />
        <el-table-column prop="description" label="岗位描述" show-overflow-tooltip />
        <el-table-column prop="stageCount" label="面试阶段数" width="140" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
              {{ scope.row.status === 'active' ? '招聘中' : '已关闭' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleStages(scope.row.id)">
              面试阶段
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
import { getPositionList, deletePosition } from '@/api/position'

const router = useRouter()

const queryForm = reactive({
  name: '',
  department: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const fetchList = async () => {
  const res = await getPositionList({
    ...queryForm,
    page: pagination.page,
    pageSize: pagination.pageSize
  })
  tableData.value = res.data?.list || []
  pagination.total = res.data?.total || 0
}

const handleQuery = () => {
  pagination.page = 1
  fetchList()
}

const handleReset = () => {
  queryForm.name = ''
  queryForm.department = ''
  handleQuery()
}

const handleAdd = () => {
  router.push('/positions/add')
}

const handleStages = (id) => {
  router.push(`/positions/${id}/stages`)
}

const handleEdit = (id) => {
  ElMessage.info('编辑功能')
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePosition(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch {
  }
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
</style>
