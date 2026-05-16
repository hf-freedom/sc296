<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card stat-card-1">
          <div class="stat-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalCandidates }}</div>
            <div class="stat-label">候选人总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-2">
          <div class="stat-icon">
            <el-icon><Briefcase /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalInterviews }}</div>
            <div class="stat-label">面试总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-3">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.passRate }}%</div>
            <div class="stat-label">通过率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-4">
          <div class="stat-icon">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.todayInterviews }}</div>
            <div class="stat-label">今日面试</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="14">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>面试趋势</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>岗位招聘情况</span>
            </div>
          </template>
          <div ref="positionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>面试官工作量</span>
            </div>
          </template>
          <div ref="interviewerChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>面试结果分布</span>
            </div>
          </template>
          <div ref="resultChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats, getInterviewTrends, getPositionStats, getInterviewerStats } from '@/api/statistics'

const stats = reactive({
  totalCandidates: 0,
  totalInterviews: 0,
  passRate: 0,
  todayInterviews: 0
})

const trendChartRef = ref(null)
const positionChartRef = ref(null)
const interviewerChartRef = ref(null)
const resultChartRef = ref(null)

let trendChart = null
let positionChart = null
let interviewerChart = null
let resultChart = null

const fetchStats = async () => {
  try {
    const res = await getDashboardStats()
    Object.assign(stats, res.data)
  } catch {
    stats.totalCandidates = 128
    stats.totalInterviews = 356
    stats.passRate = 42.5
    stats.todayInterviews = 8
  }
}

const initTrendChart = async () => {
  let trendData = {
    dates: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    counts: [12, 19, 15, 22, 18, 8, 5]
  }

  try {
    const res = await getInterviewTrends()
    if (res.data) {
      trendData = res.data
    }
  } catch {}

  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trendData.dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '面试数量',
        type: 'line',
        smooth: true,
        data: trendData.counts,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        lineStyle: {
          color: '#409EFF',
          width: 2
        },
        itemStyle: {
          color: '#409EFF'
        }
      }
    ]
  })
}

const initPositionChart = async () => {
  let positionData = [
    { name: '前端开发', value: 45 },
    { name: '后端开发', value: 62 },
    { name: '测试工程师', value: 28 },
    { name: '产品经理', value: 18 },
    { name: 'UI设计', value: 15 }
  ]

  try {
    const res = await getPositionStats()
    if (res.data && res.data.length > 0) {
      positionData = res.data
    }
  } catch {}

  positionChart = echarts.init(positionChartRef.value)
  positionChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: positionData
      }
    ]
  })
}

const initInterviewerChart = async () => {
  let interviewerData = {
    names: ['张三', '李四', '王五', '赵六', '钱七'],
    counts: [28, 35, 22, 18, 15]
  }

  try {
    const res = await getInterviewerStats()
    if (res.data) {
      interviewerData = res.data
    }
  } catch {}

  interviewerChart = echarts.init(interviewerChartRef.value)
  interviewerChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: interviewerData.names
    },
    series: [
      {
        name: '面试次数',
        type: 'bar',
        data: interviewerData.counts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        },
        barWidth: '50%'
      }
    ]
  })
}

const initResultChart = () => {
  resultChart = echarts.init(resultChartRef.value)
  resultChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 10,
      left: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: '65%',
        data: [
          { value: 150, name: '通过', itemStyle: { color: '#67C23A' } },
          { value: 85, name: '不通过', itemStyle: { color: '#F56C6C' } },
          { value: 45, name: '待定', itemStyle: { color: '#E6A23C' } },
          { value: 76, name: '放弃', itemStyle: { color: '#909399' } }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          fontSize: 14
        }
      }
    ]
  })
}

const handleResize = () => {
  trendChart?.resize()
  positionChart?.resize()
  interviewerChart?.resize()
  resultChart?.resize()
}

onMounted(() => {
  fetchStats()
  setTimeout(() => {
    initTrendChart()
    initPositionChart()
    initInterviewerChart()
    initResultChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  positionChart?.dispose()
  interviewerChart?.dispose()
  resultChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}
.stat-cards {
  margin-bottom: 20px;
}
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.stat-card-1 {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.stat-card-2 {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}
.stat-card-3 {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}
.stat-card-4 {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}
.stat-icon {
  font-size: 48px;
  color: #fff;
  margin-right: 20px;
  opacity: 0.9;
}
.stat-content {
  flex: 1;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #fff;
  margin-bottom: 5px;
}
.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}
.charts-row {
  margin-bottom: 20px;
}
.chart-card {
  height: 400px;
}
.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.chart-container {
  width: 100%;
  height: 320px;
}
</style>
