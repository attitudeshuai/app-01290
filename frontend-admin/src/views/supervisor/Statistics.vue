<template>
  <div class="page-container">
    <!-- 概览统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ overview.totalNotes || 0 }}</div>
          <div class="stat-label">笔记总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #67C23A 0%, #95d475 100%)">
          <div class="stat-value">{{ overview.auditedNotes || 0 }}</div>
          <div class="stat-label">已审核笔记</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #E6A23C 0%, #f0c78a 100%)">
          <div class="stat-value">{{ overview.pendingNotes || 0 }}</div>
          <div class="stat-label">待审核笔记</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%)">
          <div class="stat-value">{{ overview.teacherCount || 0 }}</div>
          <div class="stat-label">教师人数</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card">
          <h3 class="page-title">教师笔记发布统计</h3>
          <div style="margin-bottom: 16px">
            <el-select v-model="teacherId" placeholder="选择教师" clearable @change="loadTeacherStats">
              <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
            </el-select>
            <el-radio-group v-model="period" style="margin-left: 16px" @change="loadTeacherStats">
              <el-radio-button label="week">按周</el-radio-button>
              <el-radio-button label="month">按月</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="teacherChartRef" style="height: 300px"></div>
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="card">
          <h3 class="page-title">课程笔记质量分布</h3>
          <div style="margin-bottom: 16px">
            <el-select v-model="courseId" placeholder="选择课程" clearable @change="loadQualityStats">
              <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
            </el-select>
          </div>
          <div ref="qualityChartRef" style="height: 300px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <div class="card">
          <h3 class="page-title">笔记发布趋势</h3>
          <div ref="trendChartRef" style="height: 300px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 导出按钮 -->
    <div style="margin-top: 20px; text-align: right">
      <el-button type="primary" @click="exportReport">导出统计报告</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getTeacherNoteStats, getNoteQualityStats, getOverviewStats, getNoteTrend, getTeachers, getCourses } from '@/api/supervisor'
import { ElMessage } from 'element-plus'

const teachers = ref([])
const courses = ref([])
const teacherId = ref(null)
const courseId = ref(null)
const period = ref('month')
const overview = ref({})

const teacherChartRef = ref(null)
const qualityChartRef = ref(null)
const trendChartRef = ref(null)
let teacherChart = null
let qualityChart = null
let trendChart = null

onMounted(async () => {
  // 获取教师列表
  const teacherRes = await getTeachers()
  teachers.value = teacherRes.data
  
  // 获取课程列表
  const courseRes = await getCourses()
  courses.value = courseRes.data
  
  // 获取概览统计
  try {
    const overviewRes = await getOverviewStats()
    overview.value = overviewRes.data || {}
  } catch (e) {
    console.error('获取概览统计失败', e)
    overview.value = {}
  }
  
  // 初始化图表
  await nextTick()
  teacherChart = echarts.init(teacherChartRef.value)
  qualityChart = echarts.init(qualityChartRef.value)
  trendChart = echarts.init(trendChartRef.value)
  
  // 加载趋势图
  loadTrendChart()
  
  // 窗口大小变化时重绘图表
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  teacherChart?.dispose()
  qualityChart?.dispose()
  trendChart?.dispose()
})

const handleResize = () => {
  teacherChart?.resize()
  qualityChart?.resize()
  trendChart?.resize()
}

const loadTeacherStats = async () => {
  if (!teacherId.value) {
    teacherChart.clear()
    return
  }
  const res = await getTeacherNoteStats(teacherId.value, period.value)
  const data = res.data || []
  
  teacherChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map(d => d.period),
      axisLabel: { rotate: 30 }
    },
    yAxis: { type: 'value', name: '发布数量' },
    series: [{
      type: 'bar',
      data: data.map(d => d.count),
      itemStyle: { 
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: '#66b1ff' }
        ])
      },
      barWidth: '50%'
    }]
  })
}

const loadQualityStats = async () => {
  if (!courseId.value) {
    qualityChart.clear()
    return
  }
  const res = await getNoteQualityStats(courseId.value)
  const data = res.data || []
  
  const colors = ['#67C23A', '#409EFF', '#E6A23C', '#F56C6C']
  
  qualityChart.setOption({
    tooltip: { 
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      data: data.map((d, i) => ({
        name: d.quality,
        value: d.count,
        itemStyle: { color: colors[i % colors.length] }
      })),
      label: {
        show: true,
        formatter: '{b}\n{d}%'
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  })
}

const loadTrendChart = async () => {
  try {
    const res = await getNoteTrend()
    const data = res.data || []
    
    if (data.length === 0) {
      trendChart.setOption({
        title: {
          text: '暂无数据',
          left: 'center',
          top: 'center',
          textStyle: { color: '#909399', fontSize: 14 }
        }
      })
      return
    }
    
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['教师笔记', '学生笔记'] },
      xAxis: {
        type: 'category',
        data: data.map(d => d.date),
        boundaryGap: false
      },
      yAxis: { type: 'value', name: '数量' },
      series: [
        {
          name: '教师笔记',
          type: 'line',
          smooth: true,
          data: data.map(d => d.teacherCount || 0),
          areaStyle: { opacity: 0.3 },
          itemStyle: { color: '#409EFF' }
        },
        {
          name: '学生笔记',
          type: 'line',
          smooth: true,
          data: data.map(d => d.studentCount || 0),
          areaStyle: { opacity: 0.3 },
          itemStyle: { color: '#67C23A' }
        }
      ]
    })
  } catch (e) {
    console.error('加载趋势数据失败', e)
    trendChart.setOption({
      title: {
        text: '数据加载失败',
        left: 'center',
        top: 'center',
        textStyle: { color: '#F56C6C', fontSize: 14 }
      }
    })
  }
}

const exportReport = () => {
  // 生成 CSV 格式的统计报告
  const lines = []
  lines.push('课堂笔记管理系统 - 统计报告')
  lines.push(`导出时间: ${new Date().toLocaleString()}`)
  lines.push('')
  
  // 概览数据
  lines.push('【概览统计】')
  lines.push(`笔记总数,${overview.value.totalNotes || 0}`)
  lines.push(`已审核笔记,${overview.value.auditedNotes || 0}`)
  lines.push(`待审核笔记,${overview.value.pendingNotes || 0}`)
  lines.push(`教师人数,${overview.value.teacherCount || 0}`)
  lines.push('')
  
  // 教师列表
  lines.push('【教师列表】')
  lines.push('序号,姓名')
  teachers.value.forEach((t, i) => {
    lines.push(`${i + 1},${t.realName}`)
  })
  lines.push('')
  
  // 课程列表
  lines.push('【课程列表】')
  lines.push('序号,课程名称')
  courses.value.forEach((c, i) => {
    lines.push(`${i + 1},${c.courseName}`)
  })
  
  // 添加 BOM 以支持中文
  const BOM = '\uFEFF'
  const csvContent = BOM + lines.join('\n')
  
  // 下载文件
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `统计报告_${new Date().toISOString().slice(0, 10)}.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  
  ElMessage.success('报告导出成功')
}
</script>
